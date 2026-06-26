package org.example.streams.collectors;

import org.example.Employee;
import org.example.dao.data.EmployeeData;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Collectors that gather elements <b>into a collection or map</b>:
 * {@code toList}, {@code toSet}, {@code toCollection}, {@code toMap} (three
 * overloads), and the unmodifiable variants.
 */
public class ToCollections {

    private static final List<Employee> EMPLOYEES = EmployeeData.sample();

    /**
     * {@code Collectors.toList()} — collect into a {@code List}. The concrete
     * type and mutability are <b>unspecified</b>; if you need guarantees use
     * {@code toCollection(ArrayList::new)} or {@code Stream.toList()}.
     *
     * @return all names
     */
    public static List<String> toList() {
        return EMPLOYEES.stream().map(Employee::getName).collect(Collectors.toList());
    }

    /**
     * {@code Collectors.toSet()} — collect into a {@code Set}, removing
     * duplicates. Encounter order is not preserved.
     *
     * @return distinct departments
     */
    public static Set<String> toSet() {
        return EMPLOYEES.stream().map(Employee::getDepartName).collect(Collectors.toSet());
    }

    /**
     * {@code Collectors.toCollection(Supplier)} — collect into a <b>specific</b>
     * collection type you provide. Here a {@link TreeSet} yields sorted, unique
     * departments.
     *
     * @return departments in a sorted set
     */
    public static Set<String> toCollection() {
        return EMPLOYEES.stream()
                .map(Employee::getDepartName)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    /**
     * {@code Collectors.toMap(keyMapper, valueMapper)} — build a {@code Map}.
     * <b>Throws</b> {@link IllegalStateException} on duplicate keys.
     *
     * @return id → name
     */
    public static Map<Integer, String> toMap() {
        return EMPLOYEES.stream()
                .collect(Collectors.toMap(Employee::getId, Employee::getName));
    }

    /**
     * {@code Collectors.toMap(keyMapper, valueMapper, mergeFunction)} — supply a
     * merge function to resolve duplicate keys instead of throwing. Here we key
     * by department (many duplicates) and merge names with a comma.
     *
     * @return department → comma-joined names
     */
    public static Map<String, String> toMapWithMerge() {
        return EMPLOYEES.stream()
                .collect(Collectors.toMap(
                        Employee::getDepartName,   // key (collides)
                        Employee::getName,         // value
                        (a, b) -> a + ", " + b));  // merge on collision
    }

    /**
     * {@code Collectors.toUnmodifiableList()} — like {@code toList} but the
     * result rejects mutation; ideal for exposing immutable snapshots.
     * Siblings: {@code toUnmodifiableSet}, {@code toUnmodifiableMap}.
     *
     * @return names as an unmodifiable list
     * @since 10
     */
    public static List<String> toUnmodifiableList() {
        return EMPLOYEES.stream()
                .map(Employee::getName)
                .collect(Collectors.toUnmodifiableList());
    }

    /** Runs every to-collection demo. */
    public static void main(String[] args) {
        System.out.println("toList:               " + toList());
        System.out.println("toSet:                " + toSet());
        System.out.println("toCollection (TreeSet):" + toCollection());
        System.out.println("toMap (id->name):     " + toMap());
        System.out.println("toMap (merge):        " + toMapWithMerge());
        System.out.println("toUnmodifiableList:   " + toUnmodifiableList());
    }
}
