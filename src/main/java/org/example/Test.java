package org.example;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Test {

  public static void main(String[] args) {
    List<Employee> employees = Arrays.asList(
            new Employee(1, "Abraham", 29, "IT", "Mumbai", 20000, "Male"),
            new Employee(2, "Mary", 27, "Sales", "Chennai", 25000, "Female"),
            new Employee(3, "Joe", 28, "IT", "Chennai", 22000, "Male"),
            new Employee(4, "John", 29, "Sales", "Gurgaon", 29000, "Male"),
            new Employee(5, "Liza", 25, "Sales", "Bangalore", 32000, "Female"),
            new Employee(6, "Peter", 27, "Admin", "Mumbai", 31500, "Male"),
            new Employee(7, "Harry", 30, "Research", "Kochi", 21000, "Male")
    );

    //    Group The employees By Department Names
    Map<String, List<Employee>> collect = employees.stream()
//            .map(emp -> emp.getName())
            .collect(
                    Collectors.groupingBy(Employee::getDepartName, Collectors.toList())
            );
    System.out.println(collect);
  }
}
