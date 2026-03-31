package com.corporate.controller;

import com.corporate.dto.EmployeeDTO;
import com.corporate.entity.Employee;
import com.corporate.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/employee")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('EMPLOYEE')")
public class EmployeeController {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Get employee profile (current authenticated user's information)
     */
    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(Authentication authentication) {
        try {
            String username = authentication.getName();
            log.info("Fetching profile for user: {}", username);

            // In a real application, you would fetch the actual employee record
            // For this demo, we return a sample profile
            Map<String, Object> profile = new HashMap<>();
            profile.put("message", "Profile retrieved successfully");
            profile.put("username", username);
            profile.put("role", "EMPLOYEE");
            profile.put("timestamp", System.currentTimeMillis());

            return ResponseEntity.ok(profile);
        } catch (Exception ex) {
            log.error("Error retrieving profile: {}", ex.getMessage());
            Map<String, String> response = new HashMap<>();
            response.put("error", "Failed to retrieve profile: " + ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }

    /**
     * Get all employees (employees can view all employees)
     */
    @GetMapping("/view-all")
    public ResponseEntity<?> getAllEmployees() {
        try {
            List<Employee> employees = employeeRepository.findAll();
            List<EmployeeDTO> employeeDTOs = employees.stream()
                    .map(emp -> EmployeeDTO.builder()
                            .id(emp.getId())
                            .name(emp.getName())
                            .email(emp.getEmail())
                            .department(emp.getDepartment())
                            .position(emp.getPosition())
                            .build())
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "All employees retrieved successfully");
            response.put("count", employees.size());
            response.put("employees", employeeDTOs);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error retrieving employees: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse("Failed to retrieve employees: " + ex.getMessage()));
        }
    }

    /**
     * Get employees by department
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<?> getEmployeesByDepartment(@PathVariable String department) {
        try {
            List<Employee> employees = employeeRepository.findByDepartment(department);
            List<EmployeeDTO> employeeDTOs = employees.stream()
                    .map(emp -> EmployeeDTO.builder()
                            .id(emp.getId())
                            .name(emp.getName())
                            .email(emp.getEmail())
                            .department(emp.getDepartment())
                            .position(emp.getPosition())
                            .build())
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Employees in department: " + department);
            response.put("count", employees.size());
            response.put("employees", employeeDTOs);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error retrieving employees by department: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse("Failed to retrieve employees: " + ex.getMessage()));
        }
    }

    /**
     * Get specific employee details
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getEmployeeById(@PathVariable Long id) {
        try {
            Employee employee = employeeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

            EmployeeDTO employeeDTO = EmployeeDTO.builder()
                    .id(employee.getId())
                    .name(employee.getName())
                    .email(employee.getEmail())
                    .department(employee.getDepartment())
                    .position(employee.getPosition())
                    .build();

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Employee details retrieved successfully");
            response.put("employee", employeeDTO);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error retrieving employee: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(buildErrorResponse("Failed to retrieve employee: " + ex.getMessage()));
        }
    }

    /**
     * Helper method to build error response
     */
    private Map<String, String> buildErrorResponse(String message) {
        Map<String, String> response = new HashMap<>();
        response.put("error", message);
        return response;
    }
}
