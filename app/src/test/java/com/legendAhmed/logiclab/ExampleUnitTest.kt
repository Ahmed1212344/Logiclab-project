package com.legendAhmed.logiclab

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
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
    fun learnLessons_allBuildNonEmptyWiredCircuits() {
        assertEquals(14, lessons.size)
        lessons.forEach { lesson ->
            val c = Circuit()
            buildDemo(c, lesson.key)
            assertEquals("Mode mismatch for ${lesson.key}", lesson.mode, c.mode1)
            assertTrue("Expected nodes for ${lesson.key}", c.nodes.isNotEmpty())
            assertTrue("Expected wires for ${lesson.key}", c.wires.isNotEmpty())
        }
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
    fun localization_containsCameraMicAndChatMediaStrings() {
        val en = stringsFor(AppLanguage.EN)
        val ar = stringsFor(AppLanguage.AR)
        assertTrue(en.cameraPermTitle.isNotBlank())
        assertTrue(ar.cameraPermTitle.isNotBlank())
        assertTrue(en.micPermTitle.isNotBlank())
        assertTrue(ar.micPermTitle.isNotBlank())
        assertTrue(en.voiceNoteLabel.isNotBlank())
        assertTrue(ar.voiceNoteLabel.isNotBlank())
        assertTrue(en.recommendedSecurityTitle.isNotBlank())
        assertTrue(ar.recommendedSecurityTitle.isNotBlank())
        assertTrue(en.skipBtn.isNotBlank())
        assertTrue(ar.skipBtn.isNotBlank())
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