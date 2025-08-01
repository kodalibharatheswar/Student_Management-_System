
package com.demo.student.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.demo.student.entity.Student;
import com.demo.student.repository.StudentRepository;

import java.util.Collection;
import java.util.Collections;

@Service
public class StudentUserDetailsService implements UserDetailsService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Student student = studentRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));
        
        return new org.springframework.security.core.userdetails.User(
        		student.getUsername(), // Assuming you have username field
        		student.getPassword(), // Assuming you have password field
            getAuthorities(student)
        );
    }
    
    private Collection<? extends GrantedAuthority> getAuthorities(Student student) {
        // You can customize this based on your Employee entity structure
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_Student"));
        
        // If you have a role field in Student entity, use:
        // return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + student.getRole()));
    }
}