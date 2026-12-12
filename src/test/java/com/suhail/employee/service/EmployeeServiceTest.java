package com.suhail.employee.service;

import com.suhail.employee.entity.Employee;
import com.suhail.employee.exception.DuplicateEmailException;
import com.suhail.employee.exception.EmployeeNotFoundException;
import com.suhail.employee.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createEmployeeReturnsSavedEmployee() {
        Employee employee = employee("Ada", "Lovelace", "ada@example.com");
        when(employeeRepository.findByEmail("ada@example.com")).thenReturn(Optional.empty());
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        Employee result = employeeService.createEmployee(employee);

        assertEquals(1L, result.getId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void createEmployeeWithDuplicateEmailFails() {
        Employee employee = employee("Ada", "Lovelace", "duplicate@example.com");
        Employee existing = employee("Grace", "Hopper", "duplicate@example.com");
        existing.setId(2L);
        when(employeeRepository.findByEmail("duplicate@example.com")).thenReturn(Optional.of(existing));

        assertThrows(DuplicateEmailException.class,
                () -> employeeService.createEmployee(employee));
    }

    @Test
    void getEmployeeByIdReturnsEmployee() {
        Employee employee = employee("Ada", "Lovelace", "ada@example.com");
        employee.setId(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        Employee result = employeeService.getEmployeeById(1L);

        assertEquals("Ada", result.getFirstName());
    }

    @Test
    void getEmployeeByUnknownIdFails() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void getAllEmployeesReturnsList() {
        Employee employee = employee("Ada", "Lovelace", "ada@example.com");
        when(employeeRepository.findAll()).thenReturn(List.of(employee));

        List<Employee> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
    }

    @Test
    void updateEmployeeReturnsUpdatedEmployee() {
        Employee existing = employee("Ada", "Lovelace", "ada@example.com");
        existing.setId(1L);
        Employee changes = employee("Ada", "Byron", "ada@example.com");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(employeeRepository.findByEmail("ada@example.com")).thenReturn(Optional.of(existing));
        when(employeeRepository.save(existing)).thenReturn(existing);

        Employee result = employeeService.updateEmployee(1L, changes);

        assertEquals("Byron", result.getLastName());
        verify(employeeRepository).save(existing);
    }

    @Test
    void deleteEmployeeDeletesExistingEmployee() {
        Employee existing = employee("Ada", "Lovelace", "ada@example.com");
        existing.setId(1L);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(existing));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void deleteUnknownEmployeeFails() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployee(99L));
    }

    private Employee employee(String firstName, String lastName, String email) {
        return new Employee(null, firstName, lastName, email,
                new BigDecimal("75000.00"), LocalDate.of(2025, 1, 15));
    }
}
