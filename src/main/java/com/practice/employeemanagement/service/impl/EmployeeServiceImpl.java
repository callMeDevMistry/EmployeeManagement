package com.practice.employeemanagement.service.impl;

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

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        if (existsByEmail(employeeDTO.getEmail())) {
            throw new RuntimeException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        if (existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
            throw new RuntimeException("Employee with phone number " + employeeDTO.getPhoneNumber() + " already exists");
        }

        Employee employee = EmployeeMapper.toEntity(employeeDTO);
        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeMapper.toDTO(savedEmployee);
    }

    @Override
    public List<EmployeeDTO> createEmployeesBulk(List<EmployeeDTO> employeeDTOs) {
        List<EmployeeDTO> response = new ArrayList<>();
        for(EmployeeDTO employeeDTO : employeeDTOs) {
            response.add(createEmployee(employeeDTO));
        }
        return response;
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
        List<Employee> employees = employeeRepository.findAll();
        return employees.stream()
                .map(EmployeeMapper::toDTO)
                .collect(Collectors.toList());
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
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));

        if (!existingEmployee.getEmail().equals(employeeDTO.getEmail()) && existsByEmail(employeeDTO.getEmail())) {
            throw new RuntimeException("Employee with email " + employeeDTO.getEmail() + " already exists");
        }
        if (!existingEmployee.getPhoneNumber().equals(employeeDTO.getPhoneNumber()) && existsByPhoneNumber(employeeDTO.getPhoneNumber())) {
            throw new RuntimeException("Employee with phone number " + employeeDTO.getPhoneNumber() + " already exists");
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
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new RuntimeException("Employee not found with id: " + id);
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

