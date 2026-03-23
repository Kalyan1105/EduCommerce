package com.educommerce.studentservice.service;

import com.educommerce.studentservice.dto.*;
import com.educommerce.studentservice.entity.Student;
import com.educommerce.studentservice.repository.StudentRepository;
import com.educommerce.studentservice.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;


    public AuthResponseDTO register(RegisterRequestDTO requestDTO) {

        if (studentRepository.existsByEmail(requestDTO.getEmail())) {
            throw new RuntimeException("Email already registered: " + requestDTO.getEmail());
        }


        Student student = new Student();
        student.setName(requestDTO.getName());
        student.setEmail(requestDTO.getEmail());

        student.setPassword(passwordEncoder.encode(requestDTO.getPassword()));
        student.setDepartment(requestDTO.getDepartment());
        student.setSemester(requestDTO.getSemester());

        studentRepository.save(student);


        String token = jwtUtil.generateToken(student.getEmail());

        return new AuthResponseDTO(token, student.getEmail(), student.getName(), "Registration successful");
    }


    public AuthResponseDTO login(LoginRequestDTO requestDTO) {

        Student student = studentRepository.findByEmail(requestDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("Student not found with email: " + requestDTO.getEmail()));


        if (!passwordEncoder.matches(requestDTO.getPassword(), student.getPassword())) {
            throw new RuntimeException("Invalid password");
        }


        String token = jwtUtil.generateToken(student.getEmail());

        return new AuthResponseDTO(token, student.getEmail(), student.getName(), "Login successful");
    }

}
