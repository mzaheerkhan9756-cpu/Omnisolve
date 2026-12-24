package com.example.ui.subjects

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiSolverService
import com.example.data.AppDatabase
import com.example.data.GradeLevel
import com.example.data.SolutionRecord
import com.example.data.SolverHistoryRepository
import com.example.data.SubjectId
import com.example.data.ThemePreferences
import com.example.data.TopicItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import kotlin.math.max

private const val TAG = "SolverViewModel"

sealed interface SubjectsRoute {
    data object Home : SubjectsRoute
    data class Grades(val subject: SubjectId) : SubjectsRoute
    data class Solver(val topic: TopicItem) : SubjectsRoute
    data class HistoryDetail(val record: SolutionRecord) : SubjectsRoute
}

sealed interface SolverUiState {
    data object Idle : SolverUiState
    data class Loading(val statusMessage: String) : SolverUiState
    data class Success(val solution: SolutionRecord) : SolverUiState
    data class Error(val message: String) : SolverUiState
}

class SolverViewModel(application: Application) : AndroidViewModel(application) {
    private val themePrefs = ThemePreferences(application)
    private val repository = SolverHistoryRepository(
        AppDatabase.getInstance(application).solverHistoryDao()
    )
    private val geminiService = GeminiSolverService()

    val isLightMode: StateFlow<Boolean> = themePrefs.isLightMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val recentHistory: StateFlow<List<SolutionRecord>> = repository.history
        .map { list -> list.map { SolverHistoryRepository.entityToRecord(it) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _route = MutableStateFlow<SubjectsRoute>(SubjectsRoute.Home)
    val route: StateFlow<SubjectsRoute> = _route.asStateFlow()

    private val _solverState = MutableStateFlow<SolverUiState>(SolverUiState.Idle)
    val solverState: StateFlow<SolverUiState> = _solverState.asStateFlow()

    private val _problemInput = MutableStateFlow("")
    val problemInput: StateFlow<String> = _problemInput.asStateFlow()

    private val _attachedBitmap = MutableStateFlow<Bitmap?>(null)
    val attachedBitmap: StateFlow<Bitmap?> = _attachedBitmap.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedDefaultsIfEmpty()
        }
    }

    fun toggleTheme() {
        val next = !isLightMode.value
        viewModelScope.launch {
            themePrefs.setLightMode(next)
        }
    }

    fun openSubject(subject: SubjectId) {
        _route.value = SubjectsRoute.Grades(subject)
    }

    fun openTopic(topic: TopicItem) {
        _problemInput.value = ""
        _attachedBitmap.value = null
        _solverState.value = SolverUiState.Idle
        _route.value = SubjectsRoute.Solver(topic)
    }

    fun openHistoryItem(record: SolutionRecord) {
        _solverState.value = SolverUiState.Success(record)
        _route.value = SubjectsRoute.HistoryDetail(record)
    }

    fun navigateBack() {
        _route.value = when (val current = _route.value) {
            is SubjectsRoute.Home -> SubjectsRoute.Home
            is SubjectsRoute.Grades -> SubjectsRoute.Home
            is SubjectsRoute.Solver -> SubjectsRoute.Grades(current.topic.subject)
            is SubjectsRoute.HistoryDetail -> SubjectsRoute.Home
        }
    }

    fun resetToHome() {
        _route.value = SubjectsRoute.Home
    }

    fun updateProblemInput(text: String) {
        _problemInput.value = text
    }

    fun clearAttachedImage() {
        _attachedBitmap.value = null
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(uri, maxSide = 1280) }
            if (bitmap != null) {
                _attachedBitmap.value = bitmap
            } else {
                _solverState.value = SolverUiState.Error("Could not load selected image. Try another photo.")
            }
        }
    }

    fun solve(topic: TopicItem) {
        val query = _problemInput.value.trim()
        val photo = _attachedBitmap.value
        if (query.isBlank() && photo == null) {
            _solverState.value = SolverUiState.Error("Enter a problem, pick a sample, or attach a photo first.")
            return
        }

        viewModelScope.launch {
            _solverState.value = SolverUiState.Loading("Preparing problem…")
            try {
                val structured = geminiService.solveProblem(
                    subject = topic.subject,
                    gradeLevel = topic.gradeLevel,
                    topicTitle = topic.title,
                    problemText = query,
                    imageBitmap = photo,
                    onStatusUpdate = { status ->
                        _solverState.value = SolverUiState.Loading(status)
                    }
                )

                val record = SolutionRecord(
                    title = structured.title,
                    subject = topic.subject,
                    gradeLevel = topic.gradeLevel,
                    topicTitle = topic.title,
                    problemText = query.ifBlank { "Photo problem (${topic.title})" },
                    givenData = structured.givenData,
                    formulaUsed = structured.formulaUsed,
                    steps = structured.steps,
                    finalAnswer = structured.finalAnswer
                )
                val insertedId = repository.save(record)
                _solverState.value = SolverUiState.Success(record.copy(id = insertedId))
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI solve timed out", e)
                _solverState.value = SolverUiState.Error("Request timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI solve failed", e)
                _solverState.value = SolverUiState.Error(
                    e.localizedMessage ?: "Failed to solve problem. Please try again."
                )
            }
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            if (_route.value is SubjectsRoute.HistoryDetail) {
                _route.value = SubjectsRoute.Home
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    private fun decodeScaledBitmap(uri: Uri, maxSide: Int): Bitmap? {
        return try {
            val resolver = getApplication<Application>().contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sampleSize = 1
            while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxSide * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val raw: Bitmap? = resolver.openInputStream(uri)?.use { stream: InputStream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
            raw ?: return null
            val largest = max(raw.width, raw.height)
            if (largest > maxSide) {
                val scale = maxSide.toFloat() / largest.toFloat()
                Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * scale).toInt().coerceAtLeast(1),
                    (raw.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                raw
            }
        } catch (e: Exception) {
            Log.e(TAG, "Bitmap decode failed", e)
            null
        }
    }
}
