package com.demo.student.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder; // Add this
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.demo.student.entity.Student;
import com.demo.student.repository.StudentRepository;
import com.demo.student.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private StudentService studentService;

    @Autowired
    private PasswordEncoder passwordEncoder; // Add this

    // Display all students
    @GetMapping("/list")
    public String listStudents(Model model) {
        List<Student> students = studentRepository.findAll();
        model.addAttribute("students", students);
        return "students/list";
    }

    // Show form to add a new student
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("student", new Student());
        return "students/add";
    }

    // Save a new student with encrypted password
    @PostMapping("/save")
    public String saveStudent(@Valid @ModelAttribute("student") Student student,BindingResult result, Model model) {
		/*
		 * try { // Check if username already exists if
		 * (studentRepository.findByUsername(student.getUsername()).isPresent()) {
		 * model.addAttribute("error", "Username already exists"); return
		 * "students/add"; }
		 * 
		 * // Encrypt the password
		 * student.setPassword(passwordEncoder.encode(student.getPassword()));
		 * 
		 * // Save to DB studentRepository.save(student); return
		 * "redirect:/students/list"; } catch (Exception e) {
		 * model.addAttribute("error", "Error saving student."); return "students/add";
		 * }
		 */
    	if (result.hasErrors()) {
            return "students/add";
        }

        if (studentRepository.findByUsername(student.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists");
            return "students/add";
        }

        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentRepository.save(student);
        return "redirect:/students/list";
    }

    // Show form to update an existing student
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Optional<Student> studentOpt = studentRepository.findById(id);
        if (studentOpt.isPresent()) {
            model.addAttribute("student", studentOpt.get());
            return "students/edit";
        } else {
            return "redirect:/students/list";
        }
    }

    // Update student (without modifying password)
    @PostMapping("/update/{id}")
    public String updateStudent(@PathVariable("id") Long id, @ModelAttribute("student") Student studentDetails) {
        Optional<Student> optionalStudent = studentRepository.findById(id);
        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();
            student.setFirstName(studentDetails.getFirstName());
            student.setLastName(studentDetails.getLastName());
            student.setEmail(studentDetails.getEmail());
            student.setDepartment(studentDetails.getDepartment());
            student.setEnrollmentYear(studentDetails.getEnrollmentYear());

            // Don't update password here unless you have a mechanism to change it securely
            studentRepository.save(student);
        }
        return "redirect:/students/list";
    }

    // Delete student
    @GetMapping("/delete/{id}")
    public String deleteStudent(@PathVariable("id") Long id) {
        studentService.deleteStudent(id);
        return "redirect:/students/list";
    }
}
