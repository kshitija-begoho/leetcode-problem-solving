package interviewpractice.debugging;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Debugging exercise. Render employees as an indented hierarchy. Input can arrive in any order.
 * Employee IDs are unique, every non-null manager ID exists, and there are no management cycles.
 *
 * <p>{@code renderCompany} includes every employee exactly once, including employees who have
 * neither a manager nor direct reports. {@code renderTeam} renders only the requested employee
 * and all their descendants, or an empty list for an unknown employee.
 *
 * <p>Put each name on its own line and indent by two spaces per level. Roots start without
 * indentation. Sort roots and siblings by name ascending, then by employee ID ascending.
 * Keep each person's subtree together when rendering the next sibling.
 */
public class EmployeeOrgChart {

    private static final Comparator<Employee> DISPLAY_ORDER =
            Comparator.comparing(Employee::name).thenComparing(Employee::id);

    private final Map<String, Employee> employeesById = new HashMap<>();
    private final Map<String, List<Employee>> reportsByManager = new HashMap<>();

    public EmployeeOrgChart(List<Employee> employees) {
        for (Employee employee : employees) {
            employeesById.put(employee.id(), employee);
            if (employee.managerId() != null) {
                reportsByManager.computeIfAbsent(employee.managerId(), managerId -> new ArrayList<>())
                        .add(employee);
            }

        }
    }

    public List<String> renderCompany() {
        List<String> lines = new ArrayList<>();
        employeesById.values().stream()
               // .filter(employee -> employee.managerId() == null && reportsByManager.containsKey(employee.id()))
                .filter(employee -> employee.managerId() == null)
                .sorted(DISPLAY_ORDER)
                .forEach(employee -> appendTeam(employee, 0, lines));
        return lines;
    }

    public List<String> renderTeam(String employeeId) {
        Employee employee = employeesById.get(employeeId);
        List<String> lines = new ArrayList<>();
        if (employee != null) {
            appendTeam(employee, 0, lines);
        }
        return lines;
    }

    private void appendTeam(Employee employee, int depth, List<String> lines) {
        lines.add("  ".repeat(depth) + employee.name());
        reportsByManager.getOrDefault(employee.id(), List.of()).stream()
                .sorted(DISPLAY_ORDER)
                .forEach(report -> appendTeam(report, depth + 1, lines));
    }

    public record Employee(String id, String name, String managerId) {
    }
}
