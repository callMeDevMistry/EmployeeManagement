package com.practice.employeemanagement.service;

import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.model.Employee;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    EmployeeDTO createEmployee(EmployeeDTO employeeDTO);

    EmployeeDTO getEmployeeById(Long id);

    EmployeeDTO getEmployeeByEmail(String email);

    List<EmployeeDTO> getAllEmployees();

    Page<EmployeeDTO> getAllEmployees(Pageable pageable);

    Page<EmployeeDTO> searchEmployeesByName(String name, Pageable pageable);

    EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO);

    void deleteEmployee(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    List<EmployeeDTO> createEmployeesBulk(@Valid List<EmployeeDTO> employeeDTOs);
}
