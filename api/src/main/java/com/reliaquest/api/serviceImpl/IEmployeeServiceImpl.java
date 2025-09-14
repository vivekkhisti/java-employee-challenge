package com.reliaquest.api.serviceImpl;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.entity.Employee;
import com.reliaquest.api.service.IEmployeeService;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class IEmployeeServiceImpl implements IEmployeeService {

    private final WebClient webClient;

    public IEmployeeServiceImpl(WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees...");
        try {
            List<Employee> employees = webClient.get()
                    .uri("/employee")
                    .retrieve()
                    .bodyToFlux(Employee.class)
                    .collectList()
                    .block();
            log.info("Fetched {} employees", employees.size());
            return employees;
        } catch (Exception e) {
            log.error("Error fetching all employees", e);
            throw new RuntimeException("Failed to fetch employees", e);
        }
    }

    @Override
    public List<Employee> getEmployeesByNameSearch(String name) {
        log.info("Searching employees by name: {}", name);
        List<Employee> employees = getAllEmployees().stream()
                .filter(employee -> employee.getEmployeeName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
        log.info("Found {} employees matching '{}'", employees.size(), name);
        return employees;
    }

    @Override
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee with ID: {}", id);
        try {
            Employee employee = webClient.get()
                    .uri("/employee/{id}", id)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError(),
                            clientResponse -> {
                                log.error("Employee with ID {} not found", id);
                                return Mono.error(new EmployeeNotFoundException("Employee with ID " + id + " not found"));
                            }
                    )
                    .bodyToMono(Employee.class)
                    .block();
            log.info("Fetched employee: {}", employee);
            return employee;
        } catch (EmployeeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error fetching employee with ID: {}", id, e);
            throw new RuntimeException("Failed to fetch employee", e);
        }
    }

    @Override
    public int getHighestSalaryOfEmployees() {
        log.info("Fetching highest salary of employees...");
        int highestSalary = getAllEmployees().stream()
                .mapToInt(Employee::getEmployeeSalary)
                .max()
                .orElse(0);
        log.info("Highest salary found: {}", highestSalary);
        return highestSalary;
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees...");
        List<String> topTenEmployees = getAllEmployees().stream()
                .sorted(Comparator.comparingInt(Employee::getEmployeeSalary).reversed())
                .limit(10)
                .map(Employee::getEmployeeName)
                .collect(Collectors.toList());
        log.info("Top 10 highest earning employees: {}", topTenEmployees);
        return topTenEmployees;
    }

    @Override
    public Employee createEmployee(String name, Integer salary, Integer age, String title) {
        log.info("Creating employee: name={}, salary={}, age={}, title={}", name, salary, age, title);
        var requestBody = Map.of(
                "name", name,
                "salary", salary,
                "age", age,
                "title", title
        );

        try {
            Employee createdEmployee = webClient.post()
                    .uri("/employee")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Employee.class)
                    .block();
            log.info("Employee created: {}", createdEmployee);
            return createdEmployee;
        } catch (Exception e) {
            log.error("Error creating employee", e);
            throw new RuntimeException("Failed to create employee", e);
        }
    }

    @Override
    public String deleteEmployee(String id) {
        log.info("Deleting employee with ID: {}", id);
        try {
            // First get the employee to get their name for deletion
            Employee employee = getEmployeeById(id);
            String employeeName = employee.getEmployeeName();
            
            String response = webClient.delete()
                    .uri("/employee/{name}", employeeName)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError(),
                            clientResponse -> {
                                log.error("Employee with name {} not found", employeeName);
                                return Mono.error(new EmployeeNotFoundException("Employee with name " + employeeName + " not found"));
                            }
                    )
                    .bodyToMono(String.class)
                    .block();
            log.info("Deleted employee with name {}: {}", employeeName, response);
            return employeeName;
        } catch (EmployeeNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error deleting employee with ID: {}", id, e);
            throw new RuntimeException("Failed to delete employee", e);
        }
    }
}
