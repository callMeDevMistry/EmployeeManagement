package com.practice.employeemanagement.service.impl;

import com.practice.employeemanagement.Exception.EmailAlreadyExistsException;
import com.practice.employeemanagement.Exception.PhoneNumberAlreadyExistsException;
import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.mapper.EmployeeMapper;
import com.practice.employeemanagement.model.Employee;
import com.practice.employeemanagement.repository.EmployeeRepository;
import com.practice.employeemanagement.service.EmployeeService;
import com.practice.employeemanagement.utility.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public ApiResponse<EmployeeDTO> createEmployee(EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
        if (existsByEmail(employeeDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        if (existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
            throw new PhoneNumberAlreadyExistsException("Employee with phone number " + employeeDTO.getPhoneNumber() + " already exists");
        }

        Employee employee = EmployeeMapper.toEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        return ApiResponse.success("Employee created successfully", EmployeeMapper.toDTO(savedEmployee));
    }

    @Override
    public ApiResponse<List<EmployeeDTO>> createEmployees(List<EmployeeDTO> employeeDTOs) {
        List<EmployeeDTO> createdEmployees = new ArrayList<>();
        List<String> errors = new ArrayList<>();

        // Track emails and phone numbers within the batch to prevent duplicates within the batch
        List<String> batchEmails = new ArrayList<>();
        List<String> batchPhoneNumbers = new ArrayList<>();

        for (int i = 0; i < employeeDTOs.size(); i++) {
            EmployeeDTO employeeDTO = employeeDTOs.get(i);
            int index = i + 1;

            // Validate email uniqueness within batch
            if (batchEmails.contains(employeeDTO.getEmail())) {
                errors.add("Employee at index " + index + ": Duplicate email in batch - " + employeeDTO.getEmail());
                continue;
            }

            // Validate phone number uniqueness within batch
            if (batchPhoneNumbers.contains(employeeDTO.getPhoneNumber())) {
                errors.add("Employee at index " + index + ": Duplicate phone number in batch - " + employeeDTO.getPhoneNumber());
                continue;
            }

            // Validate email uniqueness in database
            if (existsByEmail(employeeDTO.getEmail())) {
                errors.add("Employee at index " + index + ": Email already exists in database - " + employeeDTO.getEmail());
                continue;
            }

            // Validate phone number uniqueness in database
            if (existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
                errors.add("Employee at index " + index + ": Phone number already exists in database - " + employeeDTO.getPhoneNumber());
                continue;
            }

            // Add to batch tracking lists
            batchEmails.add(employeeDTO.getEmail());
            batchPhoneNumbers.add(employeeDTO.getPhoneNumber());

            // Create employee
            Employee employee = EmployeeMapper.toEntity(employeeDTO);
            Employee savedEmployee = employeeRepository.save(employee);
            createdEmployees.add(EmployeeMapper.toDTO(savedEmployee));
        }

        if (!errors.isEmpty()) {
            return ApiResponse.error("Some employees could not be created: " + String.join("; ", errors), createdEmployees);
        }

        return ApiResponse.success("All " + createdEmployees.size() + " employees created successfully", createdEmployees);
    }

    @Override
    public ApiResponse<EmployeeDTO> getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return ApiResponse.success("Employee retrieved successfully", EmployeeMapper.toDTO(employee));
    }

    @Override
    public ApiResponse<EmployeeDTO> getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));
        return ApiResponse.success("Employee retrieved successfully", EmployeeMapper.toDTO(employee));
    }

    @Override
    public ApiResponse<List<EmployeeDTO>> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        List<EmployeeDTO> employeeDTOs = employees.stream()
                .map(EmployeeMapper::toDTO)
                .collect(Collectors.toList());
        return ApiResponse.success("Employees retrieved successfully", employeeDTOs);
    }

    @Override
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        Page<Employee> employees = employeeRepository.findAll(pageable);
        return employees.map(EmployeeMapper::toDTO);
    }

    @Override
    public Page<EmployeeDTO> searchEmployeesByName(String name, Pageable pageable) {
        Page<Employee> employees = employeeRepository.findByFullNameContainingIgnoreCase(name, pageable);
        return employees.map(EmployeeMapper::toDTO);
    }

    @Override
    public ApiResponse<EmployeeDTO> updateEmployee(Long id, EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        if (!existingEmployee.getEmail().equals(employeeDTO.getEmail()) && existsByEmail(employeeDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        if (!existingEmployee.getPhoneNumber().equals(employeeDTO.getPhoneNumber()) && existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
            throw new PhoneNumberAlreadyExistsException("Employee with phone number " + employeeDTO.getPhoneNumber() + " already exists");
        }

        existingEmployee.setFullName(employeeDTO.getFullName());
        existingEmployee.setDepartment(employeeDTO.getDepartment());
        existingEmployee.setManager(employeeDTO.getManager());
        existingEmployee.setJoiningDate(employeeDTO.getJoiningDate());
        existingEmployee.setEmail(employeeDTO.getEmail());
        existingEmployee.setPhoneNumber(employeeDTO.getPhoneNumber());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return ApiResponse.success("Employee updated successfully", EmployeeMapper.toDTO(updatedEmployee));
    }

    @Override
    public ApiResponse<Void> deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
        }
        employeeRepository.deleteById(id);
        return ApiResponse.success("Employee deleted successfully");
    }

    @Override
    public boolean existsByEmail(String email) {
        return employeeRepository.findByEmail(email).isPresent();
    }

    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return employeeRepository.findByPhoneNumber(phoneNumber).isPresent();
    }
}
