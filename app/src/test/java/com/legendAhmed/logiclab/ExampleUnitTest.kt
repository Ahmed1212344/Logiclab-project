package com.legendAhmed.logiclab

import androidx.compose.ui.geometry.Offset
import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.stringsFor
import com.legendAhmed.logiclab.core.model.ChatMediaType
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.model.formatOrgKeyInput
import com.legendAhmed.logiclab.core.model.generateEnrollKey
import com.legendAhmed.logiclab.core.model.generateOrgKey
import com.legendAhmed.logiclab.core.model.generateTempPassword
import com.legendAhmed.logiclab.core.model.hashPassword
import com.legendAhmed.logiclab.core.model.isHashedPassword
import com.legendAhmed.logiclab.core.model.normalizeKeyCode
import com.legendAhmed.logiclab.core.model.verifyPassword
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.core.simulation.buildTruthTable
import com.legendAhmed.logiclab.core.simulation.lessons
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import java.math.BigInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun localization_loadsEnAndArStrings() {
        val en = stringsFor(AppLanguage.EN)
        val ar = stringsFor(AppLanguage.AR)
        assertFalse(en.isArabic)
        assertTrue(ar.isArabic)
        assertEquals("Logic Lab", en.appName)
        assertEquals("مختبر المنطق", ar.appName)
    }

    @Test
    fun markdownExport_formatsCadSheetAndReloadsLosslessly() {
        val src = Circuit()
        buildDemo(src, "HALF")
        val md = src.serializeMarkdown("Half Adder Demo", "ahmed")

        assertTrue(md.contains("# LOGICLAB SCHEMATIC // Half Adder Demo"))
        assertTrue(md.contains("CAD-MD/1.0 (.md)"))
        assertTrue(md.contains("## BILL OF MATERIALS"))
        assertTrue(md.contains("## NETLIST CONNECTIONS"))
        assertTrue(md.contains("## TRUTH TABLE SNAPSHOT"))
        assertTrue(md.contains("```logiclab"))

        val reloaded = Circuit()
        reloaded.load(md)
        assertEquals(src.mode1, reloaded.mode1)
        assertEquals(src.nodes.size, reloaded.nodes.size)
        assertEquals(src.wires.size, reloaded.wires.size)
    }

    @Test
    fun markdownExport_fullModeCircuitRoundtripsCorrectly() {
        val src = Circuit()
        buildDemo(src, "POWANDSWP2")
        val md = src.serializeMarkdown("Powered AND SWP2", "engineer")

        assertTrue(md.contains("MODE     : FULL"))
        assertTrue(md.contains("330Ohm"))
        assertTrue(md.contains("5V"))

        val reloaded = Circuit()
        reloaded.load(md)
        assertEquals(Mode.FULL, reloaded.mode1)
        assertEquals(src.nodes.size, reloaded.nodes.size)
        assertEquals(src.wires.size, reloaded.wires.size)
    }

    @Test
    fun learnLessons_all60BuildNonEmptyWiredCircuitsAcrossCategories() {
        assertEquals(60, lessons.size)
        assertTrue(lessons.any { it.category == LessonCategory.COMBINATIONAL && it.key == "ENC42" })
        assertTrue(lessons.any { it.category == LessonCategory.SEQUENTIAL })
        assertTrue(lessons.any { it.category == LessonCategory.REGISTERS })
        assertTrue(lessons.any { it.category == LessonCategory.COUNTERS })
        assertTrue(lessons.any { it.category == LessonCategory.MEMORY })
        assertEquals(11, lessons.count { it.category == LessonCategory.ELECTRONICS })
        lessons.forEach { lesson ->
            val c = Circuit()
            buildDemo(c, lesson.key)
            assertEquals("Mode mismatch for ${lesson.key}", lesson.mode, c.mode1)
            assertTrue("Expected nodes for ${lesson.key}", c.nodes.isNotEmpty())
            assertTrue("Expected wires for ${lesson.key}", c.wires.isNotEmpty())
        }
    }

    @Test
    fun encoder4To2_andElectronicsTemplates_simulateExpectedStates() {
        // ENC42: Y1 = D2 + D3, Y0 = D1 + D3
        val enc = Circuit().apply { buildDemo(this, "ENC42") }
        val d0 = enc.nodes.first { it.label == "D0" }
        val d1 = enc.nodes.first { it.label == "D1" }
        val d2 = enc.nodes.first { it.label == "D2" }
        val d3 = enc.nodes.first { it.label == "D3" }
        val y1 = enc.nodes.first { it.label == "Y1" }
        val y0 = enc.nodes.first { it.label == "Y0" }

        fun assertEnc(i0: Boolean, i1: Boolean, i2: Boolean, i3: Boolean, exp1: Boolean, exp0: Boolean) {
            d0.on = i0; d1.on = i1; d2.on = i2; d3.on = i3
            enc.settle()
            assertEquals(exp1, y1.lit)
            assertEquals(exp0, y0.lit)
        }
        assertEnc(true, false, false, false, false, false)
        assertEnc(false, true, false, false, false, true)
        assertEnc(false, false, true, false, true, false)
        assertEnc(false, false, false, true, true, true)

        // DIODELED: lights without burning
        val diodeLed = Circuit().apply { buildDemo(this, "DIODELED") }
        val led1 = diodeLed.nodes.first { it.kind == Kind.LAMP }
        assertTrue(led1.lit)
        assertFalse(led1.burnt)

        // SERIES2: AND behavior on SPST switches
        val series = Circuit().apply { buildDemo(this, "SERIES2") }
        val sA = series.nodes.first { it.label == "A" }
        val sB = series.nodes.first { it.label == "B" }
        val sLed = series.nodes.first { it.kind == Kind.LAMP }
        assertTrue(sLed.lit)
        assertFalse(sLed.burnt)
        sB.on = false; series.settle()
        assertFalse(sLed.lit)

        // PARALLEL2: OR behavior on SPST switches
        val parallel = Circuit().apply { buildDemo(this, "PARALLEL2") }
        val pA = parallel.nodes.first { it.label == "A" }
        val pB = parallel.nodes.first { it.label == "B" }
        val pLed = parallel.nodes.first { it.kind == Kind.LAMP }
        assertTrue(pLed.lit)
        pA.on = false; parallel.settle()
        assertFalse(pLed.lit)
        pB.on = true; parallel.settle()
        assertTrue(pLed.lit)
        assertFalse(pLed.burnt)

        // DIODEOR
        val diodeOr = Circuit().apply { buildDemo(this, "DIODEOR") }
        val orA = diodeOr.nodes.first { it.label == "A" }
        val orB = diodeOr.nodes.first { it.label == "B" }
        val orY = diodeOr.nodes.first { it.kind == Kind.LAMP }
        assertTrue(orY.lit)
        assertFalse(orY.burnt)
        orA.on = false; orB.on = false; diodeOr.settle()
        assertFalse(orY.lit)

        // DIODEAND
        val diodeAnd = Circuit().apply { buildDemo(this, "DIODEAND") }
        val andA = diodeAnd.nodes.first { it.label == "A" }
        val andB = diodeAnd.nodes.first { it.label == "B" }
        val andY = diodeAnd.nodes.first { it.kind == Kind.LAMP }
        assertTrue(andY.lit)
        assertFalse(andY.burnt)
        andA.on = false; diodeAnd.settle()
        assertFalse(andY.lit)

        // PNPSW
        val pnpSw = Circuit().apply { buildDemo(this, "PNPSW") }
        val pnpBtn = pnpSw.nodes.first { it.kind == Kind.SPST }
        val pnpLed = pnpSw.nodes.first { it.kind == Kind.LAMP }
        assertTrue(pnpLed.lit)
        assertFalse(pnpLed.burnt)
        pnpBtn.on = false; pnpSw.settle()
        assertFalse(pnpLed.lit)

        // NPNNOT
        val npnNot = Circuit().apply { buildDemo(this, "NPNNOT") }
        val notIn = npnNot.nodes.first { it.label == "IN" }
        val notY = npnNot.nodes.first { it.kind == Kind.LAMP }
        assertTrue(notY.lit) // IN=0 -> Y=1
        assertFalse(notY.burnt)
        notIn.on = true; npnNot.settle()
        assertFalse(notY.lit) // IN=1 -> Y=0
    }

    @Test
    fun truthTable_supportsOver11InputsWithPagedBigIntegerRows() {
        val c = Circuit()
        val inputs = (0 until 13).map { idx ->
            c.add(Kind.SWITCH, idx * 40f, 40f, label = "X$idx")
        }
        val andGate = c.add(Kind.AND, 260f, 100f)
        val lamp = c.add(Kind.LAMP, 420f, 100f, label = "OUT")
        c.connect(inputs[0], 0, andGate, 0)
        c.connect(inputs[1], 0, andGate, 1)
        c.connect(andGate, 2, lamp, 0)

        val ttPage0 = buildTruthTable(c, page = BigInteger.ZERO, pageSize = 64)
        assertNull(ttPage0.error)
        assertEquals(13, ttPage0.nIn)
        assertEquals(BigInteger.valueOf(8192), ttPage0.totalRows)
        assertEquals(64, ttPage0.rows.size)
    }

    @Test
    fun userPermissions_includesDedicatedCanSaveProjectToggle() {
        val defaultPerms = UserPermissions()
        assertTrue(defaultPerms.canSaveProject)
        val blockedSave = defaultPerms.copy(canSaveProject = false)
        assertFalse(blockedSave.canSaveProject)
    }

    @Test
    fun teamMessage_mediaDefaultsAndTypesWork() {
        val textMsg = TeamMessage(id = "1", senderUsername = "ahmed", text = "hi", timestamp = 100L)
        assertEquals(ChatMediaType.TEXT, textMsg.mediaType)
        assertNull(textMsg.mediaPath)
        assertEquals(0, textMsg.durationSec)

        val voiceMsg = TeamMessage(
            id = "2",
            senderUsername = "ahmed",
            text = "",
            timestamp = 200L,
            mediaType = ChatMediaType.VOICE,
            mediaPath = "/tmp/v.m4a",
            durationSec = 14
        )
        assertEquals(ChatMediaType.VOICE, voiceMsg.mediaType)
        assertEquals("/tmp/v.m4a", voiceMsg.mediaPath)
        assertEquals(14, voiceMsg.durationSec)
    }

    @Test
    fun localization_containsPermissionsWireDeleteAccountAndCategories() {
        val en = stringsFor(AppLanguage.EN)
        val ar = stringsFor(AppLanguage.AR)
        assertTrue(en.cameraPermTitle.isNotBlank())
        assertTrue(ar.cameraPermTitle.isNotBlank())
        assertTrue(en.micPermTitle.isNotBlank())
        assertTrue(ar.micPermTitle.isNotBlank())
        assertTrue(en.voiceNoteLabel.isNotBlank())
        assertTrue(ar.voiceNoteLabel.isNotBlank())
        assertEquals("Wire", en.toolWire)
        assertTrue(ar.toolWire.isNotBlank())
        assertTrue(en.permSaveProjects.isNotBlank())
        assertTrue(ar.permSaveProjects.isNotBlank())
        assertTrue(en.deleteAccountBtn.isNotBlank())
        assertTrue(ar.deleteAccountBtn.isNotBlank())
        assertTrue(en.categoryCombinational.isNotBlank())
        assertTrue(ar.categorySequential.isNotBlank())
    }

    @Test
    fun markdownExport_includesExplanationsAndIgnoresDecoyLinesOutsideFence() {
        val src = Circuit()
        buildDemo(src, "HALF")
        val md = src.serializeMarkdown("Half|Adder\nTest", "ahmed")

        assertTrue(md.contains("## CIRCUIT OVERVIEW & EXPLANATION"))
        assertTrue(md.contains("Live Status & Diagnostics"))
        assertTrue(md.contains("PATH EXPLANATION"))
        assertTrue(md.contains("Pin & Signal Legend"))
        assertTrue(isValidCircuitDocument(md))

        // Inject noisy decoy lines outside the ```logiclab block to confirm isolation
        val noisyMd = "M|FULL\nN|999|LAMP|0|0|0|0|-|0|Noise\n\n$md"
        val reloaded = Circuit().apply { load(noisyMd) }
        assertEquals(src.mode1, reloaded.mode1)
        assertEquals(src.nodes.size, reloaded.nodes.size)
        assertEquals(src.wires.size, reloaded.wires.size)
        assertNull(reloaded.byId(999))
    }

    @Test
    fun securityHelpers_hashVerifyFormatAndGenerateSafely() {
        val hashed = hashPassword("S3cur3#Pass!")
        assertTrue(isHashedPassword(hashed))
        assertNotEquals("S3cur3#Pass!", hashed)
        assertTrue(verifyPassword("S3cur3#Pass!", hashed))
        assertFalse(verifyPassword("wrong", hashed))
        // Legacy plaintext path compatibility for upgrades
        assertTrue(verifyPassword("legacy123", "legacy123"))
        assertFalse(verifyPassword("legacy124", "legacy123"))

        assertEquals("ABCD-EF12-3456", formatOrgKeyInput("abcdef123456", groups = 3))
        assertEquals("ABCD-EF12", formatOrgKeyInput("ab-cd ef 12!", groups = 2))
        assertEquals("ABCDEF12", normalizeKeyCode(" abcd-ef12 "))

        val orgKey = generateOrgKey()
        assertEquals(14, orgKey.length)
        assertEquals(2, orgKey.count { it == '-' })

        val enrollKey = generateEnrollKey()
        assertEquals(9, enrollKey.length)
        assertEquals(1, enrollKey.count { it == '-' })

        val tempPwd = generateTempPassword()
        assertEquals(10, tempPwd.length)
    }

    @Test
    fun circuitMultiSelect_capturesAndPastesInternalWiresOnly() {
        val c = Circuit()
        val swA = c.add(Kind.SWITCH, 10f, 20f, "A").apply { on = true }
        val swB = c.add(Kind.SWITCH, 10f, 100f, "B").apply { on = true }
        val gate = c.add(Kind.AND, 120f, 40f, "G1").apply { rot = 1 }
        val lampOutside = c.add(Kind.LAMP, 280f, 60f, "OUT")
        c.connect(swA, 0, gate, 0)
        c.connect(swB, 0, gate, 1)
        c.connect(gate, 2, lampOutside, 0)
        c.settle()

        // Select swA, swB, and gate (excluding lampOutside)
        val group = c.captureSelection(setOf(swA.id, swB.id, gate.id))!!
        assertEquals(3, group.nodes.size)
        assertEquals(2, group.wires.size) // Only the 2 internal wires between swA/swB and gate

        val pasted = c.pasteGroup(group, Offset(400f, 300f))
        assertEquals(3, pasted.size)
        assertEquals(7, c.nodes.size)
        assertEquals(5, c.wires.size) // 3 original + 2 pasted internal wires
        val pastedGate = pasted.first { it.kind == Kind.AND }
        assertEquals(1, pastedGate.rot)
        assertEquals("G1", pastedGate.label)
        assertTrue(pastedGate.hi[2]) // Pasted switches are ON so pasted AND output pin 2 is HIGH

        c.removeAll(pasted.map { it.id }.toSet())
        assertEquals(4, c.nodes.size)
        assertEquals(3, c.wires.size)
    }

    @Test
    fun localization_containsSearchCopyProjectAndSelectStrings() {
        val en = stringsFor(AppLanguage.EN)
        val ar = stringsFor(AppLanguage.AR)
        assertTrue(en.searchProjectsAndTemplatesHint.isNotBlank())
        assertTrue(ar.searchProjectsAndTemplatesHint.isNotBlank())
        assertTrue(en.copyProjectDialogTitle.isNotBlank())
        assertTrue(ar.copyProjectDialogTitle.isNotBlank())
        assertEquals("Select", en.toolSelect)
        assertTrue(ar.toolSelect.isNotBlank())
        assertTrue(en.selectedCountLabel(3).contains("3"))
        assertTrue(ar.selectedCountLabel(3).contains("3"))
        assertTrue(en.pasteGroupMenu(3, 2).contains("2"))
        assertTrue(ar.pasteGroupMenu(3, 2).contains("2"))
    }
}