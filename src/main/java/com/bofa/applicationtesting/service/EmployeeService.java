package com.bofa.applicationtesting.service;

import com.bofa.applicationtesting.entity.Employee;
import com.bofa.applicationtesting.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    /**
     * Create/Save a new Employee (POST)
     * @param employee the employee object to save
     * @return the saved employee
     */
    public Employee saveEmployee(Employee employee) {
        return repository.save(employee);
    }

    /**
     * Get all employees (GET)
     * @return list of all employees
     */
    public List<Employee> getAllEmployees() {
        return repository.findAll();
    }

    /**
     * Get employee by ID (GET)
     * @param id the employee ID
     * @return Optional containing the employee if found
     */
    public Optional<Employee> getEmployeeById(Integer id) {
        return repository.findById(id);
    }

    /**
     * Update an existing Employee (PUT)
     * @param id the employee ID to update
     * @param employee the updated employee data
     * @return the updated employee or null if not found
     */
    public Employee updateEmployee(Integer id, Employee employee) {
        Optional<Employee> existingEmployee = repository.findById(id);

        if (existingEmployee.isPresent()) {
            Employee emp = existingEmployee.get();

            if (employee.getName() != null) {
                emp.setName(employee.getName());
            }
            if (employee.getEmail() != null) {
                emp.setEmail(employee.getEmail());
            }
            if (employee.getSalary() > 0) {
                emp.setSalary(employee.getSalary());
            }
            if (employee.getDepartment() != null) {
                emp.setDepartment(employee.getDepartment());
            }

            return repository.save(emp);
        }

        return null;
    }

    /**
     * Delete an employee (DELETE)
     * @param id the employee ID to delete
     * @return true if deletion was successful, false if employee not found
     */
    public boolean deleteEmployee(Integer id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return true;
        }
        return false;
    }
}
