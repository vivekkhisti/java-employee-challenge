package com.reliaquest.api.controllerImpl;

import com.reliaquest.api.controller.IEmployeeController;
import com.reliaquest.api.entity.Employee;
import com.reliaquest.api.service.IEmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class IEmployeeControllerImpl implements IEmployeeController<Employee, Map<String, Object>> {

    private final IEmployeeService employeeService;

    public IEmployeeControllerImpl(IEmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    @GetMapping()
    public ResponseEntity<List<Employee>> getAllEmployees() {
        List<Employee> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(employees);
    }

    @Override
    @GetMapping("/search/{searchString}")
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(@PathVariable String searchString) {
        List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString);
        return ResponseEntity.ok(employees);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable String id) {
        Employee employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(employee);
    }

    @Override
    @GetMapping("/highestSalary")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        int highestSalary = employeeService.getHighestSalaryOfEmployees();
        return ResponseEntity.ok(highestSalary);
    }

    @Override
    @GetMapping("/topTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        List<String> topTenEmployees = employeeService.getTopTenHighestEarningEmployeeNames();
        return ResponseEntity.ok(topTenEmployees);
    }

    @Override
    @PostMapping()
    public ResponseEntity<Employee> createEmployee(@RequestBody Map<String, Object> employeeInput) {
        String name = (String) employeeInput.get("name");
        Integer salary = (Integer) employeeInput.get("salary");
        Integer age = (Integer) employeeInput.get("age");
        String title = (String) employeeInput.get("title");

        Employee createdEmployee = employeeService.createEmployee(name, salary, age, title);
        return ResponseEntity.ok(createdEmployee);
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployeeById(@PathVariable String id) {
        String deletedEmployee = employeeService.deleteEmployee(id);
        return ResponseEntity.ok(deletedEmployee);
    }
}
