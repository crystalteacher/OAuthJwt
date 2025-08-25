package com.example.demo.domain.user;

import lombok.Data;

@Data
public class Role {
    private Long id;
    private String name; // ROLE_USER, ROLE_ADMIN
}