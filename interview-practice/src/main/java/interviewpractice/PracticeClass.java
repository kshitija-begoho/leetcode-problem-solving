package interviewpractice;


import java.util.*;
import java.util.stream.Collectors;

public class PracticeClass {

    Map<String,Employee> employeesById = new HashMap<>(Map.of("Id1",new Employee("Ray",10),
            "Id2",new Employee("Day", 20), "Id3",new Employee("Jack", 10)));
    record Employee(String name, int salary)
    {

    }


    public List<String> getSortedEmployees()
    {
        //sort by descending salaries and then by employee ids
        //Comparator<Map.Entry<String,Employee>> order = Map.Entry.<String, Employee>comparingByValue(Comparator.comparingInt(Employee::salary)).reversed().thenComparing(Map.Entry.comparingByKey());
        // Lambda version <-> Method reference shorthand
        //(Employee::salary) -> (emp -> emp.salary)
// Step 1: Define how to compare two Employees (by salary)
        Comparator<Employee> bySalary = Comparator.comparingInt(Employee::salary);

// Step 2: Lift that into a Map.Entry comparator (comparing by Value)
        Comparator<Map.Entry<String, Employee>> byEntrySalary = Map.Entry.comparingByValue(bySalary);

// Step 3: Reverse it for highest-to-lowest salary
        Comparator<Map.Entry<String, Employee>> bySalaryDesc = byEntrySalary.reversed();

// Step 4: Define the tie-breaker (comparing by Map Key)
        Comparator<Map.Entry<String, Employee>> byKey = Map.Entry.comparingByKey();

// Step 5: Combine them into the final Comparator
        Comparator<Map.Entry<String, Employee>> order = bySalaryDesc.thenComparing(byKey);
        return employeesById.entrySet().stream().sorted(order).map(entry -> entry.getKey()+":"+entry.getValue().name).toList();
       // return List.of();
    }

    public static void main(String[] args) {
        PracticeClass practiceClass = new PracticeClass();
        practiceClass.getSortedEmployees().forEach(System.out::println);
    }
}
