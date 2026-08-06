package com.practice.employeemanagement.repository;

import com.practice.employeemanagement.model.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByPhoneNumber(String phoneNumber);
    Page<Employee> findByFullNameContainingIgnoreCase(String fullName, Pageable pageable);
    List<Employee> findBySoftDeletedFalse();
    Page<Employee> findBySoftDeletedFalse(Pageable pageable);
    Page<Employee> findByFullNameContainingIgnoreCaseAndSoftDeletedFalse(String fullName, Pageable pageable);
}
