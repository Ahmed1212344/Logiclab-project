package com.legendAhmed.logiclab

import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Node
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.core.simulation.lessons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumSimulationTest {

    private fun Circuit.nodeByLabel(label: String): Node =
        nodes.first { it.label == label }

    private fun Circuit.pulse(clk: Node) {
        clk.on = false
        settle()
        clk.on = true
        settle()
        clk.on = false
        settle()
    }

    @Test
    fun allCurriculumCategoriesAndLessonsArePresent() {
        assertTrue(lessons.any { it.category == LessonCategory.REGISTERS })
        assertTrue(lessons.any { it.category == LessonCategory.COUNTERS })
        assertTrue(lessons.any { it.category == LessonCategory.MEMORY })
        val keys = lessons.map { it.key }
        assertEquals("Lesson keys must be unique", keys.size, keys.distinct().size)
    }

    @Test
    fun nandHalfAndFullAddersMatchTruthTables() {
        val ha = Circuit().also { buildDemo(it, "HALFNAND") }
        val haA = ha.nodeByLabel("A")
        val haB = ha.nodeByLabel("B")
        val haS = ha.nodeByLabel("S")
        val haC = ha.nodeByLabel("C")
        for (a in 0..1) for (b in 0..1) {
            haA.on = a == 1; haB.on = b == 1; ha.settle()
            assertEquals("HA Sum ($a,$b)", (a xor b) == 1, haS.lit)
            assertEquals("HA Carry ($a,$b)", (a and b) == 1, haC.lit)
        }

        val fa = Circuit().also { buildDemo(it, "FULLNAND") }
        val faA = fa.nodeByLabel("A")
        val faB = fa.nodeByLabel("B")
        val faCi = fa.nodeByLabel("Cin")
        val faS = fa.nodeByLabel("S")
        val faCo = fa.nodeByLabel("Co")
        for (a in 0..1) for (b in 0..1) for (ci in 0..1) {
            faA.on = a == 1; faB.on = b == 1; faCi.on = ci == 1; fa.settle()
            val total = a + b + ci
            assertEquals("FA Sum ($a,$b,$ci)", (total and 1) == 1, faS.lit)
            assertEquals("FA Carry ($a,$b,$ci)", total >= 2, faCo.lit)
        }
    }

    @Test
    fun nandHalfAndFullSubtractorsMatchTruthTables() {
        val hs = Circuit().also { buildDemo(it, "HALFSUBNAND") }
        val hsA = hs.nodeByLabel("A")
        val hsB = hs.nodeByLabel("B")
        val hsD = hs.nodeByLabel("D")
        val hsBo = hs.nodeByLabel("Bo")
        for (a in 0..1) for (b in 0..1) {
            hsA.on = a == 1; hsB.on = b == 1; hs.settle()
            assertEquals("HS Diff ($a,$b)", (a xor b) == 1, hsD.lit)
            assertEquals("HS Borrow ($a,$b)", a < b, hsBo.lit)
        }

        val fs = Circuit().also { buildDemo(it, "FULLSUBNAND") }
        val fsA = fs.nodeByLabel("A")
        val fsB = fs.nodeByLabel("B")
        val fsBi = fs.nodeByLabel("Bin")
        val fsD = fs.nodeByLabel("D")
        val fsBo = fs.nodeByLabel("Bo")
        for (a in 0..1) for (b in 0..1) for (bi in 0..1) {
            fsA.on = a == 1; fsB.on = b == 1; fsBi.on = bi == 1; fs.settle()
            val raw = a - b - bi
            assertEquals("FS Diff ($a,$b,$bi)", ((raw and 1) == 1), fsD.lit)
            assertEquals("FS Borrow ($a,$b,$bi)", raw < 0, fsBo.lit)
        }
    }

    @Test
    fun jkFlipFlopIcCoversHoldSetResetToggleAndClear() {
        val c = Circuit().also { buildDemo(it, "JKIC") }
        val j = c.nodeByLabel("J")
        val k = c.nodeByLabel("K")
        val clk = c.nodeByLabel("CLK")
        val clr = c.nodeByLabel("CLR")
        val q = c.nodeByLabel("Q")
        val qn = c.nodeByLabel("Q'")

        assertFalse(q.lit); assertTrue(qn.lit)
        // Set (1,0)
        j.on = true; k.on = false; c.pulse(clk)
        assertTrue(q.lit); assertFalse(qn.lit)
        // Hold (0,0)
        j.on = false; k.on = false; c.pulse(clk)
        assertTrue(q.lit)
        // Reset (0,1)
        j.on = false; k.on = true; c.pulse(clk)
        assertFalse(q.lit)
        // Toggle (1,1)
        j.on = true; k.on = true; c.pulse(clk)
        assertTrue(q.lit)
        c.pulse(clk)
        assertFalse(q.lit)
        // Async CLR
        j.on = true; k.on = false; c.pulse(clk)
        assertTrue(q.lit)
        clr.on = true; c.settle()
        assertFalse(q.lit)
    }

    @Test
    fun shiftRegistersSisoSipoPisoPipoBidirAndUniversalWork() {
        // SISO: bit takes 3 rising edges to reach SO
        val siso = Circuit().also { buildDemo(it, "SISO3") }
        val sisoSi = siso.nodeByLabel("SI")
        val sisoClk = siso.nodeByLabel("CLK")
        val sisoSo = siso.nodeByLabel("SO")
        sisoSi.on = true; siso.pulse(sisoClk)
        assertFalse(sisoSo.lit)
        sisoSi.on = false; siso.pulse(sisoClk)
        assertFalse(sisoSo.lit)
        siso.pulse(sisoClk)
        assertTrue(sisoSo.lit)
        siso.pulse(sisoClk)
        assertFalse(sisoSo.lit)

        // SIPO: 1, 0, 1 shifted in -> Q0=1, Q1=0, Q2=1
        val sipo = Circuit().also { buildDemo(it, "SIPO3") }
        val sipoSi = sipo.nodeByLabel("SI")
        val sipoClk = sipo.nodeByLabel("CLK")
        val sipoOuts = listOf("Q0", "Q1", "Q2").map { lbl -> sipo.nodes.first { it.kind == Kind.LAMP && it.label == lbl } }
        sipoSi.on = true; sipo.pulse(sipoClk)
        sipoSi.on = false; sipo.pulse(sipoClk)
        sipoSi.on = true; sipo.pulse(sipoClk)
        assertEquals(listOf(true, false, true), sipoOuts.map { it.lit })

        // PISO: load P0=1, P1=0, P2=1 then shift out Q2 -> Q1 -> Q0
        val piso = Circuit().also { buildDemo(it, "PISO3") }
        val pLd = piso.nodeByLabel("LD")
        val pClk = piso.nodeByLabel("CLK")
        val pSo = piso.nodeByLabel("SO")
        pLd.on = true; piso.pulse(pClk)
        assertTrue(pSo.lit) // P2 = 1
        pLd.on = false; piso.pulse(pClk)
        assertFalse(pSo.lit) // P1 = 0
        piso.pulse(pClk)
        assertTrue(pSo.lit) // P0 = 1

        // Bidirectional: shift right then shift left
        val bi = Circuit().also { buildDemo(it, "BIDIRSHIFT3") }
        val dir = bi.nodeByLabel("R/L'")
        val siR = bi.nodeByLabel("SI_R")
        val siL = bi.nodeByLabel("SI_L")
        val biClk = bi.nodeByLabel("CLK")
        val biOuts = listOf("Q0", "Q1", "Q2").map { lbl -> bi.nodes.first { it.kind == Kind.LAMP && it.label == lbl } }
        dir.on = true; siR.on = true; bi.pulse(biClk) // 1 0 0
        assertEquals(listOf(true, false, false), biOuts.map { it.lit })
        siR.on = false; bi.pulse(biClk) // 0 1 0
        assertEquals(listOf(false, true, false), biOuts.map { it.lit })
        dir.on = false; siL.on = true; bi.pulse(biClk) // 1 0 1
        assertEquals(listOf(true, false, true), biOuts.map { it.lit })

        // Universal Shift Register: Load (11) -> Hold (00) -> Shift Right (01) -> Shift Left (10)
        val uni = Circuit().also { buildDemo(it, "UNIVSHIFT3") }
        val s1 = uni.nodeByLabel("S1")
        val s0 = uni.nodeByLabel("S0")
        val uSr = uni.nodeByLabel("SI_R")
        val uSl = uni.nodeByLabel("SI_L")
        val uClk = uni.nodeByLabel("CLK")
        val uOuts = listOf("Q0", "Q1", "Q2").map { lbl -> uni.nodes.first { it.kind == Kind.LAMP && it.label == lbl } }
        // Parallel Load P0=1, P1=0, P2=1
        s1.on = true; s0.on = true; uni.pulse(uClk)
        assertEquals(listOf(true, false, true), uOuts.map { it.lit })
        // Hold
        s1.on = false; s0.on = false; uni.pulse(uClk)
        assertEquals(listOf(true, false, true), uOuts.map { it.lit })
        // Shift Right with SI_R=0 -> 0 1 0
        s1.on = false; s0.on = true; uSr.on = false; uni.pulse(uClk)
        assertEquals(listOf(false, true, false), uOuts.map { it.lit })
        // Shift Left with SI_L=1 -> 1 0 1
        s1.on = true; s0.on = false; uSl.on = true; uni.pulse(uClk)
        assertEquals(listOf(true, false, true), uOuts.map { it.lit })
    }

    @Test
    fun asyncAndSyncCountersCountAccurateModSequences() {
        fun sampleHexSequence(key: String, steps: Int): List<Int> {
            val c = Circuit().also { buildDemo(it, key) }
            val clk = c.nodeByLabel("CLK")
            val hex = c.nodeByLabel("HEX")
            return buildList {
                add(hex.hexVal)
                repeat(steps) {
                    c.pulse(clk)
                    add(hex.hexVal)
                }
            }
        }

        assertEquals(listOf(0, 1, 2, 3, 0), sampleHexSequence("ASYNCUP2", 4))
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6, 7, 0), sampleHexSequence("ASYNCUP3", 8))
        assertEquals(listOf(0, 7, 6, 5, 4, 3, 2, 1, 0), sampleHexSequence("ASYNCDOWN3", 8))
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 0, 1), sampleHexSequence("ASYNCMOD6", 7))
        assertEquals(listOf(0, 1, 2, 3, 4, 5, 6, 7, 0), sampleHexSequence("SYNCUPT3", 8))
        assertEquals(listOf(0, 7, 6, 5, 4, 3, 2, 1, 0), sampleHexSequence("SYNCDOWNT3", 8))
        assertEquals(listOf(0, 1, 2, 3, 4, 0, 1), sampleHexSequence("SYNCMOD5", 6))

        // Sync Up/Down switching direction mid-count
        val ud = Circuit().also { buildDemo(it, "SYNCUDT3") }
        val dir = ud.nodeByLabel("U/D'")
        val clk = ud.nodeByLabel("CLK")
        val hex = ud.nodeByLabel("HEX")
        dir.on = true
        ud.pulse(clk); ud.pulse(clk); ud.pulse(clk)
        assertEquals(3, hex.hexVal)
        dir.on = false
        ud.pulse(clk); ud.pulse(clk)
        assertEquals(1, hex.hexVal)
    }

    @Test
    fun binaryCellRam2x2AndRom2x4MatchTextbookLogic() {
        // Gate-level Binary Cell (Fig. 9.3a)
        val bc = Circuit().also { buildDemo(it, "BC_GATES") }
        val inp = bc.nodeByLabel("IN")
        val sel = bc.nodeByLabel("SEL")
        val rw = bc.nodeByLabel("R/W")
        val out = bc.nodeByLabel("OUT")
        val q = bc.nodeByLabel("Q")
        // Write 1
        inp.on = true; sel.on = true; rw.on = false; bc.settle()
        assertTrue(q.lit); assertFalse(out.lit)
        // Deselect holds 1, out=0
        sel.on = false; bc.settle()
        assertTrue(q.lit); assertFalse(out.lit)
        // Read 1
        sel.on = true; rw.on = true; bc.settle()
        assertTrue(q.lit); assertTrue(out.lit)
        // Write 0
        inp.on = false; rw.on = false; bc.settle()
        assertFalse(q.lit); assertFalse(out.lit)

        // 2x2 RAM (Fig. 9.4)
        val ram = Circuit().also { buildDemo(it, "RAM2X2") }
        val a0 = ram.nodeByLabel("A0")
        val en = ram.nodeByLabel("EN")
        val rrw = ram.nodeByLabel("R/W")
        val d1 = ram.nodeByLabel("D1")
        val d0 = ram.nodeByLabel("D0")
        val o1 = ram.nodeByLabel("O1")
        val o0 = ram.nodeByLabel("O0")
        // Pre-loaded words: W0=10, W1=01
        en.on = true; rrw.on = true; a0.on = false; ram.settle()
        assertTrue(o1.lit); assertFalse(o0.lit)
        a0.on = true; ram.settle()
        assertFalse(o1.lit); assertTrue(o0.lit)
        // Write W1 = 11
        d1.on = true; d0.on = true; rrw.on = false; ram.settle()
        rrw.on = true; ram.settle()
        assertTrue(o1.lit); assertTrue(o0.lit)
        // W0 remains 10
        a0.on = false; ram.settle()
        assertTrue(o1.lit); assertFalse(o0.lit)
        // EN=0 disables outputs
        en.on = false; ram.settle()
        assertFalse(o1.lit); assertFalse(o0.lit)

        // Round-trip save/load preserves RAM memState (W0=10, W1=11)
        val saved = ram.serialize()
        val reloaded = Circuit().also { it.load(saved) }
        val ra0 = reloaded.nodeByLabel("A0")
        val ren = reloaded.nodeByLabel("EN")
        val ro1 = reloaded.nodeByLabel("O1")
        val ro0 = reloaded.nodeByLabel("O0")
        ren.on = true; ra0.on = true; reloaded.settle()
        assertTrue(ro1.lit); assertTrue(ro0.lit)

        // 2x4 ROM (Fig. 9.7 & Table 9.2 lower 4 bits)
        val rom = Circuit().also { buildDemo(it, "ROM2X4") }
        val i1 = rom.nodeByLabel("I1")
        val i0 = rom.nodeByLabel("I0")
        val hex = rom.nodeByLabel("HEX")
        val expected = listOf(0b0110, 0b1101, 0b0101, 0b0010)
        for (addr in 0..3) {
            i1.on = (addr and 2) != 0
            i0.on = (addr and 1) != 0
            rom.settle()
            assertEquals("ROM[$addr]", expected[addr], hex.hexVal)
        }
    }
}
