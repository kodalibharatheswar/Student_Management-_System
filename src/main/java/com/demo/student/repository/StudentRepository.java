package com.demo.student.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.demo.student.entity.Student;

import java.util.Optional;
import java.util.List;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Custom query methods (optional)
    
    Optional<Student> findByEmail(String email);

    List<Student> findByDepartment(String department);

    List<Student> findByEnrollmentYear(int year);

	Optional<Student> findByUsername(String username);
}
