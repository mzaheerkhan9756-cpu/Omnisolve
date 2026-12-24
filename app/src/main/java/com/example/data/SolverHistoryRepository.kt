package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray

data class SolutionRecord(
    val id: Long = 0,
    val title: String,
    val subject: SubjectId,
    val gradeLevel: GradeLevel,
    val topicTitle: String,
    val problemText: String,
    val givenData: String,
    val formulaUsed: String,
    val steps: List<String>,
    val finalAnswer: String,
    val timestamp: Long = System.currentTimeMillis()
)

class SolverHistoryRepository(private val dao: SolverHistoryDao) {
    val history: Flow<List<SolverHistoryEntity>> = dao.observeAll()

    suspend fun seedDefaultsIfEmpty() {
        if (dao.count() == 0) {
            val now = System.currentTimeMillis()
            dao.insertAll(
                listOf(
                    SolverHistoryEntity(
                        title = "Quadratic Equation",
                        subjectName = SubjectId.MATHEMATICS.name,
                        gradeLevelName = GradeLevel.HIGH.name,
                        topicTitle = "Algebra & Quadratics",
                        problemText = "Solve \$2x^2 - 5x - 3 = 0\$ using the quadratic formula.",
                        givenData = "Standard form \$ax^2 + bx + c = 0\$ with coefficients \$a = 2\$, \$b = -5\$, and \$c = -3\$.",
                        formulaUsed = "\$\$x = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}\$\$",
                        stepsJson = JSONArray(
                            listOf(
                                "Compute the discriminant: \$\\Delta = b^2 - 4ac = (-5)^2 - 4(2)(-3) = 25 + 24 = 49\$.",
                                "Take the square root of the discriminant: \$\\sqrt{\\Delta} = \\sqrt{49} = 7\$.",
                                "Substitute into the quadratic formula: \$x = \\frac{5 \\pm 7}{4}\$.",
                                "Evaluate both roots: \$x_1 = \\frac{5 + 7}{4} = \\frac{12}{4} = 3\$ and \$x_2 = \\frac{5 - 7}{4} = \\frac{-2}{4} = -\\frac{1}{2}\$."
                            )
                        ).toString(),
                        finalAnswer = "\$\$x = 3 \\quad \\text{or} \\quad x = -\\frac{1}{2}\$\$",
                        timestamp = now
                    ),
                    SolverHistoryEntity(
                        title = "Chemical Equilibrium",
                        subjectName = SubjectId.CHEMISTRY.name,
                        gradeLevelName = GradeLevel.HIGH.name,
                        topicTitle = "Acids, Bases & Equilibrium",
                        problemText = "For \$\$\\ce{N2(g) + 3H2(g) <=> 2NH3(g)}\$\$, write the equilibrium expression \$K_c\$ and predict the shift when pressure increases.",
                        givenData = "Balanced Haber-Bosch gas reaction: 1 mol \$\\ce{N2(g)}\$ + 3 mol \$\\ce{H2(g)}\$ (4 mol gas reactants) in equilibrium with 2 mol \$\\ce{NH3(g)}\$ (2 mol gas products).",
                        formulaUsed = "\$\$K_c = \\frac{[\\ce{NH3}]^2}{[\\ce{N2}][\\ce{H2}]^3}\$\$",
                        stepsJson = JSONArray(
                            listOf(
                                "Place the molar concentration of the product raised to its stoichiometric coefficient in the numerator: \$[\\ce{NH3}]^2\$.",
                                "Place reactant concentrations raised to their coefficients in the denominator: \$[\\ce{N2}]^1[\\ce{H2}]^3\$.",
                                "Count moles of gas on each side: left side has \$1 + 3 = 4\\text{ mol}\$; right side has \$2\\text{ mol}\$.",
                                "By Le Chatelier's Principle, increasing pressure shifts equilibrium toward fewer gas moles — to the right, producing more \$\\ce{NH3}\$."
                            )
                        ).toString(),
                        finalAnswer = "\$K_c = \\frac{[\\ce{NH3}]^2}{[\\ce{N2}][\\ce{H2}]^3}\$; equilibrium shifts **right** toward \$\\ce{NH3}\$.",
                        timestamp = now - 60_000L
                    ),
                    SolverHistoryEntity(
                        title = "Projectile Motion Range",
                        subjectName = SubjectId.PHYSICS.name,
                        gradeLevelName = GradeLevel.HIGH.name,
                        topicTitle = "Mechanics & Projectiles",
                        problemText = "A ball is launched at \$v_0 = 20\\text{ m/s}\$ at an angle of \$\\theta = 30^\\circ\$ above horizontal. Find its maximum height and range (\$g = 9.8\\text{ m/s}^2\$).",
                        givenData = "Initial speed \$v_0 = 20\\text{ m/s}\$, launch angle \$\\theta = 30^\\circ\$, gravitational acceleration \$g = 9.8\\text{ m/s}^2\$.",
                        formulaUsed = "\$\$H = \\frac{v_0^2 \\sin^2\\theta}{2g}, \\quad R = \\frac{v_0^2 \\sin(2\\theta)}{g}\$\$",
                        stepsJson = JSONArray(
                            listOf(
                                "Compute trig values: \$\\sin(30^\\circ) = 0.5\$ and \$\\sin(60^\\circ) = \\frac{\\sqrt{3}}{2} \\approx 0.866\$.",
                                "Maximum height: \$H = \\frac{20^2 \\times 0.5^2}{2 \\times 9.8} = \\frac{100}{19.6} \\approx 5.10\\text{ m}\$.",
                                "Horizontal range: \$R = \\frac{20^2 \\times 0.866}{9.8} = \\frac{346.4}{9.8} \\approx 35.35\\text{ m}\$."
                            )
                        ).toString(),
                        finalAnswer = "\$H \\approx 5.10\\text{ m}, \\quad R \\approx 35.35\\text{ m}\$",
                        timestamp = now - 120_000L
                    )
                )
            )
        }
    }

    suspend fun save(record: SolutionRecord): Long {
        val entity = SolverHistoryEntity(
            title = record.title,
            subjectName = record.subject.name,
            gradeLevelName = record.gradeLevel.name,
            topicTitle = record.topicTitle,
            problemText = record.problemText,
            givenData = record.givenData,
            formulaUsed = record.formulaUsed,
            stepsJson = JSONArray(record.steps).toString(),
            finalAnswer = record.finalAnswer,
            timestamp = record.timestamp
        )
        return dao.insert(entity)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.clearAll()

    companion object {
        fun entityToRecord(entity: SolverHistoryEntity): SolutionRecord {
            val subject = runCatching { SubjectId.valueOf(entity.subjectName) }
                .getOrDefault(SubjectId.MATHEMATICS)
            val grade = runCatching { GradeLevel.valueOf(entity.gradeLevelName) }
                .getOrDefault(GradeLevel.HIGH)
            val steps = runCatching {
                val arr = JSONArray(entity.stepsJson)
                (0 until arr.length()).map { arr.getString(it) }
            }.getOrDefault(listOf(entity.stepsJson))

            return SolutionRecord(
                id = entity.id,
                title = entity.title,
                subject = subject,
                gradeLevel = grade,
                topicTitle = entity.topicTitle,
                problemText = entity.problemText,
                givenData = entity.givenData,
                formulaUsed = entity.formulaUsed,
                steps = steps,
                finalAnswer = entity.finalAnswer,
                timestamp = entity.timestamp
            )
        }
    }
}
