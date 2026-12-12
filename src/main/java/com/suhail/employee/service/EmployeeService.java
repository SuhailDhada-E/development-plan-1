package com.suhail.employee.service;

import com.suhail.employee.entity.Employee;
import com.suhail.employee.exception.DuplicateEmailException;
import com.suhail.employee.exception.EmployeeNotFoundException;
import com.suhail.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public Employee createEmployee(Employee employee) {
        employee.setId(null);
        validateUniqueEmail(employee.getEmail(), null);
        return employeeRepository.save(employee);
    }

    public Employee updateEmployee(Long id, Employee employee) {
        Employee existing = getEmployeeById(id);
        validateUniqueEmail(employee.getEmail(), id);

        existing.setFirstName(employee.getFirstName());
        existing.setLastName(employee.getLastName());
        existing.setEmail(employee.getEmail());
        existing.setSalary(employee.getSalary());
        existing.setHireDate(employee.getHireDate());
        return employeeRepository.save(existing);
    }

    public void deleteEmployee(Long id) {
        getEmployeeById(id);
        employeeRepository.deleteById(id);
    }

    private void validateUniqueEmail(String email, Long excludedId) {
        employeeRepository.findByEmail(email).ifPresent(employee -> {
            if (!employee.getId().equals(excludedId)) {
                throw new DuplicateEmailException(email);
            }
        });
    }

    // Common DAO-style aliases kept for straightforward service usage.
    public List<Employee> findAll() {
        return getAllEmployees();
    }

    public Employee findById(Long id) {
        return getEmployeeById(id);
    }

    public Employee save(Employee employee) {
        return createEmployee(employee);
    }

    public void delete(Long id) {
        deleteEmployee(id);
    }
}
