package org.example.dao;

import org.example.Employee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class EmployeeDAO {

    private final Map<Integer, Employee> store = new HashMap<>();

    public void save(Employee employee) {
        store.put(employee.getId(), employee);
    }

    public Optional<Employee> findById(int id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Employee> findAll() {
        return new ArrayList<>(store.values());
    }

    public List<Employee> findByDepartment(String departName) {
        List<Employee> result = new ArrayList<>();
        for (Employee e : store.values()) {
            if (e.getDepartName().equalsIgnoreCase(departName)) {
                result.add(e);
            }
        }
        return result;
    }

    public void update(Employee employee) {
        if (!store.containsKey(employee.getId())) {
            throw new IllegalArgumentException("Employee not found: " + employee.getId());
        }
        store.put(employee.getId(), employee);
    }

    public boolean delete(int id) {
        return store.remove(id) != null;
    }

    public int count() {
        return store.size();
    }
}
