package com.legendAhmed.logiclab

import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.SavedStateHandle
import com.legendAhmed.logiclab.core.model.CopiedGroup
import com.legendAhmed.logiclab.core.model.CopiedNodeTemplate
import com.legendAhmed.logiclab.core.model.CopiedWireTemplate
import com.legendAhmed.logiclab.core.model.History
import com.legendAhmed.logiclab.core.model.Kind
import com.legendAhmed.logiclab.core.model.LessonCategory
import com.legendAhmed.logiclab.core.model.Mode
import com.legendAhmed.logiclab.core.model.OrgCreationSummary
import com.legendAhmed.logiclab.core.model.ProvisionedMemberInfo
import com.legendAhmed.logiclab.core.model.Role
import com.legendAhmed.logiclab.core.model.UserRole
import com.legendAhmed.logiclab.core.model.parseCopiedGroup
import com.legendAhmed.logiclab.core.model.serializeCopiedGroup
import com.legendAhmed.logiclab.ui.viewmodel.DeletedProjectSnapshot
import com.legendAhmed.logiclab.ui.viewmodel.EditorViewModel
import com.legendAhmed.logiclab.ui.viewmodel.HomeViewModel
import com.legendAhmed.logiclab.ui.viewmodel.LoginViewModel
import com.legendAhmed.logiclab.ui.viewmodel.TeamViewModel
import java.math.BigInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ViewModelStateTest {

    @Test
    fun editorViewModel_preservesViewportAcrossRecreationAndResetsOnlyOnNewSession() {
        val handle = SavedStateHandle()
        val vm1 = EditorViewModel(handle)

        vm1.ensureSessionBound(1L)
        vm1.updateViewport(Offset(145f, -60f), zoom = 2.15f, fitted = true)
        vm1.setTool("select")
        vm1.setSelectedIds(setOf(10, 22))
        vm1.setTruthTable(open = true, page = BigInteger.valueOf(3))

        // Simulate Activity recreation / process death restoration from same SavedStateHandle
        val vmRecreated = EditorViewModel(handle)
        vmRecreated.ensureSessionBound(1L)
        vmRecreated.ensureDefaultPan(3f)

        val restored = vmRecreated.uiState.value
        assertTrue(restored.fitted)
        assertEquals(145f, restored.panX, 0.001f)
        assertEquals(-60f, restored.panY, 0.001f)
        assertEquals(2.15f, restored.zoom, 0.001f)
        assertEquals("select", restored.tool)
        assertEquals(setOf(10, 22), restored.selectedIds)
        assertTrue(restored.tableOpen)
        assertEquals(BigInteger.valueOf(3), restored.tablePage)

        // Opening a different circuit session resets viewport & editor state cleanly
        vmRecreated.ensureSessionBound(2L)
        val newSessionState = vmRecreated.uiState.value
        assertFalse(newSessionState.fitted)
        assertFalse(newSessionState.hasViewportInitialized)
        assertEquals(1f, newSessionState.zoom, 0.001f)
        assertEquals("move", newSessionState.tool)
        assertTrue(newSessionState.selectedIds.isEmpty())
        assertFalse(newSessionState.tableOpen)
    }

    @Test
    fun editorViewModel_headerToggleStartsHiddenInLandscapeAndSurvivesRecreation() {
        val handle = SavedStateHandle()
        val vm1 = EditorViewModel(handle)
        vm1.ensureSessionBound(1L)

        // Default: visible in portrait, hidden in landscape
        assertTrue(vm1.uiState.value.isHeaderVisible(isLandscape = false))
        assertFalse(vm1.uiState.value.isHeaderVisible(isLandscape = true))

        // User toggles header open in landscape and collapsed in portrait
        vm1.toggleHeaderVisibility(isLandscape = true)
        vm1.toggleHeaderVisibility(isLandscape = false)

        val vmRecreated = EditorViewModel(handle)
        vmRecreated.ensureSessionBound(1L)
        assertTrue(vmRecreated.uiState.value.isHeaderVisible(isLandscape = true))
        assertFalse(vmRecreated.uiState.value.isHeaderVisible(isLandscape = false))

        // Opening a new circuit session restores orientation defaults
        vmRecreated.ensureSessionBound(2L)
        assertTrue(vmRecreated.uiState.value.isHeaderVisible(isLandscape = false))
        assertFalse(vmRecreated.uiState.value.isHeaderVisible(isLandscape = true))
    }

    @Test
    fun homeViewModel_preservesSearchCategoryCopyAndDeletedUndoState() {
        val handle = SavedStateHandle()
        val vm1 = HomeViewModel(handle)

        vm1.setSearchQuery("encoder")
        vm1.setLearnCategory(LessonCategory.COMBINATIONAL)
        vm1.startCopyProject("Half Adder", "M|NORMAL\n")
        vm1.startRenameProject("Old Name", "M|NORMAL\n", isPublic = true)
        vm1.preparePendingRename("New Name")
        vm1.setDeletedSnapshot(DeletedProjectSnapshot("Old Circuit", "M|FULL\n", isPublic = true))

        val vmRecreated = HomeViewModel(handle)
        val state = vmRecreated.uiState.value
        assertEquals("encoder", state.searchQuery)
        assertEquals(LessonCategory.COMBINATIONAL, state.selectedLearnCategory)
        assertEquals("Half Adder" to "M|NORMAL\n", state.copySourceProject)
        assertEquals(Triple("Old Name", "M|NORMAL\n", true), state.renameSourceProject)
        assertEquals("New Name", state.pendingRenameNewName)
        assertEquals(DeletedProjectSnapshot("Old Circuit", "M|FULL\n", true), state.deletedSnapshot)

        vmRecreated.clearRenameProject()
        assertEquals(null, vmRecreated.uiState.value.renameSourceProject)
        assertEquals("", vmRecreated.uiState.value.pendingRenameNewName)
    }

    @Test
    fun loginViewModel_preservesAuthDraftAndOrgProvisioningAcrossRecreation() {
        val handle = SavedStateHandle()
        val vm1 = LoginViewModel(handle)

        vm1.toggleRegisterMode()
        vm1.setSelectedRole(UserRole.ORGANIZATION)
        vm1.setIdentifier("OrgLead")
        vm1.setEmail("lead@lab.org")
        vm1.setOrgName("Digital Systems")
        vm1.setOrgDepartment("ECE")
        vm1.setAccountCountInput("3")
        vm1.updateMemberRole(0, "Verifier")
        val genKey = vm1.uiState.value.generatedOrgKey
        val genEnroll = vm1.uiState.value.generatedEnrollKey
        vm1.setOrgProvisionSummary(
            OrgCreationSummary(
                orgKey = genKey,
                enrollKey = genEnroll,
                members = listOf(ProvisionedMemberInfo("u1", "Verifier", "Temp1234!"))
            )
        )

        val vmRecreated = LoginViewModel(handle)
        val state = vmRecreated.uiState.value
        assertTrue(state.isRegister)
        assertEquals(UserRole.ORGANIZATION, state.selectedRole)
        assertEquals("OrgLead", state.identifier)
        assertEquals("lead@lab.org", state.email)
        assertEquals("Digital Systems", state.orgName)
        assertEquals("ECE", state.orgDepartment)
        assertEquals(3, state.memberRoles.size)
        assertEquals("Verifier", state.memberRoles[0])
        assertEquals(genKey, state.generatedOrgKey)
        assertEquals(genEnroll, state.generatedEnrollKey)
        assertNotNull(state.orgProvisionSummary)
        assertEquals("u1", state.orgProvisionSummary!!.members.first().username)
    }

    @Test
    fun teamViewModel_preservesSelectedTeamTabDraftAndPendingCameraPath() {
        val handle = SavedStateHandle()
        val vm1 = TeamViewModel(handle)

        vm1.selectTeam("team_42")
        vm1.setDetailSubTab(1)
        vm1.setMsgText("Check the JK latch output")
        vm1.setPendingCameraFilePath("/data/user/0/cache/photo_1.jpg")

        val vmRecreated = TeamViewModel(handle)
        val state = vmRecreated.uiState.value
        assertEquals("team_42", state.selectedTeamId)
        assertEquals(1, state.detailSubTab)
        assertEquals("Check the JK latch output", state.msgText)
        assertEquals("/data/user/0/cache/photo_1.jpg", state.pendingCameraFilePath)
    }

    @Test
    fun historyAndCopiedGroup_roundtripCleanly() {
        val history = History()
        history.push("S0")
        history.push("S1")
        assertEquals("S1", history.undo("S2"))
        val (undo, redo) = history.exportStacks()

        val restoredHistory = History()
        restoredHistory.restoreStacks(undo, redo)
        assertTrue(restoredHistory.canUndo)
        assertTrue(restoredHistory.canRedo)
        assertEquals("S0", restoredHistory.undo("S1"))
        assertEquals("S1", restoredHistory.redo("S0"))

        val group = CopiedGroup(
            nodes = listOf(
                CopiedNodeTemplate(
                    kind = Kind.AND,
                    dx = 12f,
                    dy = 24f,
                    rot = 1,
                    label = "G1",
                    on = false,
                    value = 0f,
                    roles = listOf(Role.IN, Role.IN, Role.OUT) + List(11) { Role.NC }
                ),
                CopiedNodeTemplate(
                    kind = Kind.RESISTOR,
                    dx = -10f,
                    dy = 5f,
                    rot = 0,
                    label = "R1",
                    on = false,
                    value = 330f,
                    roles = emptyList()
                )
            ),
            wires = listOf(CopiedWireTemplate(0, 2, 1, 0))
        )
        val serialized = serializeCopiedGroup(group)
        val parsed = parseCopiedGroup(serialized)
        assertNotNull(parsed)
        assertEquals(2, parsed!!.nodes.size)
        assertEquals(1, parsed.wires.size)
        assertEquals(Kind.AND, parsed.nodes[0].kind)
        assertEquals(1, parsed.nodes[0].rot)
        assertEquals("G1", parsed.nodes[0].label)
        assertEquals(330f, parsed.nodes[1].value, 0.01f)
    }
}
