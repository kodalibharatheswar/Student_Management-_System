package com.demo.student.controller;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.demo.student.entity.Student;
import com.demo.student.repository.StudentRepository;
import com.demo.student.service.StudentService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentRestController  {

    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private StudentService studentService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // GET all students
    @GetMapping("/all")
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // GET student by ID
    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Optional<Student> student = studentRepository.findById(id);
        return student.map(ResponseEntity::ok)
                      .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // POST create a new student
    @PostMapping("/add")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
    	  student.setPassword(passwordEncoder.encode(student.getPassword()));
          Student savedStudent = studentRepository.save(student);
          return ResponseEntity.ok(savedStudent);
    }

    // PUT update existing student
    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student studentDetails) {
        return studentRepository.findById(id).map(student -> {
            student.setFirstName(studentDetails.getFirstName());
            student.setLastName(studentDetails.getLastName());
            student.setEmail(studentDetails.getEmail());
            student.setDepartment(studentDetails.getDepartment());
            student.setEnrollmentYear(studentDetails.getEnrollmentYear());
//            Student updatedStudent = studentRepository.save(student);
            // Optional: update password only if provided (and encrypt it)
            if (studentDetails.getPassword() != null && !studentDetails.getPassword().isEmpty()) {
                student.setPassword(passwordEncoder.encode(studentDetails.getPassword()));
            }

            Student updatedStudent = studentRepository.save(student);
            return ResponseEntity.ok(updatedStudent);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE student by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
       /* return StudentRepository.findById(id).map(student -> {
            studentRepository.delete(student);
            return ResponseEntity.noContent().build();
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }*/
    	studentService.deleteStudent(id);
    	return ResponseEntity.noContent().build();
    }
}
