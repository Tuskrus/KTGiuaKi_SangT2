package com.example.demo.controller;

import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.Student;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.StudentRepository;

@Controller
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login"; // Nó sẽ tìm file src/main/resources/templates/login.html
    }

    // CÂU 3: Hiển thị form đăng ký
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("student", new Student());
        return "register"; 
    }

    // CÂU 3: Xử lý lưu sinh viên vào DB
    @PostMapping("/register")
    public String registerStudent(Student student, Model model) {
    // Kiểm tra username đã tồn tại chưa
    if (studentRepository.findByUsername(student.getUsername()).isPresent()) {
        model.addAttribute("error", "Tên đăng nhập đã tồn tại!");
        return "register";
    }

    student.setPassword(passwordEncoder.encode(student.getPassword()));
    roleRepository.findByName("STUDENT").ifPresent(role -> {
        student.setRoles(Set.of(role));
    });
    studentRepository.save(student);
    return "redirect:/home?success";
}
}