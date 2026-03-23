package com.example.demo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Course;

// Định nghĩa Interface
public interface CourseRepository extends JpaRepository<Course, Long> {
    
    // Tìm kiếm khóa học theo tên có phân trang (Câu 8)
    Page<Course> findByNameContainingIgnoreCase(String name, Pageable pageable);
}