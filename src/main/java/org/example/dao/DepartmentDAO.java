package org.example.dao;

import org.example.Department;
import org.example.Employee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Manages departments. Uses EmployeeDAO to look up employees belonging to a department.
 */
public class DepartmentDAO {

    private final Map<Integer, Department> store = new HashMap<>();
    private final EmployeeDAO employeeDAO;

    public DepartmentDAO(EmployeeDAO employeeDAO) {
        this.employeeDAO = employeeDAO;
    }

    public void save(Department department) {
        store.put(department.getId(), department);
    }

    public Optional<Department> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public Optional<Department> findByName(String name) {
        return store.values().stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Department> findAll() {
        return new ArrayList<>(store.values());
    }

    public void update(Department department) {
        if (!store.containsKey(department.getId())) {
            throw new IllegalArgumentException("Department not found: " + department.getId());
        }
        store.put(department.getId(), department);
    }

    public boolean delete(int id) {
        return store.remove(id) != null;
    }

    /** Returns all employees in the given department. Delegates to EmployeeDAO. */
    public List<Employee> getEmployeesInDepartment(String departName) {
        return employeeDAO.findByDepartment(departName);
    }

    /** Returns count of employees per department name. */
    public Map<String, Integer> getHeadcountByDepartment() {
        Map<String, Integer> headcount = new HashMap<>();
        for (Department dept : store.values()) {
            int count = employeeDAO.findByDepartment(dept.getName()).size();
            headcount.put(dept.getName(), count);
        }
        return headcount;
    }
}
