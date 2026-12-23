package interviewpractice;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OnboardingChecklistTest {

    private final OnboardingChecklist checklist = new OnboardingChecklist();

    @Test
    void level1_addsPendingTasksAndCompletesThemOnce() {
        assertTrue(checklist.addTask("ana", "badge", 0));
        assertFalse(checklist.isComplete("ana", "badge"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertTrue(checklist.isComplete("ana", "badge"));
        assertFalse(checklist.completeTask("ana", "badge"));
    }

    @Test
    void level1_duplicateTaskDoesNotReplaceCompletedTask() {
        assertTrue(checklist.addTask("ana", "badge", 3));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertFalse(checklist.addTask("ana", "badge", 8));
        assertTrue(checklist.isComplete("ana", "badge"));
    }

    @Test
    void level1_taskIdsAreScopedToAnEmployee() {
        assertFalse(checklist.completeTask("ana", "badge"));
        assertFalse(checklist.isComplete("ana", "badge"));
        assertTrue(checklist.addTask("ana", "badge", 3));
        assertTrue(checklist.addTask("bo", "badge", 3));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertFalse(checklist.isComplete("bo", "badge"));
        assertTrue(checklist.completeTask("bo", "badge"));
    }

    @Test
    void level2_ordersByDueDayThenTaskIdAndIncludesTheCutoff() {
        checklist.addTask("ana", "security", 5);
        checklist.addTask("ana", "badge", 5);
        checklist.addTask("ana", "welcome", 2);
        checklist.addTask("ana", "account", 6);
        assertEquals(List.of("welcome", "badge", "security"), checklist.pendingTasks("ana", 5));
        assertEquals(List.of("welcome"), checklist.pendingTasks("ana", 4));
    }

    @Test
    void level2_excludesCompletedTasksAndOtherEmployees() {
        checklist.addTask("ana", "badge", 1);
        checklist.addTask("ana", "account", 2);
        checklist.addTask("bo", "welcome", 1);
        checklist.completeTask("ana", "badge");
        assertEquals(List.of("account"), checklist.pendingTasks("ana", 10));
        assertEquals(List.of("welcome"), checklist.pendingTasks("bo", 10));
        assertEquals(List.of(), checklist.pendingTasks("unknown", 10));
    }

    @Test
    void level2_duplicateTaskKeepsItsOriginalDueDay() {
        checklist.addTask("ana", "badge", 5);
        assertFalse(checklist.addTask("ana", "badge", 2));
        assertEquals(List.of(), checklist.pendingTasks("ana", 4));
        assertEquals(List.of("badge"), checklist.pendingTasks("ana", 5));
    }

    @Test
    void level3_requiresAllPrerequisitesAndStillListsBlockedTasks() {
        checklist.addTask("ana", "access", 5);
        checklist.addTask("ana", "badge", 2);
        checklist.addTask("ana", "training", 3);
        assertTrue(checklist.addPrerequisite("ana", "access", "badge"));
        assertTrue(checklist.addPrerequisite("ana", "access", "training"));
        assertFalse(checklist.completeTask("ana", "access"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertFalse(checklist.completeTask("ana", "access"));
        assertEquals(List.of("training", "access"), checklist.pendingTasks("ana", 5));
        assertTrue(checklist.completeTask("ana", "training"));
        assertTrue(checklist.completeTask("ana", "access"));
    }

    @Test
    void level3_rejectsACycleWithoutLeavingTheNewDependencyBehind() {
        checklist.addTask("ana", "access", 5);
        checklist.addTask("ana", "account", 3);
        checklist.addTask("ana", "badge", 2);
        assertTrue(checklist.addPrerequisite("ana", "access", "account"));
        assertTrue(checklist.addPrerequisite("ana", "account", "badge"));
        assertFalse(checklist.addPrerequisite("ana", "badge", "access"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertTrue(checklist.completeTask("ana", "account"));
        assertTrue(checklist.completeTask("ana", "access"));
    }

    @Test
    void level3_rejectsACycleBeyondTwoHopsAfterCheckingAnotherBranch() {
        checklist.addTask("ana", "access", 6);
        checklist.addTask("ana", "orientation", 4);
        checklist.addTask("ana", "account", 3);
        checklist.addTask("ana", "training", 2);
        checklist.addTask("ana", "badge", 1);
        assertTrue(checklist.addPrerequisite("ana", "access", "orientation"));
        assertTrue(checklist.addPrerequisite("ana", "access", "account"));
        assertTrue(checklist.addPrerequisite("ana", "account", "training"));
        assertTrue(checklist.addPrerequisite("ana", "training", "badge"));
        assertFalse(checklist.addPrerequisite("ana", "badge", "access"));
        assertTrue(checklist.completeTask("ana", "badge"));
    }

    @Test
    void level3_validatesPrerequisitesWithinTheEmployeeChecklist() {
        checklist.addTask("ana", "badge", 2);
        checklist.addTask("ana", "access", 5);
        checklist.addTask("bo", "training", 1);
        assertFalse(checklist.addPrerequisite("ana", "access", "training"));
        assertFalse(checklist.addPrerequisite("ana", "missing", "badge"));
        assertFalse(checklist.addPrerequisite("ana", "access", "access"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertFalse(checklist.addPrerequisite("ana", "badge", "access"));
        assertTrue(checklist.addPrerequisite("ana", "access", "badge"));
        assertFalse(checklist.addPrerequisite("ana", "access", "badge"));
        assertTrue(checklist.completeTask("ana", "access"));
    }

    @Test
    void level4_reopensDirectAndTransitiveDependentsAcrossBranches() {
        checklist.addTask("ana", "badge", 1);
        checklist.addTask("ana", "account", 2);
        checklist.addTask("ana", "training", 2);
        checklist.addTask("ana", "access", 3);
        checklist.addTask("ana", "welcome", 1);
        checklist.addPrerequisite("ana", "account", "badge");
        checklist.addPrerequisite("ana", "training", "badge");
        checklist.addPrerequisite("ana", "access", "account");
        checklist.addPrerequisite("ana", "access", "training");
        checklist.completeTask("ana", "badge");
        checklist.completeTask("ana", "account");
        checklist.completeTask("ana", "training");
        checklist.completeTask("ana", "access");
        checklist.completeTask("ana", "welcome");
        assertTrue(checklist.reopenTask("ana", "badge"));
        assertEquals(List.of("badge", "account", "training", "access"), checklist.pendingTasks("ana", 3));
        assertTrue(checklist.isComplete("ana", "welcome"));
    }

    @Test
    void level4_reopeningPreservesDueDaysAndPrerequisites() {
        checklist.addTask("ana", "badge", 1);
        checklist.addTask("ana", "access", 3);
        checklist.addPrerequisite("ana", "access", "badge");
        checklist.completeTask("ana", "badge");
        checklist.completeTask("ana", "access");
        assertTrue(checklist.reopenTask("ana", "badge"));
        assertEquals(List.of("badge"), checklist.pendingTasks("ana", 2));
        assertFalse(checklist.completeTask("ana", "access"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertTrue(checklist.completeTask("ana", "access"));
    }

    @Test
    void level4_reopeningOnlyAffectsTheRequestedEmployeesChecklist() {
        checklist.addTask("ana", "badge", 1);
        checklist.addTask("bo", "badge", 1);
        checklist.completeTask("bo", "badge");
        assertFalse(checklist.reopenTask("ana", "missing"));
        assertFalse(checklist.reopenTask("ana", "badge"));
        assertTrue(checklist.completeTask("ana", "badge"));
        assertTrue(checklist.reopenTask("ana", "badge"));
        assertFalse(checklist.isComplete("ana", "badge"));
        assertTrue(checklist.isComplete("bo", "badge"));
    }
}
