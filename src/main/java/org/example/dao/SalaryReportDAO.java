package org.example.dao;

import org.example.Employee;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Salary analytics DAO. Depends on EmployeeDAO for raw data.
 */
public class SalaryReportDAO {

    private final EmployeeDAO employeeDAO;

    public SalaryReportDAO(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public double getAverageSalary() {
        List<Employee> all = employeeDAO.findAll();
        if (all.isEmpty()) return 0;
        return all.stream().mapToDouble(Employee::getSalary).average().orElse(0);
    }

    public Optional<Employee> getHighestPaidEmployee() {
        return employeeDAO.findAll().stream()
                .max(Comparator.comparingDouble(Employee::getSalary));
    }

    public Optional<Employee> getLowestPaidEmployee() {
        return employeeDAO.findAll().stream()
                .min(Comparator.comparingDouble(Employee::getSalary));
    }

    /** Average salary per department. */
    public Map<String, Double> getAverageSalaryByDepartment() {
        Map<String, Double> totalMap = new HashMap<>();
        Map<String, Integer> countMap = new HashMap<>();

        for (Employee e : employeeDAO.findAll()) {
            totalMap.merge(e.getDepartName(), e.getSalary(), Double::sum);
            countMap.merge(e.getDepartName(), 1, Integer::sum);
        }

        Map<String, Double> avgMap = new HashMap<>();
        for (String dept : totalMap.keySet()) {
            avgMap.put(dept, totalMap.get(dept) / countMap.get(dept));
        }
        return avgMap;
    }

    /** Returns employees whose salary is above the overall average. */
    public List<Employee> getAboveAverageEarners() {
        double avg = getAverageSalary();
        return employeeDAO.findAll().stream()
                .filter(e -> e.getSalary() > avg)
                .toList();
    }

    /** Total salary bill across all employees. */
    public double getTotalSalaryBill() {
        return employeeDAO.findAll().stream()
                .mapToDouble(Employee::getSalary)
                .sum();
    }
}
