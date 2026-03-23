package com.example.demo.entity;

import lombok.Data;
import jakarta.persistence.*;
import java.util.Set;
import java.util.HashSet;

@Entity
@Data // Của Lombok để tự tạo getter/setter
public class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId;
    private String username;
    private String password;
    private String email;

    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinTable(name = "student_role",
    joinColumns = @JoinColumn(name = "student_id"),
    inverseJoinColumns = @JoinColumn(name = "role_id"))
private Set<Role> roles = new HashSet<>();
}