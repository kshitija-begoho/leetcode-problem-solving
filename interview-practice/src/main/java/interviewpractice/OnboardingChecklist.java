package interviewpractice;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Track onboarding tasks for employees. Start with an empty checklist. IDs are nonempty,
 * case-sensitive strings, and due days are nonnegative integers. A task ID is unique within
 * an employee's checklist. An operation returning false leaves every checklist unchanged.
 *
 * <p>Level 1. {@code addTask} adds a pending task and returns true, or returns false if that
 * employee already has the task ID. {@code completeTask} marks a pending task complete and
 * returns true. It returns false if the task is unknown or already complete. {@code isComplete}
 * returns true only for a completed task.
 *
 * <p>Level 2. {@code pendingTasks} lists the IDs of that employee's pending tasks due on or
 * before {@code throughDay}. Order them by due day ascending, then task ID ascending. Return
 * an empty list if none qualify, including for an unknown employee.
 *
 * <p>Level 3. {@code addPrerequisite} makes one task depend on another. Both tasks must exist
 * in the employee's checklist, and the task receiving the prerequisite must be pending. Return
 * false for a missing task, a self-dependency, a duplicate direct dependency, or any dependency
 * that would create a cycle. The prerequisite may already be complete. {@code completeTask}
 * now also returns false unless all the task's prerequisites are complete. A blocked task still
 * counts as pending for {@code pendingTasks}.
 *
 * <p>Level 4. {@code reopenTask} returns false for an unknown or already pending task. On success
 * it marks the task pending again, along with every completed task that depends on it directly
 * or through other tasks. Prerequisite relationships and due days are preserved.
 */
public class OnboardingChecklist {

    HashMap<String, HashMap<String, Task>> empOnboardingTasks = new HashMap<>();
    record Task(Integer dueDay, String status, ArrayList<String> preReqIds) { }

    public boolean addTask(String employeeId, String taskId, int dueDay) {
        if(empOnboardingTasks.containsKey(employeeId))
        {
            if(!empOnboardingTasks.get(employeeId).containsKey(taskId))
            {
                HashMap<String, Task> onboardingTask = new HashMap<>();
                Task task = new Task(dueDay, "P", new ArrayList<>());
                onboardingTask.put(taskId, task);
                empOnboardingTasks.get(employeeId).put(taskId, task);
                return true;
            }
            else {
                return false;
            }

        }
        else {
            HashMap<String, Task> onboardingTask = new HashMap<>();
            Task task = new Task(dueDay, "P", new ArrayList<>());
            onboardingTask.put(taskId, task);
            empOnboardingTasks.put(employeeId, onboardingTask);
            return true;
        }

    }

    public boolean completeTask(String employeeId, String taskId) {
        //marks a pending task complete and
 // returns true. It returns false if the task is unknown or already complete
        if(empOnboardingTasks.containsKey(employeeId))
        {
            if(empOnboardingTasks.get(employeeId).containsKey(taskId))
            {
                if(empOnboardingTasks.get(employeeId).get(taskId).status.equals("P"))
                {
                    if(isPreRequisiteComplete(employeeId, taskId))
                    {
                        Task task = new Task(empOnboardingTasks.get(employeeId).get(taskId).dueDay, "C",empOnboardingTasks.get(employeeId).get(taskId).preReqIds);
                        empOnboardingTasks.get(employeeId).put(taskId, task);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isComplete(String employeeId, String taskId) {
        if(empOnboardingTasks.containsKey(employeeId))
        {
            if(empOnboardingTasks.get(employeeId).containsKey(taskId))
            {

                if(empOnboardingTasks.get(employeeId).get(taskId).status.equals("C"))
                {
                    if(isPreRequisiteComplete(employeeId, taskId)){
                            return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean isPreRequisiteComplete(String employeeId, String taskId) {

            for (String pre :empOnboardingTasks.get(employeeId).get(taskId).preReqIds)
            {
                if(empOnboardingTasks.get(employeeId).containsKey(pre))
                {
                    if(empOnboardingTasks.get(employeeId).get(pre).status.equals("P"))
                    {
                        return false;
                    }
                }
            }
            return true;
        }


    public List<String> pendingTasks(String employeeId, int throughDay) {
//        lists the IDs of that employee's pending tasks due on or
//                * before {@code throughDay}. Order them by due day ascending, then task ID ascending. Return
//                * an empty list if none qualify, including for an unknown employee.

        if(empOnboardingTasks.containsKey(employeeId))
        {
            return  empOnboardingTasks.get(employeeId).entrySet().stream().filter(entry -> entry.getValue().status.equals("P") && entry.getValue().dueDay <= throughDay).
                   sorted(HashMap.Entry.comparingByValue(Comparator.comparingInt(Task::dueDay))).
                     map(HashMap.Entry::getKey).collect(Collectors.toList());
        }

        return List.of();
    }

    public boolean addPrerequisite(String employeeId, String taskId, String prerequisiteId) {
//        makes one task depend on another. Both tasks must exist
// * in the employee's checklist, and the task receiving the prerequisite must be pending. Return
//                * false for a missing task, a self-dependency, a duplicate direct dependency, or any dependency
// * that would create a cycle. The prerequisite may already be complete.
        //reject conditions

        if(taskId.equals(prerequisiteId))
        {
            return false;
        }
        if(empOnboardingTasks.containsKey(employeeId))
        {
            if(empOnboardingTasks.get(employeeId).containsKey(taskId))
            {
                if(empOnboardingTasks.get(employeeId).get(taskId).status.equals("P")) {



                    if(isCyclicPreRequisite(empOnboardingTasks.get(employeeId), taskId, prerequisiteId))
                    {
                        return false;
                    }
                    if(empOnboardingTasks.get(employeeId).get(taskId).preReqIds() != null && empOnboardingTasks.get(employeeId).get(taskId).preReqIds().contains(prerequisiteId))
                    {
                        return false;
                    }
                    if(empOnboardingTasks.get(employeeId).containsKey(prerequisiteId))
                    {
                        empOnboardingTasks.get(employeeId).get(taskId).preReqIds.add(prerequisiteId);
                        return true;
                    }

                }
            }
        }
        return false;
    }

    private boolean isCyclicPreRequisite(Map<String, Task> tasks, String taskId, String prerequisiteId) {
        return reachesTask(tasks, prerequisiteId, taskId, new HashSet<>());
    }

    private boolean reachesTask(Map<String, Task> tasks, String currentId, String targetId, Set<String> visited) {
        if (currentId.equals(targetId)) {
            return true;
        }

        Task current = tasks.get(currentId);
        if (current == null || !visited.add(currentId)) {
            return false;
        }

        for (String nextId : current.preReqIds()) {
            if (reachesTask(tasks, nextId, targetId, visited)) {
                return true;
            }
        }
        return false;
    }

    public boolean reopenTask(String employeeId, String taskId) {
        throw new UnsupportedOperationException();
    }
}
