package com.example.demo.entity;

import lombok.Data;
import jakarta.persistence.*;

@Entity
@Data
public class Role {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long roleId;
    private String name; // ADMIN, STUDENT
}