package interviewpractice.debugging;

import java.util.List;

import interviewpractice.debugging.EmployeeOrgChart.Employee;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmployeeOrgChartTest {

    @Test
    void rendersSiblingsInAlphabeticalOrder() {
        EmployeeOrgChart chart = new EmployeeOrgChart(List.of(
                new Employee("zuri", "Zuri", "ada"),
                new Employee("ada", "Ada", null),
                new Employee("lin", "Lin", "ada")));

        assertEquals(List.of("Ada", "  Lin", "  Zuri"), chart.renderCompany());
    }

    @Test
    void startsTeamAtRequestedEmployee() {
        EmployeeOrgChart chart = new EmployeeOrgChart(List.of(
                new Employee("ada", "Ada", null),
                new Employee("lin", "Lin", "ada"),
                new Employee("zuri", "Zuri", "ada")));

        assertEquals(List.of("Lin"), chart.renderTeam("lin"));
        assertEquals(List.of(), chart.renderTeam("missing"));
    }

    @Test
    void companyChartIncludesAnEmployeeWhoWorksAlone() {
        EmployeeOrgChart chart = new EmployeeOrgChart(List.of(
                new Employee("morgan", "Morgan", null),
                new Employee("lin", "Lin", "ada"),
                new Employee("ada", "Ada", null)));

        assertEquals(List.of("Ada", "  Lin", "Morgan"), chart.renderCompany());
    }

    @Test
    void keepsEachSubtreeIndentedAtItsActualDepth() {
        EmployeeOrgChart chart = new EmployeeOrgChart(List.of(
                new Employee("zuri", "Zuri", "ada"),//Zuri, Lin -> ada ,
                new Employee("jo", "Jo", "lin"),
                new Employee("lin", "Lin", "ada"),
                new Employee("ada", "Ada", null))); //jo -> Lin -> ada

        assertEquals(List.of("Ada", "  Lin", "    Jo", "  Zuri"), chart.renderTeam("ada"));
    }
}
