package com.besitosdenuez.heladeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.besitosdenuez.heladeria.entity.Employee;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @Query(value = """
            SELECT EmployeeID
            FROM (
                SELECT EmployeeID
                FROM EMPLOYEE
                WHERE UPPER(JobPosition) LIKE '%MANAGER%'
                   OR UPPER(JobPosition) LIKE '%GERENTE%'
                ORDER BY EmployeeID
            )
            WHERE ROWNUM = 1
            """, nativeQuery = true)
    Long findManagerId();
}
