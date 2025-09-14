package com.reliaquest.api.service;

import com.reliaquest.api.exception.EmployeeNotFoundException;
import com.reliaquest.api.entity.Employee;
import com.reliaquest.api.serviceImpl.IEmployeeServiceImpl;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import java.io.IOException;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.HttpHeaders.CONTENT_TYPE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

public class IEmployeeServiceImplTest {

    private MockWebServer mockWebServer;
    private IEmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        
        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();
        employeeService = new IEmployeeServiceImpl(webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void testGetAllEmployees() throws Exception {
        String mockResponseBody = "[{\"id\":\"1\",\"employee_name\":\"fname1 lname1\",\"employee_salary\":50000,\"employee_age\":30,\"employee_title\":\"Engineer\",\"employee_email\":\"test@company.com\",\"profile_image\":\"\"},{\"id\":\"2\",\"employee_name\":\"fname2 lname2\",\"employee_salary\":60000,\"employee_age\":25,\"employee_title\":\"Manager\",\"employee_email\":\"test2@company.com\",\"profile_image\":\"\"}]";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE));

        List<Employee> employees = employeeService.getAllEmployees();

        assertEquals(2, employees.size());
        assertEquals("fname1 lname1", employees.get(0).getEmployeeName());
        assertEquals("fname2 lname2", employees.get(1).getEmployeeName());
    }

    @Test
    void testGetEmployeeById() throws Exception {
        String mockResponseBody = "{\"id\":\"1\",\"employee_name\":\"fname1 lname1\",\"employee_salary\":50000,\"employee_age\":30,\"employee_title\":\"Engineer\",\"employee_email\":\"test@company.com\",\"profile_image\":\"\"}";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE));

        Employee employee = employeeService.getEmployeeById("1");

        assertNotNull(employee);
        assertEquals("fname1 lname1", employee.getEmployeeName());
        assertEquals(50000, employee.getEmployeeSalary());
        assertEquals(30, employee.getEmployeeAge());
    }

    @Test
    void testGetEmployeeByIdNotFound() throws Exception {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        Exception exception = assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.getEmployeeById("1");
        });

        String expectedMessage = "Employee with ID 1 not found";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }

    @Test
    void testCreateEmployee() throws Exception {
        String mockResponseBody = "{\"id\":\"1\",\"employee_name\":\"fname1 lname1\",\"employee_salary\":50000,\"employee_age\":30,\"employee_title\":\"Engineer\",\"employee_email\":\"test@company.com\",\"profile_image\":\"\"}";

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE));

        Employee createdEmployee = employeeService.createEmployee("fname1 lname1", 50000, 30, "Engineer");

        assertNotNull(createdEmployee);
        assertEquals("fname1 lname1", createdEmployee.getEmployeeName());
        assertEquals(50000, createdEmployee.getEmployeeSalary());
        assertEquals(30, createdEmployee.getEmployeeAge());
    }

    @Test
    void testDeleteEmployee() throws Exception {
        // Mock the GET request to fetch employee by ID
        String mockEmployeeResponse = "{\"id\":\"1\",\"employee_name\":\"fname1 lname1\",\"employee_salary\":50000,\"employee_age\":30,\"employee_title\":\"Engineer\",\"employee_email\":\"test@company.com\",\"profile_image\":\"\"}";
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockEmployeeResponse)
                .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE));

        // Mock the DELETE request
        String mockDeleteResponse = "true";
        mockWebServer.enqueue(new MockResponse()
                .setBody(mockDeleteResponse)
                .addHeader(CONTENT_TYPE, APPLICATION_JSON_VALUE));

        String response = employeeService.deleteEmployee("1");

        assertEquals("fname1 lname1", response);
    }

    @Test
    void testDeleteEmployeeNotFound() throws Exception {
        mockWebServer.enqueue(new MockResponse().setResponseCode(404));

        Exception exception = assertThrows(EmployeeNotFoundException.class, () -> {
            employeeService.deleteEmployee("1");
        });

        String expectedMessage = "Employee with ID 1 not found";
        String actualMessage = exception.getMessage();

        assertTrue(actualMessage.contains(expectedMessage));
    }
}
