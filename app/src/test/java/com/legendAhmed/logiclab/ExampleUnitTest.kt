package com.legendAhmed.logiclab

import com.legendAhmed.logiclab.core.localization.AppLanguage
import com.legendAhmed.logiclab.core.localization.stringsFor
import com.legendAhmed.logiclab.core.model.ChatMediaType
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.TeamMessage
import com.legendAhmed.logiclab.core.model.UserPermissions
import com.legendAhmed.logiclab.core.simulation.Circuit
import com.legendAhmed.logiclab.core.simulation.buildDemo
import com.legendAhmed.logiclab.core.simulation.buildTruthTable
import com.legendAhmed.logiclab.core.simulation.lessons
import com.legendAhmed.logiclab.data.isValidCircuitDocument
import java.math.BigInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun learnLessons_all27BuildNonEmptyWiredCircuitsAcrossCategories() {
        assertEquals(27, lessons.size)
        assertTrue(lessons.any { it.category == LessonCategory.COMBINATIONAL })
        assertTrue(lessons.any { it.category == LessonCategory.SEQUENTIAL })
        assertTrue(lessons.any { it.category == LessonCategory.ELECTRONICS })
        lessons.forEach { lesson ->
            val c = Circuit()
            buildDemo(c, lesson.key)
            assertEquals("Mode mismatch for ${lesson.key}", lesson.mode, c.mode1)
            assertTrue("Expected nodes for ${lesson.key}", c.nodes.isNotEmpty())
            assertTrue("Expected wires for ${lesson.key}", c.wires.isNotEmpty())
        }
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
}