package com.example.demo.controller;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Course;
import com.example.demo.entity.Enrollment;
import com.example.demo.entity.Student;
import com.example.demo.repository.CourseRepository;
import com.example.demo.repository.EnrollmentRepository;
import com.example.demo.repository.StudentRepository;

@Controller
public class CourseController { 

    @Autowired
    private CourseRepository courseRepository; 

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/home")
    public String homePage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String keyword, 
            Model model) {
        
        Pageable pageable = PageRequest.of(page, 5);
        Page<Course> coursePage;

        if (keyword != null && !keyword.isEmpty()) {
            coursePage = courseRepository.findByNameContainingIgnoreCase(keyword, pageable);
        } else {
            coursePage = courseRepository.findAll(pageable);
        }

        model.addAttribute("courses", coursePage.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", coursePage.getTotalPages());
        
        return "home";
    }

    @GetMapping("/enroll/{id}")
    public String enrollCourse(@PathVariable("id") Long courseId, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        Course course = courseRepository.findById(courseId).orElse(null);
        Student student = studentRepository.findByUsername(principal.getName()).orElse(null);

        if (course != null && student != null) {
            Enrollment enrollment = new Enrollment();
            enrollment.setCourse(course);
            enrollment.setStudent(student);
            enrollment.setEnrollDate(LocalDate.now());
            enrollmentRepository.save(enrollment);
        }
        
        return "redirect:/my-courses";
    }

    @GetMapping("/my-courses")
    public String showMyCourses(Model model, Principal principal) {
        if (principal == null) return "redirect:/login";

        Student student = studentRepository.findByUsername(principal.getName()).orElse(null);
        if (student != null) {
            List<Enrollment> enrollments = enrollmentRepository.findByStudentStudentId(student.getStudentId());
            model.addAttribute("enrollments", enrollments);
        }
        return "my_courses";
    }

    // --- HỦY ĐĂNG KÝ HỌC PHẦN ---
    @GetMapping("/unenroll/{id}")
    public String unenrollCourse(@PathVariable("id") Long enrollmentId, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        enrollmentRepository.findById(enrollmentId).ifPresent(enrollment -> {
            if (enrollment.getStudent().getUsername().equals(principal.getName())) {
                enrollmentRepository.delete(enrollment);
            }
        });

        return "redirect:/my-courses";
    }
}