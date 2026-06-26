package org.example.dao.data;

import org.example.Employee;
import org.example.dao.EmployeeDAO;

import java.util.List;

/**
 * Seed data for EmployeeDAO. 12 entries.
 */
public class EmployeeData {

    public static List<Employee> sample() {
        return List.of(
                new Employee(1, "Abraham", 29, "IT", "Mumbai", 20000, "Male"),
                new Employee(2, "Mary", 27, "Sales", "Chennai", 25000, "Female"),
                new Employee(3, "Joe", 28, "IT", "Chennai", 22000, "Male"),
                new Employee(4, "John", 29, "Sales", "Gurgaon", 29000, "Male"),
                new Employee(5, "Liza", 25, "Sales", "Bangalore", 32000, "Female"),
                new Employee(6, "Peter", 27, "Admin", "Mumbai", 31500, "Male"),
                new Employee(7, "Harry", 30, "Research", "Kochi", 21000, "Male"),
                new Employee(8, "Nina", 32, "IT", "Pune", 41000, "Female"),
                new Employee(9, "Omar", 35, "Research", "Hyderabad", 38000, "Male"),
                new Employee(10, "Sara", 26, "Admin", "Delhi", 27000, "Female"),
                new Employee(11, "Victor", 41, "IT", "Bangalore", 52000, "Male"),
                new Employee(12, "Tina", 38, "Sales", "Mumbai", 47000, "Female")
        );
    }

    /** Populates the given DAO with all sample employees. */
    public static void load(EmployeeDAO dao) {
        sample().forEach(dao::save);
    }
}
