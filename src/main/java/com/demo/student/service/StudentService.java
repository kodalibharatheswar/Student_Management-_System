package com.demo.student.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.demo.student.entity.Student;
import com.demo.student.repository.StudentRepository;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    // Get all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Get student by ID
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    // Create new student
    public Student createStudent(Student student) {
        return studentRepository.save(student);
    }

    // Update existing student
    public Optional<Student> updateStudent(Long id, Student studentDetails) {
        return studentRepository.findById(id).map(student -> {
            student.setFirstName(studentDetails.getFirstName());
            student.setLastName(studentDetails.getLastName());
            student.setEmail(studentDetails.getEmail());
            student.setDepartment(studentDetails.getDepartment());
            student.setEnrollmentYear(studentDetails.getEnrollmentYear());
            return studentRepository.save(student);
        });
    }

    // Delete student
    public void deleteStudent(Long id) {
		/*
		 * return studentRepository.findById(id).map(student -> {
		 * studentRepository.delete(student); return true; }).orElse(false);
		 */
    	studentRepository.deleteById(id);
    }

    // Additional methods (optional)
    public Optional<Student> getStudentByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    public List<Student> getStudentsByEnrollmentYear(int year) {
        return studentRepository.findByEnrollmentYear(year);
    }
}