package com.practice.employeemanagement.service.impl;

import com.practice.employeemanagement.Exception.EmailAlreadyExistsException;
import com.practice.employeemanagement.Exception.PhoneNumberAlreadyExistsException;
import com.practice.employeemanagement.dto.EmployeeDTO;
import com.practice.employeemanagement.mapper.EmployeeMapper;
import com.practice.employeemanagement.model.Employee;
import com.practice.employeemanagement.repository.EmployeeRepository;
import com.practice.employeemanagement.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private static final int REQUIRED_SOFT_DELETE_ATTEMPTS = 3;

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
        if (existsByEmail(employeeDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        if (existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
            throw new PhoneNumberAlreadyExistsException("Employee with phone number " + employeeDTO.getPhoneNumber() + " already exists");
        }

        Employee employee = EmployeeMapper.toEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Override
    public List<EmployeeDTO> createEmployees(List<EmployeeDTO> employeeDTOs) {
        List<EmployeeDTO> createdEmployees = new ArrayList<>();

        // Track emails and phone numbers within the batch to prevent duplicates within the batch
        List<String> batchEmails = new ArrayList<>();
        List<String> batchPhoneNumbers = new ArrayList<>();

        for (EmployeeDTO employeeDTO : employeeDTOs) {
            // Validate email uniqueness within batch
            if (batchEmails.contains(employeeDTO.getEmail())) {
                continue;
            }

            // Validate phone number uniqueness within batch
            if (batchPhoneNumbers.contains(employeeDTO.getPhoneNumber())) {
                continue;
            }

            // Validate email uniqueness in database
            if (existsByEmail(employeeDTO.getEmail())) {
                continue;
            }

            // Validate phone number uniqueness in database
            if (existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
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

        return createdEmployees;
    }

    @Override
    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
        return EmployeeMapper.toDTO(employee);
    }

    @Override
    public EmployeeDTO getEmployeeByEmail(String email) {
        Employee employee = employeeRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Employee not found with email: " + email));
        return EmployeeMapper.toDTO(employee);
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findBySoftDeletedFalse();
        return employees.stream()
                .map(EmployeeMapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<EmployeeDTO> getAllEmployees(Pageable pageable) {
        Page<Employee> employees = employeeRepository.findBySoftDeletedFalse(pageable);
        return employees.map(EmployeeMapper::toDTO);
    }

    @Override
    public Page<EmployeeDTO> searchEmployeesByName(String name, Pageable pageable) {
        Page<Employee> employees = employeeRepository.findByFullNameContainingIgnoreCaseAndSoftDeletedFalse(name, pageable);
        return employees.map(EmployeeMapper::toDTO);
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) throws EmailAlreadyExistsException, PhoneNumberAlreadyExistsException {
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
        return EmployeeMapper.toDTO(updatedEmployee);
    }

    @Override
    public EmployeeDTO softDeleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        if (Boolean.TRUE.equals(employee.getSoftDeleted())) {
            return EmployeeMapper.toDTO(employee);
        }

        int attempts = employee.getSoftDeleteAttempts() == null ? 1 : employee.getSoftDeleteAttempts() + 1;
        employee.setSoftDeleteAttempts(attempts);

        if (attempts >= REQUIRED_SOFT_DELETE_ATTEMPTS) {
            employee.setSoftDeleted(true);
            employee.setSoftDeletedAt(LocalDateTime.now());
        }

        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Override
    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        if (!Boolean.TRUE.equals(employee.getSoftDeleted())) {
            throw new IllegalStateException("Employee must be soft deleted before permanent deletion");
        }
        employeeRepository.deleteById(id);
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
