package com.practice.employeemanagement.controller;

import com.practice.employeemanagement.Exception.EmailAlreadyExistsException;
import com.practice.employeemanagement.Exception.InvalidSortFieldException;
import com.practice.employeemanagement.Exception.PhoneNumberAlreadyExistsException;
import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.service.EmployeeService;
import com.practice.employeemanagement.utility.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse<EmployeeDTO>> createEmployee(@Valid @RequestBody EmployeeDTO employeeDTO)
            throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
        EmployeeDTO createdEmployee = employeeService.createEmployee(employeeDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, "Employee created successfully", createdEmployee));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> createEmployees(@Valid @RequestBody List<EmployeeDTO> employeeDTOs) {
        List<EmployeeDTO> createdEmployees = employeeService.createEmployees(employeeDTOs);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED, "Employees created successfully", createdEmployees));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployeeById(@PathVariable Long id) {
        EmployeeDTO employee = employeeService.getEmployeeById(id);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employee retrieved successfully", employee));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> getEmployeeByEmail(@PathVariable String email) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employee retrieved successfully", employee));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<EmployeeDTO>>> getAllEmployees() {
        List<EmployeeDTO> employees = employeeService.getAllEmployees();
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employees retrieved successfully", employees));
    }

    @GetMapping("/paged")
    public ResponseEntity<ApiResponse<Page<EmployeeDTO>>> getPagedEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) throws InvalidSortFieldException {

        List<String> allowedSortFields = Arrays.asList("fullName", "department", "manager", "joiningDate");

        if (!allowedSortFields.contains(sortBy)) {
            throw new InvalidSortFieldException("Invalid sort field: " + sortBy + ". Allowed fields are: fullName, department, manager, joiningDate");
        }

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<EmployeeDTO> employees = employeeService.getAllEmployees(pageable);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employees retrieved successfully", employees));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<EmployeeDTO>>> searchEmployeesByName(
            @RequestParam String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "fullName") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<EmployeeDTO> employees = employeeService.searchEmployeesByName(name, pageable);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employees retrieved successfully", employees));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<EmployeeDTO>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
        EmployeeDTO updatedEmployee = employeeService.updateEmployee(id, employeeDTO);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employee updated successfully", updatedEmployee));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK, "Employee deleted successfully"));
    }
}
