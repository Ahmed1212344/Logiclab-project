package com.legendAhmed.logiclab.core.simulation

import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Lesson
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.model.Role

private fun Node.configureRoles(pattern: String): Node {
    for (i in 0 until 14) {
        if (i == 6 || i == 13) {
            roles[i] = Role.NC
            continue
        }
        roles[i] = when (pattern.getOrNull(i)) {
            'I' -> Role.IN
            'O' -> Role.OUT
            else -> Role.NC
        }
    }
    return this
}

private fun Circuit.nandGate(ic: Node, gateIdx: Int, a: Pair<Node, Int>, b: Pair<Node, Int>): Pair<Node, Int> {
    val (in0, in1, out) = when (gateIdx) {
        0 -> Triple(0, 1, 2)
        1 -> Triple(3, 4, 5)
        2 -> Triple(7, 8, 9)
        else -> Triple(10, 11, 12)
    }
    connect(a.first, a.second, ic, in0)
    connect(b.first, b.second, ic, in1)
    return ic to out
}

private fun Circuit.twoInGate(ic: Node, gateIdx: Int, a: Pair<Node, Int>, b: Pair<Node, Int>): Pair<Node, Int> =
    nandGate(ic, gateIdx, a, b)

private fun Circuit.threeInGate(ic: Node, gateIdx: Int, a: Pair<Node, Int>, b: Pair<Node, Int>, c: Pair<Node, Int>): Pair<Node, Int> {
    val (i0, i1, i2, out) = when (gateIdx) {
        0 -> listOf(0, 1, 2, 3)
        1 -> listOf(4, 5, 7, 8)
        else -> listOf(9, 10, 11, 12)
    }
    connect(a.first, a.second, ic, i0)
    connect(b.first, b.second, ic, i1)
    connect(c.first, c.second, ic, i2)
    return ic to out
}

private fun Circuit.invGate(ic: Node, gateIdx: Int, a: Pair<Node, Int>): Pair<Node, Int> {
    val (inp, out) = when (gateIdx) {
        0 -> 0 to 1
        1 -> 2 to 3
        2 -> 4 to 5
        3 -> 7 to 8
        4 -> 9 to 10
        else -> 11 to 12
    }
    connect(a.first, a.second, ic, inp)
    return ic to out
}

// Exact 14-pin pattern for 3x 3-input gates (pins 6 and 13 are GND/VCC):
// 0:I 1:I 2:I 3:O 4:I 5:I 6:N(GND) 7:I 8:O 9:I 10:I 11:I 12:O 13:N(VCC)
private const val PATTERN_3IN_3GATES = "IIIOIINIOIIION"

// Exact 14-pin pattern for 2x 4-input gates:
// 0:I 1:I 2:I 3:I 4:O 5:N 6:N(GND) 7:I 8:I 9:I 10:I 11:O 12:N 13:N(VCC)
private const val PATTERN_4IN_2GATES = "IIIIONNIIIIONN"

val curriculumLessons = listOf(
    // --- Combinational Logic: NAND-only Arithmetic ---
    Lesson(
        name = "Half Adder (NAND)",
        idea = "Builds Sum (S) and Carry (C) strictly from 5 NAND gates across two 7400 ICs.",
        table = "A B | S C\n0 0 | 0 0\n0 1 | 1 0\n1 0 | 1 0\n1 1 | 0 1\n5× NAND (7400)",
        key = "HALFNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Full Adder (NAND)",
        idea = "Adds A, B, and Cin using exactly 9 NAND gates with zero XOR or OR chips.",
        table = "A B Ci | S Co\n0 0 0  | 0 0\n0 1 1  | 0 1\n1 0 1  | 0 1\n1 1 1  | 1 1\n9× NAND (7400)",
        key = "FULLNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Half Subtractor (NAND)",
        idea = "Builds Difference (D) and Borrow (Bo) strictly from 5 NAND gates (Bo = NAND(t3,t3)).",
        table = "A B | D Bo\n0 0 | 0 0\n0 1 | 1 1\n1 0 | 1 0\n1 1 | 0 0\n5× NAND (7400)",
        key = "HALFSUBNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Full Subtractor (NAND)",
        idea = "Subtracts B + Bin from A using 9 NAND gates (Bo = NAND(t3, t6)).",
        table = "A B Bi | D Bo\n0 0 1  | 1 1\n0 1 0  | 1 1\n1 0 1  | 0 0\n1 1 1  | 1 1\n9× NAND (7400)",
        key = "FULLSUBNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),

    // --- Sequential Logic: JK Flip-Flop (Both Gate & Dedicated Block) ---
    Lesson(
        name = "JK Flip-Flop (NAND Gates)",
        idea = "Classic gated JK feedback structure built from 3-input and 2-input NAND gates. Pulse CLK briefly to avoid latch race during J=K=1.",
        table = "J K CLK | Q_next\n0 0  1  | hold\n1 0  1  | 1 (set)\n0 1  1  | 0 (reset)\n1 1  1  | toggle",
        key = "JKNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "JK Flip-Flop (Edge IC)",
        idea = "Dedicated rising-edge JK-FF block with clean synchronous Hold/Set/Reset/Toggle and asynchronous CLR.",
        table = "J K ↑CLK | Q_next\n0 0  ↑   | Q (hold)\n1 0  ↑   | 1 (set)\n0 1  ↑   | 0 (reset)\n1 1  ↑   | Q' (toggle)",
        key = "JKIC",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),

    // --- Registers & Shift Registers (3-Bit) ---
    Lesson(
        name = "3-Bit Parallel Register",
        idea = "Captures 3 data bits (D2..D0) simultaneously on every rising clock edge with a shared CLR reset.",
        table = "CLR ↑CLK | Q2 Q1 Q0\n 1   x   | 0  0  0\n 0   ↑   | D2 D1 D0",
        key = "REGPAR3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "SISO Shift Register (Right)",
        idea = "Serial-In Serial-Out (3-bit): shifts input SI right through Q0 → Q1 → Q2 (SO) on each clock pulse.",
        table = "Cycle | SI | Q0 Q1 Q2(SO)\n  1   | 1  | 1  0  0\n  2   | 0  | 0  1  0\n  3   | 0  | 0  0  1",
        key = "SISO3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "SIPO Shift Register (Right)",
        idea = "Serial-In Parallel-Out (3-bit): shifts serial bits in from SI and exposes Q0, Q1, and Q2 simultaneously.",
        table = "SI -> Q0 -> Q1 -> Q2\nParallel outs:\nL0=Q0, L1=Q1, L2=Q2\nShifts right on ↑CLK",
        key = "SIPO3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "PISO Shift Register (Right)",
        idea = "Parallel-In Serial-Out (3-bit): set LD=1 to load P0..P2 on ↑CLK, then LD=0 to shift bits serially out at SO (Q2).",
        table = "LD | Operation\n1  | Parallel Load\n0  | Shift Right -> SO\nSO = Q2 output",
        key = "PISO3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "PIPO Shift Register",
        idea = "Parallel-In Parallel-Out (3-bit): loads P0, P1, P2 simultaneously on ↑CLK and outputs Q0, Q1, Q2 directly.",
        table = "CLR ↑CLK | Q2 Q1 Q0\n 1   x   | 0  0  0\n 0   ↑   | P2 P1 P0",
        key = "PIPO3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "Bidirectional Shift Register",
        idea = "3-bit Left/Right shift register: set R/L'=1 to shift right (SI_R → Q0 → Q1 → Q2) or R/L'=0 to shift left (SI_L → Q2 → Q1 → Q0).",
        table = "R/L' | Shift Dir\n 1   | Right (Q0→Q1→Q2)\n 0   | Left  (Q2→Q1→Q0)\nUpdates on ↑CLK",
        key = "BIDIRSHIFT3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),
    Lesson(
        name = "Universal Shift Register",
        idea = "Full 3-bit 4-mode register controlled by S1,S0: Hold, Shift Right, Shift Left, and Parallel Load.",
        table = "S1 S0 | Mode\n0  0  | Hold (Q)\n0  1  | Shift Right\n1  0  | Shift Left\n1  1  | Parallel Load",
        key = "UNIVSHIFT3",
        mode = Mode.NORMAL,
        category = LessonCategory.REGISTERS
    ),

    // --- Counters (2-Bit & 3-Bit) with MOD-Number Explanations ---
    Lesson(
        name = "Async Up Counter (2-Bit, MOD-4)",
        idea = "Ripple counter: Q0' clocks Q1. MOD-number is the total unique states before repeating: MOD = 2² = 4 (0→1→2→3→0).",
        table = "Pulse | Q1 Q0 | Dec\n  0   | 0  0  |  0\n  1   | 0  1  |  1\n  2   | 1  0  |  2\n  3   | 1  1  |  3\nMOD = 4 states",
        key = "ASYNCUP2",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Async Up Counter (3-Bit, MOD-8)",
        idea = "3-stage ripple up counter: each flip-flop divides clock frequency by 2. MOD = 2³ = 8 states (0..7).",
        table = "MOD = 2^n = 2³ = 8\n000 → 001 → 010 → 011\n100 → 101 → 110 → 111\n→ repeats at 000",
        key = "ASYNCUP3",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Async Down Counter (3-Bit, MOD-8)",
        idea = "Ripple down counter: Q (instead of Q') clocks the next stage, counting backwards 7→6→5→4→3→2→1→0 (MOD-8).",
        table = "MOD = 8 (Down)\n111 → 110 → 101 → 100\n011 → 010 → 001 → 000\nQ drives next CLK",
        key = "ASYNCDOWN3",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Async MOD-6 Counter",
        idea = "MOD-6 means 6 states (0..5). Since 2² < 6 ≤ 2³, we need 3 FFs. AND(Q2,Q1) detects 6 (110) and pulses CLR back to 0.",
        table = "MOD-N rule: 2^n ≥ N\nMOD-6: n=3 FFs\nStates: 0,1,2,3,4,5\n6 (110) -> CLR -> 0",
        key = "ASYNCMOD6",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Sync Up Counter (T-FF, 3-Bit)",
        idea = "Common clock drives all T-FFs together: T0=1, T1=Q0, T2=Q0·Q1. Counts 0..7 (MOD-8) with zero ripple delay.",
        table = "T0 = 1\nT1 = Q0\nT2 = Q0 · Q1\nCommon ↑CLK (MOD-8)\n0→1→2→3→4→5→6→7→0",
        key = "SYNCUPT3",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Sync Down Counter (T-FF, 3-Bit)",
        idea = "Common clock drives all T-FFs together: T0=1, T1=Q0', T2=Q0'·Q1'. Counts 7..0 (MOD-8) synchronously.",
        table = "T0 = 1\nT1 = Q0'\nT2 = Q0' · Q1'\nCommon ↑CLK (MOD-8)\n7→6→5→4→3→2→1→0→7",
        key = "SYNCDOWNT3",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Sync Up/Down Counter (T-FF)",
        idea = "Direction switch U/D' selects Q chains (Up=1) or Q' chains (Down=0) feeding T1 and T2 on a shared clock.",
        table = "U/D'=1 (Up):   0→1→..7\nU/D'=0 (Down): 7→6→..0\nT1 = U·Q0 + U'·Q0'\nT2 = U·Q0·Q1 + U'·Q0'·Q1'",
        key = "SYNCUDT3",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),
    Lesson(
        name = "Sync MOD-5 Counter (T-FF)",
        idea = "MOD-5 requires n=3 FFs (2³=8 ≥ 5) and cycles cleanly 0→1→2→3→4→0 using synchronous T-FF excitation equations.",
        table = "States: 0,1,2,3,4\n(MOD = 5, 3 T-FFs)\nT0 = Q2'\nT1 = Q0\nT2 = Q1·Q0 + Q2",
        key = "SYNCMOD5",
        mode = Mode.NORMAL,
        category = LessonCategory.COUNTERS
    ),

    // --- Memory (RAM & ROM) ---
    Lesson(
        name = "Memory Unit Overview",
        idea = "k address lines feed an internal Decoder to select one of 2^k words, each n bits wide, controlled by Enable and Read/Write.",
        table = "k addr lines -> 2^k words\nn bits/word\nHere: k=2, n=4 (2²×4)\nEN enables decoder\nRead/Write direction",
        key = "MEMUNIT_OV",
        mode = Mode.NORMAL,
        category = LessonCategory.MEMORY
    ),
    Lesson(
        name = "Binary Cell — Gates (BC)",
        idea = "Select (SEL) and Read/Write (1=Read, 0=Write) steer S/R into a NOR latch and gated output AND gate.",
        table = "SEL R/W IN | Action\n 0   x   x | Deselect\n 1   0   0 | Write 0\n 1   0   1 | Write 1\n 1   1   x | Read Q",
        key = "BC_GATES",
        mode = Mode.NORMAL,
        category = LessonCategory.MEMORY
    ),
    Lesson(
        name = "2×2 RAM with Decoder",
        idea = "2×4 Decoder (EN + A0) selects Word 0 or Word 1, 4 BC blocks, shared R/W (1=Read, 0=Write), and column OR outputs.",
        table = "EN A0 R/W | Action\n0  x   x  | Disabled\n1  0   1  | Read W0 (10)\n1  1   1  | Read W1 (01)\n1  A0  0  | Write D1,D0",
        key = "RAM2X2",
        mode = Mode.NORMAL,
        category = LessonCategory.MEMORY
    ),
    Lesson(
        name = "2×4 Fuse ROM",
        idea = "2×4 Decoder drives word lines into a fixed fuse-dot OR matrix outputting 4-bit stored words (A3..A0).",
        table = "I1 I0 | A3..A0\n0  0  | 0110\n0  1  | 1101\n1  0  | 0101\n1  1  | 0010",
        key = "ROM2X4",
        mode = Mode.NORMAL,
        category = LessonCategory.MEMORY
    )
)

fun buildCurriculumDemo(c: Circuit, key: String): Boolean {
    when (key) {
        "HALFNAND" -> {
            val a = c.add(Kind.SWITCH, 10f, 35f, "A")
            val b = c.add(Kind.SWITCH, 10f, 125f, "B")
            val n1 = c.add(Kind.NAND, 130f, 20f, "7400 #1")
            val n2 = c.add(Kind.NAND, 285f, 20f, "7400 #2")
            val ls = c.add(Kind.LAMP, 435f, 30f, "S")
            val lc = c.add(Kind.LAMP, 435f, 125f, "C")
            val t1 = c.nandGate(n1, 0, a to 0, b to 0)
            val t2 = c.nandGate(n1, 1, a to 0, t1)
            val t3 = c.nandGate(n1, 2, b to 0, t1)
            val sum = c.nandGate(n2, 0, t2, t3)
            val carry = c.nandGate(n2, 1, t1, t1)
            c.connect(sum.first, sum.second, ls, 0)
            c.connect(carry.first, carry.second, lc, 0)
        }

        "FULLNAND" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 105f, "B")
            val ci = c.add(Kind.SWITCH, 10f, 190f, "Cin")
            val n1 = c.add(Kind.NAND, 125f, 20f, "7400 #1")
            val n2 = c.add(Kind.NAND, 270f, 20f, "7400 #2")
            val n3 = c.add(Kind.NAND, 415f, 20f, "7400 #3")
            val ls = c.add(Kind.LAMP, 560f, 45f, "S")
            val lco = c.add(Kind.LAMP, 560f, 135f, "Co")
            val t1 = c.nandGate(n1, 0, a to 0, b to 0)
            val t2 = c.nandGate(n1, 1, a to 0, t1)
            val t3 = c.nandGate(n1, 2, b to 0, t1)
            val s1 = c.nandGate(n1, 3, t2, t3)
            val t4 = c.nandGate(n2, 0, s1, ci to 0)
            val t5 = c.nandGate(n2, 1, s1, t4)
            val t6 = c.nandGate(n2, 2, ci to 0, t4)
            val sum = c.nandGate(n2, 3, t5, t6)
            val co = c.nandGate(n3, 0, t1, t4)
            c.connect(sum.first, sum.second, ls, 0)
            c.connect(co.first, co.second, lco, 0)
        }

        "HALFSUBNAND" -> {
            val a = c.add(Kind.SWITCH, 10f, 35f, "A")
            val b = c.add(Kind.SWITCH, 10f, 125f, "B")
            val n1 = c.add(Kind.NAND, 130f, 20f, "7400 #1")
            val n2 = c.add(Kind.NAND, 285f, 20f, "7400 #2")
            val ld = c.add(Kind.LAMP, 435f, 30f, "D")
            val lbo = c.add(Kind.LAMP, 435f, 125f, "Bo")
            val t1 = c.nandGate(n1, 0, a to 0, b to 0)
            val t2 = c.nandGate(n1, 1, a to 0, t1)
            val t3 = c.nandGate(n1, 2, b to 0, t1)
            val diff = c.nandGate(n2, 0, t2, t3)
            val bout = c.nandGate(n2, 1, t3, t3)
            c.connect(diff.first, diff.second, ld, 0)
            c.connect(bout.first, bout.second, lbo, 0)
        }

        "FULLSUBNAND" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 105f, "B")
            val bi = c.add(Kind.SWITCH, 10f, 190f, "Bin")
            val n1 = c.add(Kind.NAND, 125f, 20f, "7400 #1")
            val n2 = c.add(Kind.NAND, 270f, 20f, "7400 #2")
            val n3 = c.add(Kind.NAND, 415f, 20f, "7400 #3")
            val ld = c.add(Kind.LAMP, 560f, 45f, "D")
            val lbo = c.add(Kind.LAMP, 560f, 135f, "Bo")
            val t1 = c.nandGate(n1, 0, a to 0, b to 0)
            val t2 = c.nandGate(n1, 1, a to 0, t1)
            val t3 = c.nandGate(n1, 2, b to 0, t1)
            val d1 = c.nandGate(n1, 3, t2, t3)
            val t4 = c.nandGate(n2, 0, d1, bi to 0)
            val t5 = c.nandGate(n2, 1, d1, t4)
            val t6 = c.nandGate(n2, 2, bi to 0, t4)
            val diff = c.nandGate(n2, 3, t5, t6)
            val bo = c.nandGate(n3, 0, t3, t6)
            c.connect(diff.first, diff.second, ld, 0)
            c.connect(bo.first, bo.second, lbo, 0)
        }

        "JKNAND" -> {
            val j = c.add(Kind.SWITCH, 10f, 20f, "J")
            val clk = c.add(Kind.BUTTON, 10f, 100f, "CLK")
            val k = c.add(Kind.SWITCH, 10f, 180f, "K")
            val steer = c.add(Kind.NAND, 130f, 35f, "7400 3-IN").configureRoles(PATTERN_3IN_3GATES)
            val latch = c.add(Kind.NAND, 285f, 35f, "7400 S'R'")
            val lq = c.add(Kind.LAMP, 435f, 45f, "Q")
            val lqn = c.add(Kind.LAMP, 435f, 135f, "Q'")
            val gs = c.threeInGate(steer, 0, j to 0, clk to 0, latch to 5)
            val gr = c.threeInGate(steer, 1, k to 0, clk to 0, latch to 2)
            val q = c.nandGate(latch, 0, gs, latch to 5)
            val qn = c.nandGate(latch, 1, gr, q)
            c.connect(q.first, q.second, lq, 0)
            c.connect(qn.first, qn.second, lqn, 0)
        }

        "JKIC" -> {
            val j = c.add(Kind.SWITCH, 10f, 20f, "J").apply { on = true }
            val k = c.add(Kind.SWITCH, 10f, 95f, "K").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 170f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 245f, "CLR")
            val ff = c.add(Kind.JK_FF, 155f, 75f, "JK")
            val lq = c.add(Kind.LAMP, 300f, 55f, "Q")
            val lqn = c.add(Kind.LAMP, 300f, 145f, "Q'")
            c.connect(j, 0, ff, 0)
            c.connect(k, 0, ff, 1)
            c.connect(clk, 0, ff, 2)
            c.connect(clr, 0, ff, 3)
            c.connect(ff, 4, lq, 0)
            c.connect(ff, 5, lqn, 0)
        }

        "REGPAR3" -> {
            val d0 = c.add(Kind.SWITCH, 10f, 15f, "D0")
            val d1 = c.add(Kind.SWITCH, 10f, 95f, "D1").apply { on = true }
            val d2 = c.add(Kind.SWITCH, 10f, 175f, "D2")
            val clk = c.add(Kind.BUTTON, 10f, 255f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 330f, "CLR")
            val ff0 = c.add(Kind.D_FF, 155f, 10f, "FF0")
            val ff1 = c.add(Kind.D_FF, 155f, 125f, "FF1")
            val ff2 = c.add(Kind.D_FF, 155f, 240f, "FF2")
            val l0 = c.add(Kind.LAMP, 290f, 20f, "Q0")
            val l1 = c.add(Kind.LAMP, 290f, 135f, "Q1")
            val l2 = c.add(Kind.LAMP, 290f, 250f, "Q2")
            val hex = c.add(Kind.HEX, 395f, 110f, "HEX")
            listOf(d0 to ff0, d1 to ff1, d2 to ff2).forEach { (sw, ff) ->
                c.connect(sw, 0, ff, 0)
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
            c.connect(ff0, 3, l0, 0); c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, l1, 0); c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, l2, 0); c.connect(ff2, 3, hex, 2)
        }

        "SISO3" -> {
            val si = c.add(Kind.SWITCH, 10f, 40f, "SI").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 145f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 240f, "CLR")
            val ff0 = c.add(Kind.D_FF, 135f, 65f, "Q0")
            val ff1 = c.add(Kind.D_FF, 260f, 65f, "Q1")
            val ff2 = c.add(Kind.D_FF, 385f, 65f, "Q2")
            val so = c.add(Kind.LAMP, 515f, 78f, "SO")
            c.connect(si, 0, ff0, 0)
            c.connect(ff0, 3, ff1, 0)
            c.connect(ff1, 3, ff2, 0)
            c.connect(ff2, 3, so, 0)
            listOf(ff0, ff1, ff2).forEach { ff ->
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
        }

        "SIPO3" -> {
            val si = c.add(Kind.SWITCH, 10f, 40f, "SI").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 145f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 240f, "CLR")
            val ff0 = c.add(Kind.D_FF, 135f, 90f, "Q0")
            val ff1 = c.add(Kind.D_FF, 260f, 90f, "Q1")
            val ff2 = c.add(Kind.D_FF, 385f, 90f, "Q2")
            val l0 = c.add(Kind.LAMP, 140f, 215f, "Q0")
            val l1 = c.add(Kind.LAMP, 265f, 215f, "Q1")
            val l2 = c.add(Kind.LAMP, 390f, 215f, "Q2")
            c.connect(si, 0, ff0, 0)
            c.connect(ff0, 3, ff1, 0)
            c.connect(ff1, 3, ff2, 0)
            c.connect(ff0, 3, l0, 0)
            c.connect(ff1, 3, l1, 0)
            c.connect(ff2, 3, l2, 0)
            listOf(ff0, ff1, ff2).forEach { ff ->
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
        }

        "PISO3" -> {
            val ld = c.add(Kind.SWITCH, 10f, 15f, "LD").apply { on = true }
            val p0 = c.add(Kind.SWITCH, 10f, 90f, "P0").apply { on = true }
            val p1 = c.add(Kind.SWITCH, 10f, 165f, "P1")
            val p2 = c.add(Kind.SWITCH, 10f, 240f, "P2").apply { on = true }
            val clk = c.add(Kind.BUTTON, 10f, 320f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 395f, "CLR")
            val inv = c.add(Kind.NOT, 115f, 15f, "SH'")
            val andIc = c.add(Kind.AND, 115f, 185f, "MUX AND")
            val orIc = c.add(Kind.OR, 240f, 185f, "MUX OR")
            val ff0 = c.add(Kind.D_FF, 365f, 30f, "Q0")
            val ff1 = c.add(Kind.D_FF, 365f, 155f, "Q1")
            val ff2 = c.add(Kind.D_FF, 365f, 280f, "Q2")
            val so = c.add(Kind.LAMP, 495f, 293f, "SO")
            val sh = c.invGate(inv, 0, ld to 0)
            // Stage 0: load P0 when LD=1, else 0
            val s0Ld = c.twoInGate(andIc, 0, ld to 0, p0 to 0)
            c.connect(s0Ld.first, s0Ld.second, ff0, 0)
            // Stage 1: LD·P1 + SH·Q0
            val s1a = c.twoInGate(andIc, 1, ld to 0, p1 to 0)
            val s1b = c.twoInGate(andIc, 2, sh, ff0 to 3)
            val d1 = c.twoInGate(orIc, 0, s1a, s1b)
            c.connect(d1.first, d1.second, ff1, 0)
            // Stage 2: LD·P2 + SH·Q1 (uses second AND IC for 4th/5th gates)
            val andIc2 = c.add(Kind.AND, 240f, 20f, "MUX AND2")
            val s2a = c.twoInGate(andIc2, 0, ld to 0, p2 to 0)
            val s2b = c.twoInGate(andIc2, 1, sh, ff1 to 3)
            val d2 = c.twoInGate(orIc, 1, s2a, s2b)
            c.connect(d2.first, d2.second, ff2, 0)
            c.connect(ff2, 3, so, 0)
            listOf(ff0, ff1, ff2).forEach { ff ->
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
        }

        "PIPO3" -> {
            val p0 = c.add(Kind.SWITCH, 10f, 20f, "P0").apply { on = true }
            val p1 = c.add(Kind.SWITCH, 10f, 105f, "P1")
            val p2 = c.add(Kind.SWITCH, 10f, 190f, "P2").apply { on = true }
            val clk = c.add(Kind.BUTTON, 10f, 275f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 350f, "CLR")
            val ff0 = c.add(Kind.D_FF, 155f, 15f, "FF0")
            val ff1 = c.add(Kind.D_FF, 155f, 130f, "FF1")
            val ff2 = c.add(Kind.D_FF, 155f, 245f, "FF2")
            val l0 = c.add(Kind.LAMP, 295f, 25f, "Q0")
            val l1 = c.add(Kind.LAMP, 295f, 140f, "Q1")
            val l2 = c.add(Kind.LAMP, 295f, 255f, "Q2")
            listOf(p0 to ff0, p1 to ff1, p2 to ff2).forEach { (sw, ff) ->
                c.connect(sw, 0, ff, 0)
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
            c.connect(ff0, 3, l0, 0)
            c.connect(ff1, 3, l1, 0)
            c.connect(ff2, 3, l2, 0)
        }

        "BIDIRSHIFT3" -> {
            val dir = c.add(Kind.SWITCH, 10f, 10f, "R/L'").apply { on = true }
            val siR = c.add(Kind.SWITCH, 10f, 90f, "SI_R").apply { on = true }
            val siL = c.add(Kind.SWITCH, 10f, 170f, "SI_L")
            val clk = c.add(Kind.BUTTON, 10f, 250f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 330f, "CLR")
            val inv = c.add(Kind.NOT, 115f, 10f, "7404")
            val and1 = c.add(Kind.AND, 115f, 175f, "7408 #1")
            val and2 = c.add(Kind.AND, 245f, 175f, "7408 #2")
            val orIc = c.add(Kind.OR, 245f, 10f, "7432")
            val ff0 = c.add(Kind.D_FF, 385f, 20f, "Q0")
            val ff1 = c.add(Kind.D_FF, 385f, 145f, "Q1")
            val ff2 = c.add(Kind.D_FF, 385f, 270f, "Q2")
            val l0 = c.add(Kind.LAMP, 515f, 30f, "Q0")
            val l1 = c.add(Kind.LAMP, 515f, 155f, "Q1")
            val l2 = c.add(Kind.LAMP, 515f, 280f, "Q2")
            val left = c.invGate(inv, 0, dir to 0)
            // D0 = R·SI_R + L·Q1
            val d0 = c.twoInGate(orIc, 0, c.twoInGate(and1, 0, dir to 0, siR to 0), c.twoInGate(and1, 1, left, ff1 to 3))
            // D1 = R·Q0 + L·Q2
            val d1 = c.twoInGate(orIc, 1, c.twoInGate(and1, 2, dir to 0, ff0 to 3), c.twoInGate(and1, 3, left, ff2 to 3))
            // D2 = R·Q1 + L·SI_L
            val d2 = c.twoInGate(orIc, 2, c.twoInGate(and2, 0, dir to 0, ff1 to 3), c.twoInGate(and2, 1, left, siL to 0))
            c.connect(d0.first, d0.second, ff0, 0)
            c.connect(d1.first, d1.second, ff1, 0)
            c.connect(d2.first, d2.second, ff2, 0)
            listOf(ff0, ff1, ff2).forEach { ff ->
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
            c.connect(ff0, 3, l0, 0)
            c.connect(ff1, 3, l1, 0)
            c.connect(ff2, 3, l2, 0)
        }

        "UNIVSHIFT3" -> {
            val s1 = c.add(Kind.SWITCH, 10f, 10f, "S1")
            val s0 = c.add(Kind.SWITCH, 10f, 80f, "S0").apply { on = true }
            val sr = c.add(Kind.SWITCH, 10f, 155f, "SI_R").apply { on = true }
            val sl = c.add(Kind.SWITCH, 10f, 225f, "SI_L")
            val p0 = c.add(Kind.SWITCH, 10f, 300f, "P0").apply { on = true }
            val p1 = c.add(Kind.SWITCH, 10f, 370f, "P1")
            val p2 = c.add(Kind.SWITCH, 10f, 440f, "P2").apply { on = true }
            val clk = c.add(Kind.BUTTON, 110f, 440f, "CLK")
            val clr = c.add(Kind.BUTTON, 195f, 440f, "CLR")
            val inv = c.add(Kind.NOT, 110f, 10f, "7404")
            val modeAnd = c.add(Kind.AND, 110f, 175f, "MODES")
            val mux0 = c.add(Kind.AND, 240f, 10f, "MUX0")
            val mux1 = c.add(Kind.AND, 240f, 175f, "MUX1")
            val mux2 = c.add(Kind.AND, 365f, 10f, "MUX2")
            val orA = c.add(Kind.OR, 490f, 10f, "OR0/1").configureRoles(PATTERN_4IN_2GATES)
            val orB = c.add(Kind.OR, 490f, 175f, "OR2").configureRoles(PATTERN_4IN_2GATES)
            val ff0 = c.add(Kind.D_FF, 625f, 30f, "Q0")
            val ff1 = c.add(Kind.D_FF, 625f, 155f, "Q1")
            val ff2 = c.add(Kind.D_FF, 625f, 280f, "Q2")
            val l0 = c.add(Kind.LAMP, 745f, 40f, "Q0")
            val l1 = c.add(Kind.LAMP, 745f, 165f, "Q1")
            val l2 = c.add(Kind.LAMP, 745f, 290f, "Q2")

            val s1n = c.invGate(inv, 0, s1 to 0)
            val s0n = c.invGate(inv, 1, s0 to 0)
            val mHold = c.twoInGate(modeAnd, 0, s1n, s0n)      // 00: Hold
            val mRight = c.twoInGate(modeAnd, 1, s1n, s0 to 0)  // 01: Shift Right
            val mLeft = c.twoInGate(modeAnd, 2, s1 to 0, s0n)   // 10: Shift Left
            val mLoad = c.twoInGate(modeAnd, 3, s1 to 0, s0 to 0) // 11: Load

            // Stage 0 (ff0): Hold=Q0, Right=SI_R, Left=Q1, Load=P0
            val a0 = c.twoInGate(mux0, 0, mHold, ff0 to 3)
            val a1 = c.twoInGate(mux0, 1, mRight, sr to 0)
            val a2 = c.twoInGate(mux0, 2, mLeft, ff1 to 3)
            val a3 = c.twoInGate(mux0, 3, mLoad, p0 to 0)
            c.connect(a0.first, a0.second, orA, 0); c.connect(a1.first, a1.second, orA, 1)
            c.connect(a2.first, a2.second, orA, 2); c.connect(a3.first, a3.second, orA, 3)
            c.connect(orA, 4, ff0, 0)

            // Stage 1 (ff1): Hold=Q1, Right=Q0, Left=Q2, Load=P1
            val b0 = c.twoInGate(mux1, 0, mHold, ff1 to 3)
            val b1 = c.twoInGate(mux1, 1, mRight, ff0 to 3)
            val b2 = c.twoInGate(mux1, 2, mLeft, ff2 to 3)
            val b3 = c.twoInGate(mux1, 3, mLoad, p1 to 0)
            c.connect(b0.first, b0.second, orA, 7); c.connect(b1.first, b1.second, orA, 8)
            c.connect(b2.first, b2.second, orA, 9); c.connect(b3.first, b3.second, orA, 10)
            c.connect(orA, 11, ff1, 0)

            // Stage 2 (ff2): Hold=Q2, Right=Q1, Left=SI_L, Load=P2
            val c0 = c.twoInGate(mux2, 0, mHold, ff2 to 3)
            val c1 = c.twoInGate(mux2, 1, mRight, ff1 to 3)
            val c2 = c.twoInGate(mux2, 2, mLeft, sl to 0)
            val c3 = c.twoInGate(mux2, 3, mLoad, p2 to 0)
            c.connect(c0.first, c0.second, orB, 0); c.connect(c1.first, c1.second, orB, 1)
            c.connect(c2.first, c2.second, orB, 2); c.connect(c3.first, c3.second, orB, 3)
            c.connect(orB, 4, ff2, 0)

            listOf(ff0, ff1, ff2).forEach { ff ->
                c.connect(clk, 0, ff, 1)
                c.connect(clr, 0, ff, 2)
            }
            c.connect(ff0, 3, l0, 0); c.connect(ff1, 3, l1, 0); c.connect(ff2, 3, l2, 0)
        }

        "ASYNCUP2" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 205f, "CLR")
            val ff0 = c.add(Kind.T_FF, 145f, 70f, "Q0")
            val ff1 = c.add(Kind.T_FF, 285f, 70f, "Q1")
            val l0 = c.add(Kind.LAMP, 420f, 20f, "Q0")
            val l1 = c.add(Kind.LAMP, 420f, 110f, "Q1")
            val hex = c.add(Kind.HEX, 420f, 195f, "HEX")
            c.connect(hi, 0, ff0, 0); c.connect(hi, 0, ff1, 0)
            c.connect(clk, 0, ff0, 1)
            c.connect(ff0, 4, ff1, 1) // Q0' -> CLK1 for rising-edge ripple UP
            c.connect(clr, 0, ff0, 2); c.connect(clr, 0, ff1, 2)
            c.connect(ff0, 3, l0, 0); c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, l1, 0); c.connect(ff1, 3, hex, 1)
        }

        "ASYNCUP3" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 205f, "CLR")
            val ff0 = c.add(Kind.T_FF, 135f, 80f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 80f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 80f, "Q2")
            val l0 = c.add(Kind.LAMP, 145f, 205f, "Q0")
            val l1 = c.add(Kind.LAMP, 275f, 205f, "Q1")
            val l2 = c.add(Kind.LAMP, 405f, 205f, "Q2")
            val hex = c.add(Kind.HEX, 520f, 95f, "HEX")
            listOf(ff0, ff1, ff2).forEach {
                c.connect(hi, 0, it, 0)
                c.connect(clr, 0, it, 2)
            }
            c.connect(clk, 0, ff0, 1)
            c.connect(ff0, 4, ff1, 1) // Q0' -> CLK1
            c.connect(ff1, 4, ff2, 1) // Q1' -> CLK2
            c.connect(ff0, 3, l0, 0); c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, l1, 0); c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, l2, 0); c.connect(ff2, 3, hex, 2)
        }

        "ASYNCDOWN3" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 205f, "CLR")
            val ff0 = c.add(Kind.T_FF, 135f, 80f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 80f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 80f, "Q2")
            val l0 = c.add(Kind.LAMP, 145f, 205f, "Q0")
            val l1 = c.add(Kind.LAMP, 275f, 205f, "Q1")
            val l2 = c.add(Kind.LAMP, 405f, 205f, "Q2")
            val hex = c.add(Kind.HEX, 520f, 95f, "HEX")
            listOf(ff0, ff1, ff2).forEach {
                c.connect(hi, 0, it, 0)
                c.connect(clr, 0, it, 2)
            }
            c.connect(clk, 0, ff0, 1)
            c.connect(ff0, 3, ff1, 1) // Q0 -> CLK1 for rising-edge ripple DOWN
            c.connect(ff1, 3, ff2, 1) // Q1 -> CLK2
            c.connect(ff0, 3, l0, 0); c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, l1, 0); c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, l2, 0); c.connect(ff2, 3, hex, 2)
        }

        "ASYNCMOD6" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val ff0 = c.add(Kind.T_FF, 135f, 65f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 65f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 65f, "Q2")
            val det = c.add(Kind.AND, 260f, 200f, "CLR@6")
            val hex = c.add(Kind.HEX, 525f, 80f, "HEX")
            val l0 = c.add(Kind.LAMP, 140f, 210f, "Q0")
            val l1 = c.add(Kind.LAMP, 400f, 210f, "Q1")
            val l2 = c.add(Kind.LAMP, 525f, 210f, "Q2")
            listOf(ff0, ff1, ff2).forEach { c.connect(hi, 0, it, 0) }
            c.connect(clk, 0, ff0, 1)
            c.connect(ff0, 4, ff1, 1)
            c.connect(ff1, 4, ff2, 1)
            // Detect 6 (Q2=1, Q1=1) and reset asynchronously to 000.
            val clr6 = c.twoInGate(det, 0, ff2 to 3, ff1 to 3)
            listOf(ff0, ff1, ff2).forEach { c.connect(clr6.first, clr6.second, it, 2) }
            c.connect(ff0, 3, l0, 0); c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, l1, 0); c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, l2, 0); c.connect(ff2, 3, hex, 2)
        }

        "SYNCUPT3" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T0=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 210f, "CLR")
            val andIc = c.add(Kind.AND, 245f, 200f, "Q0·Q1")
            val ff0 = c.add(Kind.T_FF, 135f, 60f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 60f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 60f, "Q2")
            val hex = c.add(Kind.HEX, 520f, 75f, "HEX")
            c.connect(hi, 0, ff0, 0)
            c.connect(ff0, 3, ff1, 0)
            val t2 = c.twoInGate(andIc, 0, ff0 to 3, ff1 to 3)
            c.connect(t2.first, t2.second, ff2, 0)
            listOf(ff0, ff1, ff2).forEach {
                c.connect(clk, 0, it, 1)
                c.connect(clr, 0, it, 2)
            }
            c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, hex, 2)
        }

        "SYNCDOWNT3" -> {
            val hi = c.add(Kind.SWITCH, 10f, 20f, "T0=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 115f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 210f, "CLR")
            val andIc = c.add(Kind.AND, 245f, 200f, "Q0'·Q1'")
            val ff0 = c.add(Kind.T_FF, 135f, 60f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 60f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 60f, "Q2")
            val hex = c.add(Kind.HEX, 520f, 75f, "HEX")
            c.connect(hi, 0, ff0, 0)
            c.connect(ff0, 4, ff1, 0)
            val t2 = c.twoInGate(andIc, 0, ff0 to 4, ff1 to 4)
            c.connect(t2.first, t2.second, ff2, 0)
            listOf(ff0, ff1, ff2).forEach {
                c.connect(clk, 0, it, 1)
                c.connect(clr, 0, it, 2)
            }
            c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, hex, 2)
        }

        "SYNCUDT3" -> {
            val ud = c.add(Kind.SWITCH, 10f, 20f, "U/D'").apply { on = true }
            val hi = c.add(Kind.SWITCH, 10f, 105f, "T0=1").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 190f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 275f, "CLR")
            val inv = c.add(Kind.NOT, 115f, 20f, "7404")
            val andUp = c.add(Kind.AND, 115f, 185f, "UP")
            val andDn = c.add(Kind.AND, 240f, 185f, "DOWN")
            val orIc = c.add(Kind.OR, 365f, 185f, "7432")
            val ff0 = c.add(Kind.T_FF, 240f, 20f, "Q0")
            val ff1 = c.add(Kind.T_FF, 365f, 20f, "Q1")
            val ff2 = c.add(Kind.T_FF, 490f, 20f, "Q2")
            val hex = c.add(Kind.HEX, 610f, 60f, "HEX")

            val dn = c.invGate(inv, 0, ud to 0)
            c.connect(hi, 0, ff0, 0)
            val u1 = c.twoInGate(andUp, 0, ud to 0, ff0 to 3)
            val d1 = c.twoInGate(andDn, 0, dn, ff0 to 4)
            val t1 = c.twoInGate(orIc, 0, u1, d1)
            c.connect(t1.first, t1.second, ff1, 0)

            val u2 = c.twoInGate(andUp, 1, u1, ff1 to 3)
            val d2 = c.twoInGate(andDn, 1, d1, ff1 to 4)
            val t2 = c.twoInGate(orIc, 1, u2, d2)
            c.connect(t2.first, t2.second, ff2, 0)

            listOf(ff0, ff1, ff2).forEach {
                c.connect(clk, 0, it, 1)
                c.connect(clr, 0, it, 2)
            }
            c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, hex, 2)
        }

        "SYNCMOD5" -> {
            val clk = c.add(Kind.CLOCK, 10f, 45f, "CLK")
            val clr = c.add(Kind.BUTTON, 10f, 145f, "CLR")
            val andIc = c.add(Kind.AND, 130f, 200f, "Q1·Q0")
            val orIc = c.add(Kind.OR, 265f, 200f, "+Q2")
            val ff0 = c.add(Kind.T_FF, 135f, 45f, "Q0")
            val ff1 = c.add(Kind.T_FF, 265f, 45f, "Q1")
            val ff2 = c.add(Kind.T_FF, 395f, 45f, "Q2")
            val hex = c.add(Kind.HEX, 520f, 60f, "HEX")
            // Synchronous MOD-5 excitation: T0 = Q2', T1 = Q0, T2 = Q1·Q0 + Q2
            c.connect(ff2, 4, ff0, 0)
            c.connect(ff0, 3, ff1, 0)
            val q1q0 = c.twoInGate(andIc, 0, ff1 to 3, ff0 to 3)
            val t2 = c.twoInGate(orIc, 0, q1q0, ff2 to 3)
            c.connect(t2.first, t2.second, ff2, 0)
            listOf(ff0, ff1, ff2).forEach {
                c.connect(clk, 0, it, 1)
                c.connect(clr, 0, it, 2)
            }
            c.connect(ff0, 3, hex, 0)
            c.connect(ff1, 3, hex, 1)
            c.connect(ff2, 3, hex, 2)
        }

        "MEMUNIT_OV" -> {
            val a1 = c.add(Kind.SWITCH, 10f, 20f, "A1")
            val a0 = c.add(Kind.SWITCH, 10f, 100f, "A0")
            val en = c.add(Kind.SWITCH, 10f, 180f, "EN").apply { on = true }
            val dec = c.add(Kind.DEC24, 125f, 60f, "Decoder")
            val rom = c.add(Kind.ROM24, 260f, 56f, "2^2 × 4")
            val hex = c.add(Kind.HEX, 415f, 66f, "DATA")
            c.connect(a1, 0, dec, 0)
            c.connect(a0, 0, dec, 1)
            c.connect(en, 0, dec, 2)
            for (w in 0..3) c.connect(dec, 3 + w, rom, w)
            c.connect(rom, 4, hex, 3)
            c.connect(rom, 5, hex, 2)
            c.connect(rom, 6, hex, 1)
            c.connect(rom, 7, hex, 0)
        }

        "BC_GATES" -> {
            val inp = c.add(Kind.SWITCH, 10f, 20f, "IN").apply { on = true }
            val sel = c.add(Kind.SWITCH, 10f, 105f, "SEL").apply { on = true }
            val rw = c.add(Kind.SWITCH, 10f, 190f, "R/W") // 0 = Write, 1 = Read
            val inv = c.add(Kind.NOT, 125f, 20f, "7404")
            val and3 = c.add(Kind.AND, 265f, 20f, "7408 3-IN").configureRoles(PATTERN_3IN_3GATES)
            val nor = c.add(Kind.NOR, 405f, 20f, "SR NOR")
            val outLamp = c.add(Kind.LAMP, 550f, 70f, "OUT")
            val qLamp = c.add(Kind.LAMP, 550f, 155f, "Q")

            val inN = c.invGate(inv, 0, inp to 0)
            val writeEn = c.invGate(inv, 1, rw to 0)
            val sSet = c.threeInGate(and3, 0, inp to 0, sel to 0, writeEn)
            val rRst = c.threeInGate(and3, 1, inN, sel to 0, writeEn)
            // Cross-coupled NOR SR latch: Q = NOR(rRst, Q'), Q' = NOR(sSet, Q)
            val q = c.twoInGate(nor, 0, rRst, nor to 5)
            val qn = c.twoInGate(nor, 1, sSet, q)
            val rdOut = c.threeInGate(and3, 2, q, sel to 0, rw to 0)
            c.connect(rdOut.first, rdOut.second, outLamp, 0)
            c.connect(q.first, q.second, qLamp, 0)
        }

        "RAM2X2" -> {
            val a0 = c.add(Kind.SWITCH, 10f, 25f, "A0")
            val en = c.add(Kind.SWITCH, 10f, 110f, "EN").apply { on = true }
            val rw = c.add(Kind.SWITCH, 10f, 205f, "R/W").apply { on = true } // 1=Read, 0=Write
            val d1 = c.add(Kind.SWITCH, 10f, 295f, "D1")
            val d0 = c.add(Kind.SWITCH, 10f, 375f, "D0")
            val dec = c.add(Kind.DEC24, 125f, 25f, "DEC")
            // 2 words × 2 bits array of binary cells
            val bc01 = c.add(Kind.BC, 255f, 20f, "W0·B1").apply { memState = 1 }
            val bc00 = c.add(Kind.BC, 380f, 20f, "W0·B0").apply { memState = 0 }
            val bc11 = c.add(Kind.BC, 255f, 145f, "W1·B1").apply { memState = 0 }
            val bc10 = c.add(Kind.BC, 380f, 145f, "W1·B0").apply { memState = 1 }
            val orOut = c.add(Kind.OR, 290f, 285f, "OUT OR")
            val o1 = c.add(Kind.LAMP, 460f, 280f, "O1")
            val o0 = c.add(Kind.LAMP, 460f, 365f, "O0")

            c.connect(a0, 0, dec, 1)
            c.connect(en, 0, dec, 2)
            // Word select lines (W0 = pin 3, W1 = pin 4)
            c.connect(dec, 3, bc01, 1); c.connect(dec, 3, bc00, 1)
            c.connect(dec, 4, bc11, 1); c.connect(dec, 4, bc10, 1)
            // Shared Read/Write control
            listOf(bc01, bc00, bc11, bc10).forEach { c.connect(rw, 0, it, 2) }
            // Column input data lines
            c.connect(d1, 0, bc01, 0); c.connect(d1, 0, bc11, 0)
            c.connect(d0, 0, bc00, 0); c.connect(d0, 0, bc10, 0)
            // Column OR gates -> Output data
            val out1 = c.twoInGate(orOut, 0, bc01 to 3, bc11 to 3)
            val out0 = c.twoInGate(orOut, 1, bc00 to 3, bc10 to 3)
            c.connect(out1.first, out1.second, o1, 0)
            c.connect(out0.first, out0.second, o0, 0)
        }

        "ROM2X4" -> {
            val i1 = c.add(Kind.SWITCH, 10f, 25f, "I1")
            val i0 = c.add(Kind.SWITCH, 10f, 110f, "I0")
            val en = c.add(Kind.SWITCH, 10f, 195f, "EN").apply { on = true }
            val dec = c.add(Kind.DEC24, 130f, 65f, "2×4 DEC")
            val rom = c.add(Kind.ROM24, 265f, 61f, "ROM")
            val la3 = c.add(Kind.LAMP, 415f, 10f, "A3")
            val la2 = c.add(Kind.LAMP, 415f, 80f, "A2")
            val la1 = c.add(Kind.LAMP, 415f, 150f, "A1")
            val la0 = c.add(Kind.LAMP, 415f, 220f, "A0")
            val hex = c.add(Kind.HEX, 515f, 90f, "HEX")
            c.connect(i1, 0, dec, 0)
            c.connect(i0, 0, dec, 1)
            c.connect(en, 0, dec, 2)
            for (w in 0..3) c.connect(dec, 3 + w, rom, w)
            c.connect(rom, 4, la3, 0); c.connect(rom, 4, hex, 3)
            c.connect(rom, 5, la2, 0); c.connect(rom, 5, hex, 2)
            c.connect(rom, 6, la1, 0); c.connect(rom, 6, hex, 1)
            c.connect(rom, 7, la0, 0); c.connect(rom, 7, hex, 0)
        }

        else -> return false
    }
    return true
}
