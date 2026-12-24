package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BadgeBiology
import com.example.ui.theme.BadgeChemistry
import com.example.ui.theme.BadgeCs
import com.example.ui.theme.BadgeMath
import com.example.ui.theme.BadgePhysics
import com.example.ui.theme.GradeElementary
import com.example.ui.theme.GradeHigh
import com.example.ui.theme.GradeMiddle
import com.example.ui.theme.GradeUniversity

enum class SubjectId(
    val categoryLabel: String,
    val title: String,
    val subtitle: String,
    val badgeColor: Color
) {
    MATHEMATICS(
        categoryLabel = "MATHEMATICS",
        title = "Mathematics",
        subtitle = "Calculus, Algebra, Geometry",
        badgeColor = BadgeMath
    ),
    PHYSICS(
        categoryLabel = "PHYSICS",
        title = "Physics",
        subtitle = "Mechanics, E&M, Waves",
        badgeColor = BadgePhysics
    ),
    CHEMISTRY(
        categoryLabel = "CHEMISTRY",
        title = "Chemistry",
        subtitle = "Periodic Table, Reactions",
        badgeColor = BadgeChemistry
    ),
    BIOLOGY(
        categoryLabel = "BIOLOGY",
        title = "Biology",
        subtitle = "Genetics, Cell, Anatomy",
        badgeColor = BadgeBiology
    ),
    COMPUTER_SCIENCE(
        categoryLabel = "COMPUTER\nSCIENCE",
        title = "Computer Science",
        subtitle = "Programming, Algorithms",
        badgeColor = BadgeCs
    )
}

enum class GradeLevel(
    val title: String,
    val gradeRange: String,
    val accentColor: Color,
    val order: Int
) {
    ELEMENTARY("Elementary School", "Grades 1–5", GradeElementary, 1),
    MIDDLE("Middle School", "Grades 6–8", GradeMiddle, 2),
    HIGH("High School", "Grades 9–12", GradeHigh, 3),
    UNIVERSITY("University / Undergraduate", "College Level", GradeUniversity, 4)
}

data class TopicItem(
    val id: String,
    val subject: SubjectId,
    val gradeLevel: GradeLevel,
    val title: String,
    val description: String,
    val sampleProblems: List<String>
)

object AcademicCatalog {
    val allSubjects: List<SubjectId> = listOf(
        SubjectId.MATHEMATICS,
        SubjectId.PHYSICS,
        SubjectId.CHEMISTRY,
        SubjectId.BIOLOGY,
        SubjectId.COMPUTER_SCIENCE
    )

    val allGradeLevels: List<GradeLevel> = listOf(
        GradeLevel.ELEMENTARY,
        GradeLevel.MIDDLE,
        GradeLevel.HIGH,
        GradeLevel.UNIVERSITY
    )

    val topics: List<TopicItem> = listOf(
        // ==================== MATHEMATICS ====================
        TopicItem(
            "math_arithmetic", SubjectId.MATHEMATICS, GradeLevel.ELEMENTARY,
            "Arithmetic & Fractions",
            "Operations, decimals, and stacked fractions",
            listOf(
                "Add the fractions 3/4 + 5/6 and simplify to lowest terms.",
                "A bookstore packs 288 books equally into 12 boxes. How many books go in each box?",
                "Compute 2.45 × 3.2 showing place value steps."
            )
        ),
        TopicItem(
            "math_basic_geo", SubjectId.MATHEMATICS, GradeLevel.ELEMENTARY,
            "Basic Shapes & Perimeter",
            "Area, perimeter, and angle classification",
            listOf(
                "Find the area and perimeter of a rectangle with length 14 cm and width 9 cm.",
                "A triangle has base 10 m and height 7 m. What is its area?"
            )
        ),
        TopicItem(
            "math_pre_algebra", SubjectId.MATHEMATICS, GradeLevel.MIDDLE,
            "Pre-Algebra & Ratios",
            "Proportions, percentages, and linear expressions",
            listOf(
                "Solve for x: 5x - 7 = 2x + 14",
                "A jacket originally priced at $80 is discounted by 25%. What is the final price?",
                "If 3 notebooks cost $7.50, how much do 8 notebooks cost?"
            )
        ),
        TopicItem(
            "math_geometry", SubjectId.MATHEMATICS, GradeLevel.MIDDLE,
            "Geometry & Pythagoras",
            "Right triangles, circles, volume, and surface area",
            listOf(
                "A right triangle has legs a = 9 cm and b = 12 cm. Find the hypotenuse c.",
                "Calculate the volume and surface area of a cylinder with radius 4 cm and height 10 cm."
            )
        ),
        TopicItem(
            "math_algebra", SubjectId.MATHEMATICS, GradeLevel.HIGH,
            "Algebra & Quadratics",
            "Quadratic equations, polynomials, and logarithms",
            listOf(
                "Solve 2x² - 5x - 3 = 0 using the quadratic formula.",
                "Solve for x: log₂(x - 1) = 4",
                "Factor completely: x³ - 27"
            )
        ),
        TopicItem(
            "math_trig", SubjectId.MATHEMATICS, GradeLevel.HIGH,
            "Trigonometry",
            "Sine, cosine, unit circle, and identities",
            listOf(
                "In a right triangle, the opposite side is 5 and the hypotenuse is 13. Find sin θ, cos θ, and tan θ.",
                "Verify the identity (1 - cos²θ) / sin θ = sin θ"
            )
        ),
        TopicItem(
            "math_calculus", SubjectId.MATHEMATICS, GradeLevel.UNIVERSITY,
            "Calculus",
            "Limits, derivatives, integrals, and series",
            listOf(
                "Find the derivative of f(x) = 3x⁴ - 2e^(2x) + ln(x).",
                "Evaluate the definite integral ∫₀² (3x² + 2x) dx.",
                "Evaluate the limit lim(x→0) sin(5x) / x."
            )
        ),
        TopicItem(
            "math_linalg", SubjectId.MATHEMATICS, GradeLevel.UNIVERSITY,
            "Linear Algebra & ODEs",
            "Matrices, eigenvalues, and differential equations",
            listOf(
                "Find the eigenvalues of the 2×2 matrix [[4, 1], [2, 3]].",
                "Solve the first-order separable ODE: dy/dx = 2xy with y(0) = 3."
            )
        ),

        // ==================== PHYSICS ====================
        TopicItem(
            "phys_motion_elem", SubjectId.PHYSICS, GradeLevel.ELEMENTARY,
            "Speed, Time & Light",
            "Simple distance-speed-time and shadows",
            listOf(
                "A bicycle travels 60 meters in 12 seconds. What is its average speed?",
                "How far does a train travel in 3 hours if it moves at 80 km/h?"
            )
        ),
        TopicItem(
            "phys_forces_mid", SubjectId.PHYSICS, GradeLevel.MIDDLE,
            "Forces & Energy",
            "Gravity, work, potential and kinetic energy",
            listOf(
                "What force is required to accelerate a 15 kg sled at 2.4 m/s²?",
                "Calculate the kinetic energy of a 2 kg ball moving at 6 m/s."
            )
        ),
        TopicItem(
            "phys_circuits_mid", SubjectId.PHYSICS, GradeLevel.MIDDLE,
            "Basic Circuits",
            "Ohm's law, voltage, current, and resistance",
            listOf(
                "A 12 V battery is connected to a 4 Ω resistor. Find the current and power dissipated.",
                "Three resistors of 2 Ω, 4 Ω, and 6 Ω are connected in series. Find total resistance."
            )
        ),
        TopicItem(
            "phys_kinematics", SubjectId.PHYSICS, GradeLevel.HIGH,
            "Mechanics & Projectiles",
            "2D motion, Newton's laws, and momentum",
            listOf(
                "A ball is launched at 20 m/s at a 30° angle above horizontal. Find its maximum height and range (g = 9.8 m/s²).",
                "A 1000 kg car moving at 15 m/s collides elastically with a stationary 1000 kg car. Find their velocities."
            )
        ),
        TopicItem(
            "phys_waves", SubjectId.PHYSICS, GradeLevel.HIGH,
            "Waves, Sound & Optics",
            "Frequency, wavelength, Snell's law, and lenses",
            listOf(
                "A sound wave in air has frequency 440 Hz and speed 343 m/s. Find its wavelength.",
                "Light passes from air (n=1.00) into glass (n=1.50) at a 40° incidence angle. Find the angle of refraction."
            )
        ),
        TopicItem(
            "phys_em", SubjectId.PHYSICS, GradeLevel.UNIVERSITY,
            "Electromagnetism",
            "Coulomb's law, Gauss's law, and Maxwell's equations",
            listOf(
                "Two point charges q₁ = +3 μC and q₂ = -5 μC are 0.2 m apart. Calculate the electrostatic force between them.",
                "Find the magnetic field at the center of a circular loop of radius 5 cm carrying 4 A of current."
            )
        ),
        TopicItem(
            "phys_quantum", SubjectId.PHYSICS, GradeLevel.UNIVERSITY,
            "Thermodynamics & Quantum",
            "Entropy, Carnot efficiency, and de Broglie waves",
            listOf(
                "A Carnot engine operates between 600 K and 300 K. Find its maximum efficiency.",
                "Calculate the de Broglie wavelength of an electron moving at 2.0 × 10⁶ m/s."
            )
        ),

        // ==================== CHEMISTRY ====================
        TopicItem(
            "chem_matter", SubjectId.CHEMISTRY, GradeLevel.ELEMENTARY,
            "States of Matter",
            "Solids, liquids, gases, and simple mixtures",
            listOf(
                "A block of wood has a mass of 150 g and volume of 300 cm³. Find its density and tell if it floats in water.",
                "List the phase changes from ice at -5°C to steam at 110°C."
            )
        ),
        TopicItem(
            "chem_atoms", SubjectId.CHEMISTRY, GradeLevel.MIDDLE,
            "Periodic Table & Atoms",
            "Protons, neutrons, electrons, and isotopes",
            listOf(
                "Carbon-14 has atomic number 6 and mass number 14. Find its protons, neutrons, and electrons.",
                "Balance the chemical equation: H₂ + O₂ → H₂O"
            )
        ),
        TopicItem(
            "chem_stoich", SubjectId.CHEMISTRY, GradeLevel.HIGH,
            "Stoichiometry & Reactions",
            "Moles, molar mass, and limiting reactants",
            listOf(
                "How many grams of H₂O are produced when 4.0 moles of H₂ react completely with excess O₂?",
                "Balance and classify: Fe + O₂ → Fe₂O₃"
            )
        ),
        TopicItem(
            "chem_equilibrium", SubjectId.CHEMISTRY, GradeLevel.HIGH,
            "Acids, Bases & Equilibrium",
            "pH calculations, buffers, and Le Chatelier's principle",
            listOf(
                "Calculate the pH of a 0.0025 M HCl solution.",
                "For N₂(g) + 3H₂(g) ⇌ 2NH₃(g), write the equilibrium expression Kc and predict the shift when pressure increases."
            )
        ),
        TopicItem(
            "chem_thermo", SubjectId.CHEMISTRY, GradeLevel.UNIVERSITY,
            "Physical & Quantum Chemistry",
            "Gibbs free energy, kinetics, and Nernst equation",
            listOf(
                "Given ΔH° = -92.4 kJ/mol and ΔS° = -198.8 J/(mol·K), find ΔG° at 298 K and determine spontaneity.",
                "A first-order reaction has rate constant k = 0.035 s⁻¹. Calculate its half-life."
            )
        ),

        // ==================== BIOLOGY ====================
        TopicItem(
            "bio_living", SubjectId.BIOLOGY, GradeLevel.ELEMENTARY,
            "Plants & Food Chains",
            "Photosynthesis basics and ecosystems",
            listOf(
                "Write the balanced word and chemical equation for photosynthesis and explain the role of chlorophyll.",
                "Trace energy flow through a forest food chain with 4 trophic levels."
            )
        ),
        TopicItem(
            "bio_cell", SubjectId.BIOLOGY, GradeLevel.MIDDLE,
            "Cells & Mitosis",
            "Organelles, plant vs animal cells, and cell division",
            listOf(
                "Compare the function of mitochondria and chloroplasts in eukaryotic cells.",
                "If a cell starts with 46 chromosomes, how many chromosomes does each daughter cell have after mitosis vs meiosis?"
            )
        ),
        TopicItem(
            "bio_genetics", SubjectId.BIOLOGY, GradeLevel.HIGH,
            "Genetics & Punnett Squares",
            "Mendelian ratios, DNA replication, and transcription",
            listOf(
                "Two heterozygous tall pea plants (Tt × Tt) are crossed. Find the genotype and phenotype ratios.",
                "Transcribe the DNA template strand 3'-TACGGCATC-5' into mRNA and translate to amino acids."
            )
        ),
        TopicItem(
            "bio_anatomy", SubjectId.BIOLOGY, GradeLevel.HIGH,
            "Human Anatomy & Physiology",
            "Circulatory, respiratory, and nervous systems",
            listOf(
                "Calculate cardiac output if heart rate is 72 bpm and stroke volume is 70 mL.",
                "Explain how negative feedback regulates blood glucose via insulin and glucagon."
            )
        ),
        TopicItem(
            "bio_biochem", SubjectId.BIOLOGY, GradeLevel.UNIVERSITY,
            "Molecular Biology & Kinetics",
            "Enzyme kinetics, Hardy-Weinberg, and gene regulation",
            listOf(
                "In a population of 1,000 individuals, 90 express a recessive trait (aa). Calculate q, p, and heterozygote frequency.",
                "Using the Michaelis-Menten equation, find v when Vmax = 100 μM/min, Km = 20 μM, and [S] = 60 μM."
            )
        ),

        // ==================== COMPUTER SCIENCE ====================
        TopicItem(
            "cs_logic", SubjectId.COMPUTER_SCIENCE, GradeLevel.ELEMENTARY,
            "Logic & Binary Basics",
            "Patterns, counting in binary, and simple steps",
            listOf(
                "Convert the decimal number 25 into an 8-bit binary number.",
                "Write step-by-step pseudocode to find the largest of three numbers."
            )
        ),
        TopicItem(
            "cs_programming", SubjectId.COMPUTER_SCIENCE, GradeLevel.MIDDLE,
            "Programming Fundamentals",
            "Variables, loops, conditionals, and functions",
            listOf(
                "Write a function to check if a given integer n is a prime number and trace it for n = 17.",
                "Convert the binary number 101101₂ to decimal and hexadecimal."
            )
        ),
        TopicItem(
            "cs_data_structures", SubjectId.COMPUTER_SCIENCE, GradeLevel.HIGH,
            "Data Structures & Big-O",
            "Arrays, stacks, queues, trees, and time complexity",
            listOf(
                "Compare the time complexity of Binary Search vs Linear Search on a sorted array of n = 1,024 items.",
                "Trace a stack performing: push(4), push(9), pop(), push(2), peek()."
            )
        ),
        TopicItem(
            "cs_algorithms", SubjectId.COMPUTER_SCIENCE, GradeLevel.UNIVERSITY,
            "Algorithms & Complexity",
            "Dynamic programming, graphs, and Master Theorem",
            listOf(
                "Solve the recurrence T(n) = 2T(n/2) + n using the Master Theorem.",
                "Trace Dijkstra's algorithm on a weighted graph with nodes A→B(4), A→C(2), C→B(1), B→D(5), C→D(8)."
            )
        )
    )

    fun topicsFor(subject: SubjectId, gradeLevel: GradeLevel): List<TopicItem> =
        topics.filter { it.subject == subject && it.gradeLevel == gradeLevel }

    fun findTopic(id: String): TopicItem? = topics.find { it.id == id }
}
