package com.legendAhmed.logiclab.core.simulation

import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.Lesson
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.Node

val lessons = listOf(
    // --- Combinational Logic ---
    Lesson(
        name = "AND",
        idea = "Output is 1 only when every input is 1.",
        table = "A B | Y\n0 0 | 0\n0 1 | 0\n1 0 | 0\n1 1 | 1",
        key = "AND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "OR",
        idea = "Output is 1 when at least one input is 1.",
        table = "A B | Y\n0 0 | 0\n0 1 | 1\n1 0 | 1\n1 1 | 1",
        key = "OR",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "NOT",
        idea = "Flips the input: 0 becomes 1 and 1 becomes 0.",
        table = "A | Y\n0 | 1\n1 | 0",
        key = "NOT",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "BUF",
        idea = "Passes input directly to output without inverting to buffer or isolate signals.",
        table = "A | Y\n0 | 0\n1 | 1",
        key = "BUF",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "NAND",
        idea = "An AND followed by a NOT. A universal gate.",
        table = "A B | Y\n0 0 | 1\n0 1 | 1\n1 0 | 1\n1 1 | 0",
        key = "NAND",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "NOR",
        idea = "An OR followed by a NOT. Also universal.",
        table = "A B | Y\n0 0 | 1\n0 1 | 0\n1 0 | 0\n1 1 | 0",
        key = "NOR",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "XOR",
        idea = "Output is 1 when the two inputs are different.",
        table = "A B | Y\n0 0 | 0\n0 1 | 1\n1 0 | 1\n1 1 | 0",
        key = "XOR",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "XNOR",
        idea = "Output is 1 when the two inputs are equal.",
        table = "A B | Y\n0 0 | 1\n0 1 | 0\n1 0 | 0\n1 1 | 1",
        key = "XNOR",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Half adder",
        idea = "Adds two bits. XOR gives the sum, AND gives the carry.",
        table = "A B | S C\n0 0 | 0 0\n0 1 | 1 0\n1 0 | 1 0\n1 1 | 0 1",
        key = "HALF",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Full adder",
        idea = "Adds two bits plus a carry-in, using one XOR IC, one AND IC and one OR IC.",
        table = "A B Ci | S Co\n0 0 0 | 0 0\n0 0 1 | 1 0\n0 1 0 | 1 0\n0 1 1 | 0 1\n1 0 0 | 1 0\n1 0 1 | 0 1\n1 1 0 | 0 1\n1 1 1 | 1 1",
        key = "FULLADD",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Half Subtractor",
        idea = "Subtracts B from A: D = A ^ B and Bout = A'.B.",
        table = "A B | D Bo\n0 0 | 0 0\n0 1 | 1 1\n1 0 | 1 0\n1 1 | 0 0",
        key = "HALFSUB",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "Full Subtractor",
        idea = "Subtracts B + borrow-in (Bin) from A using two half subtractors and OR.",
        table = "A B Bi | D Bo\n0 0 0 | 0 0\n0 0 1 | 1 1\n0 1 0 | 1 1\n0 1 1 | 0 1\n1 0 0 | 1 0\n1 0 1 | 0 0\n1 1 0 | 0 0\n1 1 1 | 1 1",
        key = "FULLSUB",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "2-to-1 Multiplexer",
        idea = "Routes I0 when select S=0 or I1 when S=1 to output Y.",
        table = "S I1 I0 | Y\n0 x  0  | 0\n0 x  1  | 1\n1 0  x  | 0\n1 1  x  | 1",
        key = "MUX21",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "1-to-2 Demultiplexer",
        idea = "Forwards data D to Y0 when S=0 or to Y1 when S=1.",
        table = "D S | Y0 Y1\n0 0 | 0  0\n1 0 | 1  0\n0 1 | 0  0\n1 1 | 0  1",
        key = "DEMUX12",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "2-to-4 Decoder",
        idea = "Activates exactly one of four outputs (Y0..Y3) matching binary input A1,A0.",
        table = "A1 A0 | Y0 Y1 Y2 Y3\n0  0  | 1  0  0  0\n0  1  | 0  1  0  0\n1  0  | 0  0  1  0\n1  1  | 0  0  0  1",
        key = "DEC24",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "1-Bit Comparator",
        idea = "Compares bits A and B and drives outputs A>B, A=B, and A<B.",
        table = "A B | > = <\n0 0 | 0 1 0\n0 1 | 0 0 1\n1 0 | 1 0 0\n1 1 | 0 1 0",
        key = "COMP1",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "3-Bit Even Parity",
        idea = "Computes even parity bit P = A ^ B ^ C so total 1-bits stay even.",
        table = "A B C | P\n0 0 0 | 0\n0 0 1 | 1\n0 1 1 | 0\n1 1 1 | 1",
        key = "PARITY3",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),
    Lesson(
        name = "4-to-2 Encoder",
        idea = "Converts 4 active-HIGH inputs (D3..D0) into a 2-bit binary code: Y1 = D2 + D3, Y0 = D1 + D3.",
        table = "D3 D2 D1 D0 | Y1 Y0\n0  0  0  1  | 0  0\n0  0  1  0  | 0  1\n0  1  0  0  | 1  0\n1  0  0  0  | 1  1",
        key = "ENC42",
        mode = Mode.NORMAL,
        category = LessonCategory.COMBINATIONAL
    ),

    // --- Sequential Logic ---
    Lesson(
        name = "SR latch (NOR)",
        idea = "Two NOR gates of one 7402 remember a bit. Pulse S to set Q, pulse R to reset it.",
        table = "S R | Q Q'\n0 0 | hold\n1 0 | 1 0\n0 1 | 0 1\n1 1 | invalid",
        key = "SR",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "S'R' Latch (NAND)",
        idea = "Active-LOW NAND latch: S'=0 sets Q=1, R'=0 resets Q=0, and S'=R'=1 holds state.",
        table = "S' R' | Q Q'\n1  1  | hold\n0  1  | 1 0\n1  0  | 0 1\n0  0  | invalid",
        key = "SRNAND",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "Gated SR Latch",
        idea = "Updates Q only when Enable (EN) is HIGH; holds stored value when EN is LOW.",
        table = "EN S R | Q\n0  x x | hold\n1  0 0 | hold\n1  1 0 | 1\n1  0 1 | 0",
        key = "GATEDSR",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "Gated D Latch",
        idea = "Transparent data latch: Q follows D when EN=1 and locks the bit when EN=0.",
        table = "EN D | Q Q'\n0  x | hold\n1  0 | 0 1\n1  1 | 1 0",
        key = "DLATCH",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "D Flip-Flop (Master-Slave)",
        idea = "Two-stage latch stores D on clock low and updates Q safely on clock transition.",
        table = "CLK D | Q_next\n0   x | hold\n1   0 | 0\n1   1 | 1",
        key = "DFF",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),
    Lesson(
        name = "T Flip-Flop (Toggle)",
        idea = "Feeds XOR(T, Q) into a D flip-flop so Q toggles every clock cycle when T=1.",
        table = "T CLK | Q_next\n0 0/1 | Q (hold)\n1 0->1 | Q' (toggle)",
        key = "TFF",
        mode = Mode.NORMAL,
        category = LessonCategory.SEQUENTIAL
    ),

    // --- Full-Mode Electronics ---
    Lesson(
        name = "LED + resistor",
        idea = "A battery, a resistor and an LED in a closed loop. The resistor limits the current.",
        table = "Battery+ -> R -> LED+\nLED- -> GND\nBattery- -> GND",
        key = "LEDRES",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Transistor switch",
        idea = "A small base current turns the NPN on, so the LED lights. Flip the switch to test it.",
        table = "Switch -> Rb -> B\nBattery+ -> R -> LED -> C\nE -> GND",
        key = "NPNSW",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Powered AND IC",
        idea = "In Full mode an IC needs power: Battery+ to pin 14 (VCC) and GND to pin 7.",
        table = "VCC (14) = Battery+\nGND (7) = GND\nA, B = pins 1, 2\nY = pin 3",
        key = "POWAND",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Powered AND IC With SWP2",
        idea = "In Full-mode an IC using 2-pin switches with 330Ω pull-down resistors to GND.",
        table = "5V -> SPST -> IC In\nIC In -> 330Ω -> GND\nVCC (14) = 5V, GND (7) = GND",
        key = "POWANDSWP2",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Diode Polarity & Protection",
        idea = "A forward-biased diode (0.7V drop) protects LED polarity before a 330Ω current-limiting resistor.",
        table = "5V -> D1 (A->K) -> 330Ω -> LED -> GND\nReverse diode blocks current",
        key = "DIODELED",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Series Switches (AND)",
        idea = "Two SPST switches wired in series with 5V, a 330Ω resistor, and an LED. Both switches must close.",
        table = "A B | LED\n0 0 | OFF\n0 1 | OFF\n1 0 | OFF\n1 1 | ON",
        key = "SERIES2",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Parallel Switches (OR)",
        idea = "Two SPST switches wired in parallel feeding a 330Ω resistor and LED. Either switch lights the LED.",
        table = "A B | LED\n0 0 | OFF\n0 1 | ON\n1 0 | ON\n1 1 | ON",
        key = "PARALLEL2",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Diode OR Logic Gate",
        idea = "Diode-Resistor Logic OR gate: either HIGH input forward-biases its diode and drives the LED through 330Ω.",
        table = "A B | Y (LED)\n0 0 | 0 (OFF)\n0 1 | 1 (ON)\n1 0 | 1 (ON)\n1 1 | 1 (ON)",
        key = "DIODEOR",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "Diode AND Logic Gate",
        idea = "Diode-Resistor Logic AND gate: a LOW input pulls node Y down through its diode; only A=B=1 lights the LED.",
        table = "A B | Y (LED)\n0 0 | 0 (OFF)\n0 1 | 0 (OFF)\n1 0 | 0 (OFF)\n1 1 | 1 (ON)",
        key = "DIODEAND",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "PNP High-Side Switch",
        idea = "A PNP transistor switches the 5V high side: closing the SPST base switch pulls Base low and lights the LED.",
        table = "5V -> E, C -> 330Ω -> LED -> GND\nB -> 1kΩ -> SPST -> GND",
        key = "PNPSW",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    ),
    Lesson(
        name = "NPN Transistor Inverter (NOT)",
        idea = "RTL inverter using NPN: IN=0 leaves the LED lit via 330Ω pull-up; IN=1 saturates the transistor and turns LED off.",
        table = "IN | LED\n0  | ON\n1  | OFF",
        key = "NPNNOT",
        mode = Mode.FULL,
        category = LessonCategory.ELECTRONICS
    )
) + curriculumLessons

/** Pin numbers for ICs are 1-based (as printed on a DIP-14 chip); other parts use 0-based pin indexes. */
private fun Circuit.wire(a: Node, ap: Int, b: Node, bp: Int) {
    connect(a, if (a.kind.isIC) ap - 1 else ap, b, if (b.kind.isIC) bp - 1 else bp)
}

fun buildDemo(c: Circuit, key: String) {
    c.clearAll()
    c.mode1 = lessons.firstOrNull { it.key == key }?.mode ?: Mode.NORMAL
    if (buildCurriculumDemo(c, key)) {
        c.settle()
        return
    }
    when (key) {
        "HALF" -> {
            val a = c.add(Kind.SWITCH, 10f, 60f, "A")
            val b = c.add(Kind.SWITCH, 10f, 200f, "B")
            val x = c.add(Kind.XOR, 120f, 0f)
            val n = c.add(Kind.AND, 120f, 150f)
            val s = c.add(Kind.LAMP, 270f, 50f, "Sum")
            val co = c.add(Kind.LAMP, 270f, 200f, "Carry")
            c.wire(a, 0, x, 1); c.wire(b, 0, x, 2)
            c.wire(a, 0, n, 1); c.wire(b, 0, n, 2)
            c.wire(x, 3, s, 0); c.wire(n, 3, co, 0)
        }

        "FULLADD" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 110f, "B")
            val ci = c.add(Kind.SWITCH, 10f, 210f, "Cin")
            val xr = c.add(Kind.XOR, 110f, 0f)
            val an = c.add(Kind.AND, 110f, 160f)
            val orr = c.add(Kind.OR, 260f, 90f)
            val s = c.add(Kind.LAMP, 380f, 20f, "Sum")
            val co = c.add(Kind.LAMP, 380f, 130f, "Cout")
            c.wire(a, 0, xr, 1); c.wire(b, 0, xr, 2)
            c.wire(xr, 3, xr, 4); c.wire(ci, 0, xr, 5)
            c.wire(xr, 6, s, 0)
            c.wire(a, 0, an, 1); c.wire(b, 0, an, 2)
            c.wire(xr, 3, an, 4); c.wire(ci, 0, an, 5)
            c.wire(an, 3, orr, 1); c.wire(an, 6, orr, 2)
            c.wire(orr, 3, co, 0)
        }

        "HALFSUB" -> {
            val a = c.add(Kind.SWITCH, 10f, 40f, "A")
            val b = c.add(Kind.SWITCH, 10f, 170f, "B")
            val xr = c.add(Kind.XOR, 130f, 10f)
            val inv = c.add(Kind.NOT, 130f, 165f)
            val an = c.add(Kind.AND, 265f, 155f)
            val diff = c.add(Kind.LAMP, 400f, 25f, "Diff")
            val bout = c.add(Kind.LAMP, 400f, 175f, "Bout")
            c.wire(a, 0, xr, 1); c.wire(b, 0, xr, 2)
            c.wire(xr, 3, diff, 0)
            c.wire(a, 0, inv, 1)
            c.wire(inv, 2, an, 1); c.wire(b, 0, an, 2)
            c.wire(an, 3, bout, 0)
        }

        "FULLSUB" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 110f, "B")
            val bin = c.add(Kind.SWITCH, 10f, 210f, "Bin")
            val xr = c.add(Kind.XOR, 115f, 0f)
            val inv = c.add(Kind.NOT, 115f, 160f)
            val an = c.add(Kind.AND, 240f, 150f)
            val orr = c.add(Kind.OR, 370f, 120f)
            val diff = c.add(Kind.LAMP, 495f, 25f, "Diff")
            val bout = c.add(Kind.LAMP, 495f, 145f, "Bout")
            // D1 = A ^ B, D = D1 ^ Bin
            c.wire(a, 0, xr, 1); c.wire(b, 0, xr, 2)
            c.wire(xr, 3, xr, 4); c.wire(bin, 0, xr, 5)
            c.wire(xr, 6, diff, 0)
            // A' (inv:1->2) and D1' (inv:3->4)
            c.wire(a, 0, inv, 1)
            c.wire(xr, 3, inv, 3)
            // Bout1 = A'.B (an:1,2->3), Bout2 = D1'.Bin (an:4,5->6)
            c.wire(inv, 2, an, 1); c.wire(b, 0, an, 2)
            c.wire(inv, 4, an, 4); c.wire(bin, 0, an, 5)
            c.wire(an, 3, orr, 1); c.wire(an, 6, orr, 2)
            c.wire(orr, 3, bout, 0)
        }

        "MUX21" -> {
            val i0 = c.add(Kind.SWITCH, 10f, 20f, "I0")
            val i1 = c.add(Kind.SWITCH, 10f, 110f, "I1")
            val sel = c.add(Kind.SWITCH, 10f, 200f, "S")
            val inv = c.add(Kind.NOT, 115f, 165f)
            val an = c.add(Kind.AND, 235f, 40f)
            val orr = c.add(Kind.OR, 365f, 55f)
            val y = c.add(Kind.LAMP, 495f, 80f, "Y")
            c.wire(sel, 0, inv, 1)
            c.wire(i0, 0, an, 1); c.wire(inv, 2, an, 2)
            c.wire(i1, 0, an, 4); c.wire(sel, 0, an, 5)
            c.wire(an, 3, orr, 1); c.wire(an, 6, orr, 2)
            c.wire(orr, 3, y, 0)
        }

        "DEMUX12" -> {
            val d = c.add(Kind.SWITCH, 10f, 40f, "D")
            val sel = c.add(Kind.SWITCH, 10f, 170f, "S")
            val inv = c.add(Kind.NOT, 120f, 165f)
            val an = c.add(Kind.AND, 245f, 45f)
            val y0 = c.add(Kind.LAMP, 390f, 45f, "Y0")
            val y1 = c.add(Kind.LAMP, 390f, 145f, "Y1")
            c.wire(sel, 0, inv, 1)
            c.wire(d, 0, an, 1); c.wire(inv, 2, an, 2)
            c.wire(d, 0, an, 4); c.wire(sel, 0, an, 5)
            c.wire(an, 3, y0, 0)
            c.wire(an, 6, y1, 0)
        }

        "DEC24" -> {
            val a1 = c.add(Kind.SWITCH, 10f, 40f, "A1")
            val a0 = c.add(Kind.SWITCH, 10f, 160f, "A0")
            val inv = c.add(Kind.NOT, 115f, 60f)
            val an = c.add(Kind.AND, 245f, 40f)
            val y0 = c.add(Kind.LAMP, 390f, 0f, "Y0")
            val y1 = c.add(Kind.LAMP, 390f, 70f, "Y1")
            val y2 = c.add(Kind.LAMP, 390f, 140f, "Y2")
            val y3 = c.add(Kind.LAMP, 390f, 210f, "Y3")
            c.wire(a1, 0, inv, 1) // inv 2 = A1'
            c.wire(a0, 0, inv, 3) // inv 4 = A0'
            // Y0 = A1'.A0' (gate 1), Y1 = A1'.A0 (gate 2), Y2 = A1.A0' (gate 3), Y3 = A1.A0 (gate 4)
            c.wire(inv, 2, an, 1); c.wire(inv, 4, an, 2)
            c.wire(inv, 2, an, 4); c.wire(a0, 0, an, 5)
            c.wire(a1, 0, an, 8); c.wire(inv, 4, an, 9)
            c.wire(a1, 0, an, 11); c.wire(a0, 0, an, 12)
            c.wire(an, 3, y0, 0)
            c.wire(an, 6, y1, 0)
            c.wire(an, 10, y2, 0)
            c.wire(an, 13, y3, 0)
        }

        "COMP1" -> {
            val a = c.add(Kind.SWITCH, 10f, 40f, "A")
            val b = c.add(Kind.SWITCH, 10f, 170f, "B")
            val inv = c.add(Kind.NOT, 115f, 10f)
            val an = c.add(Kind.AND, 240f, 20f)
            val xnor = c.add(Kind.XNOR, 240f, 175f)
            val gt = c.add(Kind.LAMP, 390f, 20f, "A>B")
            val eq = c.add(Kind.LAMP, 390f, 110f, "A=B")
            val lt = c.add(Kind.LAMP, 390f, 200f, "A<B")
            c.wire(a, 0, inv, 1) // inv 2 = A'
            c.wire(b, 0, inv, 3) // inv 4 = B'
            c.wire(a, 0, an, 1); c.wire(inv, 4, an, 2) // A > B
            c.wire(inv, 2, an, 4); c.wire(b, 0, an, 5) // A < B
            c.wire(a, 0, xnor, 1); c.wire(b, 0, xnor, 2) // A == B
            c.wire(an, 3, gt, 0)
            c.wire(xnor, 3, eq, 0)
            c.wire(an, 6, lt, 0)
        }

        "PARITY3" -> {
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 110f, "B")
            val cc = c.add(Kind.SWITCH, 10f, 200f, "C")
            val xr = c.add(Kind.XOR, 140f, 40f)
            val p = c.add(Kind.LAMP, 300f, 80f, "P")
            c.wire(a, 0, xr, 1); c.wire(b, 0, xr, 2)
            c.wire(xr, 3, xr, 4); c.wire(cc, 0, xr, 5)
            c.wire(xr, 6, p, 0)
        }

        "ENC42" -> {
            val d0 = c.add(Kind.SWITCH, 10f, 0f, "D0").apply { on = true }
            val d1 = c.add(Kind.SWITCH, 10f, 75f, "D1")
            val d2 = c.add(Kind.SWITCH, 10f, 150f, "D2")
            val d3 = c.add(Kind.SWITCH, 10f, 225f, "D3")
            val orr = c.add(Kind.OR, 160f, 65f)
            val y1 = c.add(Kind.LAMP, 330f, 70f, "Y1")
            val y0 = c.add(Kind.LAMP, 330f, 175f, "Y0")
            // Y1 = D2 OR D3 (gate 1: pins 1,2 -> 3), Y0 = D1 OR D3 (gate 2: pins 4,5 -> 6)
            // D0 represents 00 when asserted alone
            d0.let { }
            c.wire(d2, 0, orr, 1); c.wire(d3, 0, orr, 2)
            c.wire(d1, 0, orr, 4); c.wire(d3, 0, orr, 5)
            c.wire(orr, 3, y1, 0)
            c.wire(orr, 6, y0, 0)
        }

        "SR" -> {
            val r = c.add(Kind.SWITCH, 10f, 20f, "R")
            val s = c.add(Kind.SWITCH, 10f, 170f, "S")
            val ic = c.add(Kind.NOR, 120f, 20f)
            val q = c.add(Kind.LAMP, 270f, 20f, "Q")
            val qb = c.add(Kind.LAMP, 270f, 170f, "Q'")
            c.wire(r, 0, ic, 1); c.wire(ic, 6, ic, 2)
            c.wire(s, 0, ic, 4); c.wire(ic, 3, ic, 5)
            c.wire(ic, 3, q, 0); c.wire(ic, 6, qb, 0)
        }

        "SRNAND" -> {
            val sb = c.add(Kind.SWITCH, 10f, 20f, "S'").apply { on = true }
            val rb = c.add(Kind.SWITCH, 10f, 170f, "R'").apply { on = true }
            val ic = c.add(Kind.NAND, 120f, 20f)
            val q = c.add(Kind.LAMP, 270f, 20f, "Q")
            val qb = c.add(Kind.LAMP, 270f, 170f, "Q'")
            c.wire(sb, 0, ic, 1); c.wire(ic, 6, ic, 2)
            c.wire(rb, 0, ic, 5); c.wire(ic, 3, ic, 4)
            c.wire(ic, 3, q, 0); c.wire(ic, 6, qb, 0)
        }

        "GATEDSR" -> {
            val sIn = c.add(Kind.SWITCH, 10f, 20f, "S")
            val en = c.add(Kind.SWITCH, 10f, 105f, "EN").apply { on = true }
            val rIn = c.add(Kind.SWITCH, 10f, 190f, "R")
            val ic = c.add(Kind.NAND, 130f, 40f)
            val q = c.add(Kind.LAMP, 290f, 40f, "Q")
            val qb = c.add(Kind.LAMP, 290f, 160f, "Q'")
            // Steering gates: 1(1,2->3) = (S.EN)', 2(4,5->6) = (R.EN)'
            c.wire(sIn, 0, ic, 1); c.wire(en, 0, ic, 2)
            c.wire(en, 0, ic, 4); c.wire(rIn, 0, ic, 5)
            // Cross-coupled latch: 3(8,9->10)=Q, 4(11,12->13)=Q'
            c.wire(ic, 3, ic, 8); c.wire(ic, 13, ic, 9)
            c.wire(ic, 10, ic, 11); c.wire(ic, 6, ic, 12)
            c.wire(ic, 10, q, 0); c.wire(ic, 13, qb, 0)
        }

        "DLATCH" -> {
            val d = c.add(Kind.SWITCH, 10f, 35f, "D")
            val en = c.add(Kind.SWITCH, 10f, 165f, "EN").apply { on = true }
            val inv = c.add(Kind.NOT, 110f, 140f)
            val nand = c.add(Kind.NAND, 235f, 35f)
            val q = c.add(Kind.LAMP, 385f, 35f, "Q")
            val qb = c.add(Kind.LAMP, 385f, 155f, "Q'")
            c.wire(d, 0, inv, 1) // inv 2 = D'
            c.wire(d, 0, nand, 1); c.wire(en, 0, nand, 2)       // S' = (D.EN)' on pin 3
            c.wire(inv, 2, nand, 4); c.wire(en, 0, nand, 5)   // R' = (D'.EN)' on pin 6
            c.wire(nand, 3, nand, 8); c.wire(nand, 13, nand, 9)
            c.wire(nand, 10, nand, 11); c.wire(nand, 6, nand, 12)
            c.wire(nand, 10, q, 0); c.wire(nand, 13, qb, 0)
        }

        "DFF" -> {
            val d = c.add(Kind.SWITCH, 10f, 35f, "D")
            val clk = c.add(Kind.CLOCK, 10f, 165f, "CLK")
            val inv = c.add(Kind.NOT, 110f, 140f)
            val master = c.add(Kind.NAND, 235f, 20f)
            val slave = c.add(Kind.NAND, 370f, 20f)
            val q = c.add(Kind.LAMP, 510f, 35f, "Q")
            val qb = c.add(Kind.LAMP, 510f, 145f, "Q'")
            c.wire(d, 0, inv, 1)   // inv 2 = D'
            c.wire(clk, 0, inv, 3) // inv 4 = CLK'
            // Master gated D latch enabled when CLK' == 1 (CLK == 0)
            c.wire(d, 0, master, 1); c.wire(inv, 4, master, 2)
            c.wire(inv, 2, master, 4); c.wire(inv, 4, master, 5)
            c.wire(master, 3, master, 8); c.wire(master, 13, master, 9)   // Qm = pin 10
            c.wire(master, 10, master, 11); c.wire(master, 6, master, 12) // Qm' = pin 13
            // Slave gated SR latch enabled when CLK == 1
            c.wire(master, 10, slave, 1); c.wire(clk, 0, slave, 2)
            c.wire(master, 13, slave, 4); c.wire(clk, 0, slave, 5)
            c.wire(slave, 3, slave, 8); c.wire(slave, 13, slave, 9)       // Q = pin 10
            c.wire(slave, 10, slave, 11); c.wire(slave, 6, slave, 12)     // Q' = pin 13
            c.wire(slave, 10, q, 0); c.wire(slave, 13, qb, 0)
        }

        "TFF" -> {
            val t = c.add(Kind.SWITCH, 10f, 35f, "T").apply { on = true }
            val clk = c.add(Kind.CLOCK, 10f, 165f, "CLK")
            val xr = c.add(Kind.XOR, 115f, 10f)
            val inv = c.add(Kind.NOT, 115f, 175f)
            val master = c.add(Kind.NAND, 245f, 20f)
            val slave = c.add(Kind.NAND, 380f, 20f)
            val q = c.add(Kind.LAMP, 520f, 35f, "Q")
            val qb = c.add(Kind.LAMP, 520f, 145f, "Q'")
            // D_next = T ^ Q -> xr pin 3
            c.wire(t, 0, xr, 1)
            c.wire(slave, 10, xr, 2)
            c.wire(xr, 3, inv, 1)  // inv 2 = D_next'
            c.wire(clk, 0, inv, 3) // inv 4 = CLK'
            // Master gated D latch (enabled on CLK')
            c.wire(xr, 3, master, 1); c.wire(inv, 4, master, 2)
            c.wire(inv, 2, master, 4); c.wire(inv, 4, master, 5)
            c.wire(master, 3, master, 8); c.wire(master, 13, master, 9)
            c.wire(master, 10, master, 11); c.wire(master, 6, master, 12)
            // Slave gated SR latch (enabled on CLK)
            c.wire(master, 10, slave, 1); c.wire(clk, 0, slave, 2)
            c.wire(master, 13, slave, 4); c.wire(clk, 0, slave, 5)
            c.wire(slave, 3, slave, 8); c.wire(slave, 13, slave, 9)
            c.wire(slave, 10, slave, 11); c.wire(slave, 6, slave, 12)
            c.wire(slave, 10, q, 0); c.wire(slave, 13, qb, 0)
        }

        "NOT", "BUF" -> {
            val a = c.add(Kind.SWITCH, 10f, 60f, "A")
            val g = c.add(Kind.valueOf(key), 130f, 30f)
            val l = c.add(Kind.LAMP, 290f, 70f, "Y")
            c.wire(a, 0, g, 1); c.wire(g, 2, l, 0)
        }

        "LEDRES" -> {
            val bat = c.add(Kind.BATTERY, 10f, 60f, "5V")
            val r = c.add(Kind.RESISTOR, 110f, 40f, "R")
            val led = c.add(Kind.LAMP, 230f, 28f, "LED")
            val gnd = c.add(Kind.GND, 120f, 140f)
            c.wire(bat, 0, r, 0); c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0); c.wire(bat, 1, gnd, 0)
        }

        "NPNSW" -> {
            val bat = c.add(Kind.BATTERY, 10f, 200f, "5V")
            val gnd = c.add(Kind.GND, 130f, 250f)
            val sw = c.add(Kind.SWITCH, 10f, 90f, "IN")
            val rb = c.add(Kind.RESISTOR, 96f, 100f, "Rb"); rb.value = 10000f
            val tr = c.add(Kind.NPN, 190f, 80f)
            val rl = c.add(Kind.RESISTOR, 270f, 0f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 290f, 60f, "LED")
            c.wire(sw, 0, rb, 0); c.wire(rb, 1, tr, 0)
            c.wire(bat, 0, rl, 0); c.wire(rl, 1, led, 0)
            c.wire(led, 1, tr, 1); c.wire(tr, 2, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "POWAND" -> {
            val bat = c.add(Kind.BATTERY, 10f, 190f, "5V")
            val gnd = c.add(Kind.GND, 100f, 270f)
            val a = c.add(Kind.SWITCH, 10f, 20f, "A")
            val b = c.add(Kind.SWITCH, 10f, 100f, "B")
            val ic = c.add(Kind.AND, 130f, 0f)
            val rl = c.add(Kind.RESISTOR, 260f, 60f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 350f, 48f, "Y")
            c.wire(a, 0, ic, 1); c.wire(b, 0, ic, 2)
            c.wire(bat, 0, ic, 14); c.wire(ic, 7, gnd, 0); c.wire(bat, 1, gnd, 0)
            c.wire(ic, 3, rl, 0); c.wire(rl, 1, led, 0); c.wire(led, 1, gnd, 0)
        }

        "POWANDSWP2" -> {
            val bat = c.add(Kind.BATTERY, 10f, 240f, "5V")
            val gnd = c.add(Kind.GND, 150f, 310f)
            val a = c.add(Kind.SPST, 10f, 20f, "A")
            val b = c.add(Kind.SPST, 10f, 110f, "B")
            val ra = c.add(Kind.RESISTOR, 105f, 22f, "Ra"); ra.value = 330f
            val rb = c.add(Kind.RESISTOR, 105f, 112f, "Rb"); rb.value = 330f
            val ic = c.add(Kind.AND, 210f, 30f)
            val rl = c.add(Kind.RESISTOR, 340f, 90f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 435f, 78f, "Y")
            c.wire(bat, 0, ic, 14)
            c.wire(ic, 7, gnd, 0)
            c.wire(bat, 1, gnd, 0)

            c.wire(bat, 0, a, 0)
            c.wire(a, 1, ic, 1)
            c.wire(a, 1, ra, 0)
            c.wire(ra, 1, gnd, 0)

            c.wire(bat, 0, b, 0)
            c.wire(b, 1, ic, 2)
            c.wire(b, 1, rb, 0)
            c.wire(rb, 1, gnd, 0)

            c.wire(ic, 3, rl, 0)
            c.wire(rl, 1, led, 0)
            c.wire(led, 1, gnd, 0)
        }

        "DIODELED" -> {
            val bat = c.add(Kind.BATTERY, 10f, 70f, "5V")
            val d1 = c.add(Kind.DIODE, 105f, 55f, "D1")
            val r = c.add(Kind.RESISTOR, 205f, 58f, "R"); r.value = 330f
            val led = c.add(Kind.LAMP, 325f, 46f, "LED")
            val gnd = c.add(Kind.GND, 175f, 165f)
            c.wire(bat, 0, d1, 0)
            c.wire(d1, 1, r, 0)
            c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "SERIES2" -> {
            val bat = c.add(Kind.BATTERY, 10f, 70f, "5V")
            val a = c.add(Kind.SPST, 100f, 52f, "A").apply { on = true }
            val b = c.add(Kind.SPST, 200f, 52f, "B").apply { on = true }
            val r = c.add(Kind.RESISTOR, 300f, 55f, "R"); r.value = 330f
            val led = c.add(Kind.LAMP, 415f, 43f, "LED")
            val gnd = c.add(Kind.GND, 210f, 170f)
            c.wire(bat, 0, a, 0)
            c.wire(a, 1, b, 0)
            c.wire(b, 1, r, 0)
            c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "PARALLEL2" -> {
            val bat = c.add(Kind.BATTERY, 10f, 95f, "5V")
            val a = c.add(Kind.SPST, 115f, 30f, "A").apply { on = true }
            val b = c.add(Kind.SPST, 115f, 130f, "B")
            val r = c.add(Kind.RESISTOR, 235f, 80f, "R"); r.value = 330f
            val led = c.add(Kind.LAMP, 355f, 68f, "LED")
            val gnd = c.add(Kind.GND, 185f, 225f)
            c.wire(bat, 0, a, 0)
            c.wire(bat, 0, b, 0)
            c.wire(a, 1, r, 0)
            c.wire(b, 1, r, 0)
            c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "DIODEOR" -> {
            val a = c.add(Kind.SWITCH, 10f, 25f, "A").apply { on = true }
            val b = c.add(Kind.SWITCH, 10f, 145f, "B")
            val d1 = c.add(Kind.DIODE, 125f, 25f, "D1")
            val d2 = c.add(Kind.DIODE, 125f, 145f, "D2")
            val rpd = c.add(Kind.RESISTOR, 235f, 155f, "Rpd"); rpd.value = 1000f
            val r = c.add(Kind.RESISTOR, 245f, 75f, "R"); r.value = 330f
            val led = c.add(Kind.LAMP, 365f, 63f, "Y")
            val gnd = c.add(Kind.GND, 305f, 235f)
            c.wire(a, 0, d1, 0)
            c.wire(b, 0, d2, 0)
            c.wire(d1, 1, r, 0)
            c.wire(d2, 1, r, 0)
            c.wire(d1, 1, rpd, 0)
            c.wire(rpd, 1, gnd, 0)
            c.wire(r, 1, led, 0)
            c.wire(led, 1, gnd, 0)
        }

        "DIODEAND" -> {
            val bat = c.add(Kind.BATTERY, 10f, 10f, "5V")
            val rpu = c.add(Kind.RESISTOR, 115f, 25f, "Rpu"); rpu.value = 330f
            val a = c.add(Kind.SWITCH, 10f, 130f, "A").apply { on = true }
            val b = c.add(Kind.SWITCH, 10f, 225f, "B").apply { on = true }
            val d1 = c.add(Kind.DIODE, 140f, 130f, "D1")
            val d2 = c.add(Kind.DIODE, 140f, 225f, "D2")
            val led = c.add(Kind.LAMP, 315f, 45f, "Y")
            val gnd = c.add(Kind.GND, 220f, 290f)
            c.wire(bat, 0, rpu, 0)
            c.wire(rpu, 1, led, 0)
            c.wire(rpu, 1, d1, 0)
            c.wire(rpu, 1, d2, 0)
            c.wire(d1, 1, a, 0)
            c.wire(d2, 1, b, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "PNPSW" -> {
            val bat = c.add(Kind.BATTERY, 10f, 35f, "5V")
            val pnp = c.add(Kind.PNP, 145f, 65f, "PNP")
            val rpu = c.add(Kind.RESISTOR, 75f, 155f, "Rpu"); rpu.value = 10000f
            val rb = c.add(Kind.RESISTOR, 145f, 185f, "Rb"); rb.value = 1000f
            val sw = c.add(Kind.SPST, 245f, 183f, "SW").apply { on = true }
            val rl = c.add(Kind.RESISTOR, 265f, 65f, "R"); rl.value = 330f
            val led = c.add(Kind.LAMP, 385f, 53f, "LED")
            val gnd = c.add(Kind.GND, 260f, 265f)
            c.wire(bat, 0, pnp, 2)
            c.wire(bat, 0, rpu, 0)
            c.wire(rpu, 1, pnp, 0)
            c.wire(pnp, 0, rb, 0)
            c.wire(rb, 1, sw, 0)
            c.wire(sw, 1, gnd, 0)
            c.wire(pnp, 1, rl, 0)
            c.wire(rl, 1, led, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        "NPNNOT" -> {
            val bat = c.add(Kind.BATTERY, 10f, 190f, "5V")
            val rc = c.add(Kind.RESISTOR, 135f, 25f, "Rc"); rc.value = 330f
            val sw = c.add(Kind.SWITCH, 10f, 95f, "IN")
            val rb = c.add(Kind.RESISTOR, 105f, 105f, "Rb"); rb.value = 470f
            val npn = c.add(Kind.NPN, 225f, 90f, "NPN")
            val led = c.add(Kind.LAMP, 355f, 45f, "Y")
            val gnd = c.add(Kind.GND, 195f, 255f)
            c.wire(bat, 0, rc, 0)
            c.wire(rc, 1, npn, 1)
            c.wire(rc, 1, led, 0)
            c.wire(sw, 0, rb, 0)
            c.wire(rb, 1, npn, 0)
            c.wire(npn, 2, gnd, 0)
            c.wire(led, 1, gnd, 0)
            c.wire(bat, 1, gnd, 0)
        }

        else -> {
            val k = Kind.valueOf(key)
            val a = c.add(Kind.SWITCH, 10f, 30f, "A")
            val b = c.add(Kind.SWITCH, 10f, 170f, "B")
            val g = c.add(k, 130f, 30f)
            val l = c.add(Kind.LAMP, 290f, 80f, "Y")
            c.wire(a, 0, g, 1); c.wire(b, 0, g, 2); c.wire(g, 3, l, 0)
        }
    }
    c.settle()
}
