package com.demo.student.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;


import com.demo.student.entity.Student;
import com.demo.student.repository.StudentRepository;
import com.demo.student.util.JwtUtil;

@Controller
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserDetailsService userDetailsService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }
    
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
   
    
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    
    @PostMapping("/authenticate")
    public String authenticate(@RequestParam String username, 
                              @RequestParam String password,
                              HttpServletResponse response,
                              Model model) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
            );
            
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);
            String token = jwtUtil.generateToken(userDetails);
            
            // Set JWT token in cookie
            Cookie jwtCookie = new Cookie("jwt", token);
            jwtCookie.setHttpOnly(true);
            jwtCookie.setSecure(false); // Set to true in production with HTTPS
            jwtCookie.setPath("/");
            jwtCookie.setMaxAge(5 * 60 * 60); // 5 hours
            response.addCookie(jwtCookie);
            
            return "redirect:/dashboard"; // Change this to your main page after login
            
        } catch (BadCredentialsException e) {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }
    
    @PostMapping("/logout")
    public String logout(HttpServletResponse response) {
        Cookie jwtCookie = new Cookie("jwt", null);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(false);
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(0);
        response.addCookie(jwtCookie);
        
        return "redirect:/login";
    }
    
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("student", new Student()); // Use Student instead of User
        return "register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute Student student,BindingResult result, Model model) {
		/*
		 * try {
		 * 
		 * // Check if username already exists if
		 * (studentRepository.findByUsername(student.getUsername()).isPresent()) {
		 * model.addAttribute("error", "Username already exists"); return "register"; }
		 * 
		 * // Encode password and save
		 * student.setPassword(passwordEncoder.encode(student.getPassword()));
		 * studentRepository.save(student);
		 * 
		 * model.addAttribute("success", "Registration successful! Please login.");
		 * return "login";
		 * 
		 * } catch (Exception e) { model.addAttribute("error",
		 * "Registration failed. Please try again."); return "register"; }
		 */
    	
    	 // 1. Handle validation errors first (like missing or invalid fields)
        if (result.hasErrors()) {
        	 System.out.println("Validation Errors: " + result.getAllErrors());
            return "register"; // return to form with validation messages
        }

        // 2. Check if username already exists AFTER validation passes
        if (studentRepository.findByUsername(student.getUsername()).isPresent()) {
            model.addAttribute("error", "Username already exists");
            return "register";
        }

        // 3. Encrypt password and save student
        student.setPassword(passwordEncoder.encode(student.getPassword()));
        studentRepository.save(student);

        model.addAttribute("success", "Registration successful! Please login.");
        return "login";
    }
}

  
    
 
