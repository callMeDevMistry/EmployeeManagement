package com.practice.employeemanagement.service;

import com.practice.employeemanagement.Exception.EmailAlreadyExistsException;
import com.practice.employeemanagement.Exception.PhoneNumberAlreadyExistsException;
import com.practice.employeemanagement.dto.EmployeeDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    EmployeeDTO createEmployee(EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException;

    List<EmployeeDTO> createEmployees(List<EmployeeDTO> employeeDTOs);

    EmployeeDTO getEmployeeById(Long id);

    EmployeeDTO getEmployeeByEmail(String email);

    List<EmployeeDTO> getAllEmployees();

    Page<EmployeeDTO> getAllEmployees(Pageable pageable);

    Page<EmployeeDTO> searchEmployeesByName(String name, Pageable pageable);

    EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException;

    EmployeeDTO softDeleteEmployee(Long id);

    void deleteEmployee(Long id);

    boolean existsByEmail(String email);

    boolean existsByPhoneNumber(String phoneNumber);
}
