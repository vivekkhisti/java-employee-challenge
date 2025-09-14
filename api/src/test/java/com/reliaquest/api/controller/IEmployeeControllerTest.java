package com.reliaquest.api.controller;

import com.reliaquest.api.controllerImpl.IEmployeeControllerImpl;
import com.reliaquest.api.entity.Employee;
import com.reliaquest.api.service.IEmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@WebMvcTest(controllers = IEmployeeControllerImpl.class)
@Import(IEmployeeControllerImpl.class)
@ContextConfiguration(classes = { IEmployeeControllerTest.WebClientTestConfig.class })
public class IEmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IEmployeeService employeeService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGetAllEmployees() throws Exception {
        Employee employee1 = new Employee("1", "fname1 lname1", 50000, 30, "Engineer", "test@company.com", "");
        Employee employee2 = new Employee("2", "fname2 lname2", 60000, 25, "Manager", "test2@company.com", "");
        List<Employee> employees = Arrays.asList(employee1, employee2);

        when(employeeService.getAllEmployees()).thenReturn(employees);

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(2)))
                .andExpect(jsonPath("$[0].employee_name", is("fname1 lname1")))
                .andExpect(jsonPath("$[1].employee_name", is("fname2 lname2")));
    }

    @Test
    public void testGetEmployeesByNameSearch() throws Exception {
        Employee employee1 = new Employee("1", "fname1 lname1", 50000, 30, "Engineer", "test@company.com", "");
        List<Employee> employees = Arrays.asList(employee1);

        when(employeeService.getEmployeesByNameSearch("fname1")).thenReturn(employees);

        mockMvc.perform(get("/api/employees/search/fname1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(1)))
                .andExpect(jsonPath("$[0].employee_name", is("fname1 lname1")));
    }

    @Test
    public void testGetEmployeeById() throws Exception {
        Employee employee = new Employee("1", "fname1 lname1", 50000, 30, "Engineer", "test@company.com", "");

        when(employeeService.getEmployeeById("1")).thenReturn(employee);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employee_name", is("fname1 lname1")))
                .andExpect(jsonPath("$.employee_salary", is(50000)));
    }

    @Test
    public void testGetHighestSalaryOfEmployees() throws Exception {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(60000);

        mockMvc.perform(get("/api/employees/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(60000)));
    }

    @Test
    public void testGetTopTenHighestEarningEmployeeNames() throws Exception {
        List<String> topEmployees = Arrays.asList("fname1 lname1", "fname2 lname2");

        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(topEmployees);

        mockMvc.perform(get("/api/employees/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size()", is(2)))
                .andExpect(jsonPath("$[0]", is("fname1 lname1")))
                .andExpect(jsonPath("$[1]", is("fname2 lname2")));
    }

    @Test
    public void testCreateEmployee() throws Exception {
        Map<String, Object> employeeInput = new HashMap<>();
        employeeInput.put("name", "fname1 lname1");
        employeeInput.put("salary", 50000);
        employeeInput.put("age", 30);
        employeeInput.put("title", "Engineer");

        Employee createdEmployee = new Employee("1", "fname1 lname1", 50000, 30, "Engineer", "test@company.com", "");

        when(employeeService.createEmployee("fname1 lname1", 50000, 30, "Engineer")).thenReturn(createdEmployee);

        mockMvc.perform(post("/api/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\": \"fname1 lname1\", \"salary\": 50000, \"age\": 30, \"title\": \"Engineer\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employee_name", is("fname1 lname1")))
                .andExpect(jsonPath("$.employee_salary", is(50000)))
                .andExpect(jsonPath("$.employee_age", is(30)));
    }

    @Test
    public void testDeleteEmployeeById() throws Exception {
        when(employeeService.deleteEmployee("1")).thenReturn("fname1 lname1");

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("fname1 lname1"));
    }

    @Configuration
    static class WebClientTestConfig {
        @Bean
        public WebClient.Builder webClientBuilder() {
            return WebClient.builder();
        }
    }
}
