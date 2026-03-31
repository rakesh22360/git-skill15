package com.corporate.controller;

import com.corporate.dto.EmployeeDTO;
import com.corporate.entity.Employee;
import com.corporate.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * Add new employee - Admin only
     */
    @PostMapping("/add")
    public ResponseEntity<?> addEmployee(@RequestBody EmployeeDTO employeeDTO) {
        try {
            Employee employee = Employee.builder()
                    .name(employeeDTO.getName())
                    .email(employeeDTO.getEmail())
                    .department(employeeDTO.getDepartment())
                    .position(employeeDTO.getPosition())
                    .build();

            Employee savedEmployee = employeeRepository.save(employee);
            log.info("Employee added successfully: {}", savedEmployee.getId());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(buildResponse("Employee added successfully", savedEmployee));
        } catch (Exception ex) {
            log.error("Error adding employee: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse("Failed to add employee: " + ex.getMessage()));
        }
    }

    /**
     * Delete employee - Admin only
     */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable Long id) {
        try {
            if (!employeeRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(buildErrorResponse("Employee not found with id: " + id));
            }

            employeeRepository.deleteById(id);
            log.info("Employee deleted successfully: {}", id);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Employee deleted successfully");
            response.put("id", id);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            log.error("Error deleting employee: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse("Failed to delete employee: " + ex.getMessage()));
        }
    }

    /**
     * Get all employees - Admin only
     */
    @GetMapping("/employees")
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
     * Update employee - Admin only
     */
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable Long id, @RequestBody EmployeeDTO employeeDTO) {
        try {
            Employee employee = employeeRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

            employee.setName(employeeDTO.getName());
            employee.setEmail(employeeDTO.getEmail());
            employee.setDepartment(employeeDTO.getDepartment());
            employee.setPosition(employeeDTO.getPosition());

            Employee updatedEmployee = employeeRepository.save(employee);
            log.info("Employee updated successfully: {}", id);

            return ResponseEntity.ok(buildResponse("Employee updated successfully", updatedEmployee));
        } catch (Exception ex) {
            log.error("Error updating employee: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(buildErrorResponse("Failed to update employee: " + ex.getMessage()));
        }
    }

    /**
     * Helper method to build success response
     */
    private Map<String, Object> buildResponse(String message, Employee employee) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", message);
        response.put("employee", EmployeeDTO.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .department(employee.getDepartment())
                .position(employee.getPosition())
                .build());
        return response;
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
