package com.practice.employeemanagement.service;

import com.practice.employeemanagement.Exception.EmailAlreadyExistsException;
import com.practice.employeemanagement.Exception.PhoneNumberAlreadyExistsException;
import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.utility.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    ApiResponse<EmployeeDTO> createEmployee(EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException;

    ApiResponse<List<EmployeeDTO>> createEmployees(List<EmployeeDTO> employeeDTOs);

    ApiResponse<EmployeeDTO> getEmployeeById(Long id);

    ApiResponse<EmployeeDTO> getEmployeeByEmail(String email);

    ApiResponse<List<EmployeeDTO>> getAllEmployees();

    Page<EmployeeDTO> getAllEmployees(Pageable pageable);

    Page<EmployeeDTO> searchEmployeesByName(String name, Pageable pageable);

    ApiResponse<EmployeeDTO> updateEmployee(Long id, EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException;

    ApiResponse<Void> deleteEmployee(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}
