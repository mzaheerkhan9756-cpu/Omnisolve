package com.example.ui.converters

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalOmniColors
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.ShieldBlueBottom

@Composable
fun ConvertersScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = LocalOmniColors.current

    var selectedCategory by remember { mutableStateOf(ConverterCategory.LENGTH) }
    var usePressureSubmode by remember { mutableStateOf(false) }
    val units = remember(selectedCategory, usePressureSubmode) {
        ConversionEngine.unitsFor(selectedCategory, usePressureSubmode)
    }

    var inputText by remember { mutableStateOf("1") }
    var fromUnit by remember { mutableStateOf(units.first()) }
    var toUnit by remember { mutableStateOf(units.getOrElse(1) { units.first() }) }

    LaunchedEffect(selectedCategory, usePressureSubmode) {
        val currentUnits = ConversionEngine.unitsFor(selectedCategory, usePressureSubmode)
        fromUnit = when (selectedCategory) {
            ConverterCategory.LENGTH -> currentUnits.first { it.id == "km" }
            ConverterCategory.MASS -> currentUnits.first { it.id == "kg" }
            ConverterCategory.TEMPERATURE -> currentUnits.first { it.id == "c" }
            ConverterCategory.TIME -> currentUnits.first { it.id == "hr" }
            ConverterCategory.ENERGY_PRESSURE -> if (usePressureSubmode) {
                currentUnits.first { it.id == "atm" }
            } else {
                currentUnits.first { it.id == "kwh" }
            }
            ConverterCategory.DATA -> currentUnits.first { it.id == "gb" }
        }
        toUnit = when (selectedCategory) {
            ConverterCategory.LENGTH -> currentUnits.first { it.id == "mi" }
            ConverterCategory.MASS -> currentUnits.first { it.id == "lb" }
            ConverterCategory.TEMPERATURE -> currentUnits.first { it.id == "f" }
            ConverterCategory.TIME -> currentUnits.first { it.id == "min" }
            ConverterCategory.ENERGY_PRESSURE -> if (usePressureSubmode) {
                currentUnits.first { it.id == "pa" }
            } else {
                currentUnits.first { it.id == "j" }
            }
            ConverterCategory.DATA -> currentUnits.first { it.id == "mb" }
        }
    }

    val numericValue = inputText.toDoubleOrNull() ?: 0.0
    val convertedValue = remember(numericValue, fromUnit, toUnit) {
        ConversionEngine.convert(numericValue, fromUnit, toUnit)
    }
    val formattedOutput = remember(convertedValue) {
        ConversionEngine.formatValue(convertedValue)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.appBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "Unit Converters",
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = colors.heroTitle
                    )
                    Text(
                        text = "Real-time scientific & everyday conversions",
                        fontFamily = PlusJakartaSans,
                        fontSize = 13.5.sp,
                        color = colors.heroSubtitle
                    )
                }
            }

            // Category Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ConversionEngine.categories.forEach { category ->
                        val active = category == selectedCategory
                        Surface(
                            modifier = Modifier
                                .testTag("converter_cat_${category.name.lowercase()}")
                                .clickable { selectedCategory = category },
                            shape = RoundedCornerShape(50),
                            color = if (active) ShieldBlueBottom else colors.panelSurface,
                            border = BorderStroke(1.dp, if (active) ShieldBlueBottom else colors.panelBorder)
                        ) {
                            Text(
                                text = category.label,
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (active) Color.White else colors.heroTitle,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Submode switch for Energy & Pressure
            if (selectedCategory == ConverterCategory.ENERGY_PRESSURE) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SubModeChip(
                            label = "Energy (J, cal, kWh)",
                            active = !usePressureSubmode,
                            onClick = { usePressureSubmode = false },
                            modifier = Modifier.weight(1f)
                        )
                        SubModeChip(
                            label = "Pressure (Pa, atm, bar)",
                            active = usePressureSubmode,
                            onClick = { usePressureSubmode = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Main Conversion Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.cardSurface,
                    shadowElevation = 4.dp,
                    border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // FROM Row
                        Text(
                            text = "FROM",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = inputText,
                                onValueChange = { next ->
                                    if (next.isEmpty() || next == "-" || next.matches(Regex("-?\\d*\\.?\\d*"))) {
                                        inputText = next
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal
                                ),
                                textStyle = androidx.compose.ui.text.TextStyle(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = InkPrimary
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ShieldBlueBottom,
                                    unfocusedBorderColor = Color(0xFFD0D7E2),
                                    focusedContainerColor = Color(0xFFF8FAFC),
                                    unfocusedContainerColor = Color(0xFFF8FAFC)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("converter_value_input")
                            )
                            UnitSelectorPill(
                                selected = fromUnit,
                                options = units,
                                onSelect = { fromUnit = it },
                                tag = "converter_from_unit"
                            )
                        }

                        // Swap Button Divider
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            HorizontalDivider(color = colors.cardDivider)
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("converter_swap_button")
                                    .clip(CircleShape)
                                    .clickable {
                                        val tmp = fromUnit
                                        fromUnit = toUnit
                                        toUnit = tmp
                                    },
                                shape = CircleShape,
                                color = Color(0xFF252946),
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.SwapVert,
                                        contentDescription = stringResource(R.string.cd_swap_units),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }

                        // TO Row
                        Text(
                            text = "TO",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp,
                            letterSpacing = 0.8.sp,
                            color = InkSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF0F4FA))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = formattedOutput,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = ShieldBlueBottom,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("converter_result_text")
                                )
                                IconButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(
                                            ClipData.newPlainText(
                                                "OmniSolve Conversion",
                                                "$formattedOutput ${toUnit.symbol}"
                                            )
                                        )
                                        Toast.makeText(context, "Copied $formattedOutput ${toUnit.symbol}", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_copy_result),
                                        tint = InkSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            UnitSelectorPill(
                                selected = toUnit,
                                options = units,
                                onSelect = { toUnit = it },
                                tag = "converter_to_unit"
                            )
                        }
                    }
                }
            }

            // All Units Live Breakdown
            item {
                Text(
                    text = "All ${units.first().group} Equivalents",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = colors.sectionHeading,
                    modifier = Modifier.padding(start = 2.dp, top = 4.dp)
                )
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.cardSurface,
                    shadowElevation = 2.dp,
                    border = if (colors.isLightMode) BorderStroke(1.dp, colors.cardBorder) else null
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        units.forEachIndexed { idx, target ->
                            val value = ConversionEngine.formatValue(
                                ConversionEngine.convert(numericValue, fromUnit, target)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { toUnit = target }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = target.label,
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = target.symbol,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 11.5.sp,
                                        color = InkSecondary
                                    )
                                }
                                Text(
                                    text = "$value ${target.symbol}",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp,
                                    color = if (target.id == toUnit.id) ShieldBlueBottom else InkPrimary
                                )
                            }
                            if (idx < units.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = colors.cardDivider
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubModeChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalOmniColors.current
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (active) Color(0xFF0C6F7D) else colors.panelSurface,
        border = BorderStroke(1.dp, if (active) Color(0xFF0C6F7D) else colors.panelBorder)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (active) Color.White else colors.heroTitle,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun UnitSelectorPill(
    selected: UnitDef,
    options: List<UnitDef>,
    onSelect: (UnitDef) -> Unit,
    tag: String
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Surface(
            modifier = Modifier
                .height(48.dp)
                .testTag(tag)
                .clickable { expanded = true },
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF252946)
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${selected.symbol} ▾",
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${option.label} (${option.symbol})",
                            fontFamily = PlusJakartaSans,
                            fontWeight = if (option.id == selected.id) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
