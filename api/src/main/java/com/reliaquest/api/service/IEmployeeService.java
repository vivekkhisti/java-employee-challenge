package com.reliaquest.api.service;

import java.util.List;

import com.reliaquest.api.entity.Employee;

public interface IEmployeeService {
    List<Employee> getAllEmployees();

    List<Employee> getEmployeesByNameSearch(String name);

    Employee getEmployeeById(String id);

    int getHighestSalaryOfEmployees();

    List<String> getTopTenHighestEarningEmployeeNames();

    Employee createEmployee(String name, Integer salary, Integer age, String title);

    String deleteEmployee(String id);
}