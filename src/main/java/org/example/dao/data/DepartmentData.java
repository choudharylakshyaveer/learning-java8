package org.example.dao.data;

import org.example.Department;
import org.example.dao.DepartmentDAO;

import java.util.List;

/**
 * Seed data for DepartmentDAO. 10 entries.
 * Names align with EmployeeData departments so cross-DAO lookups return data.
 */
public class DepartmentData {

    public static List<Department> sample() {
        return List.of(
                new Department(1, "IT", "Mumbai"),
                new Department(2, "Sales", "Chennai"),
                new Department(3, "Admin", "Delhi"),
                new Department(4, "Research", "Hyderabad"),
                new Department(5, "Finance", "Pune"),
                new Department(6, "HR", "Bangalore"),
                new Department(7, "Marketing", "Gurgaon"),
                new Department(8, "Legal", "Kochi"),
                new Department(9, "Support", "Noida"),
                new Department(10, "Operations", "Kolkata")
        );
    }

    public static void load(DepartmentDAO dao) {
        sample().forEach(dao::save);
    }
}
