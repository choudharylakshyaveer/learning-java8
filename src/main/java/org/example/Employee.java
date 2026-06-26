package org.example;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class Employee {

  private int id;
  private String name;
  private int age;
  private String departName;
  private String address;
  private double salary;

  private String gender;
}
