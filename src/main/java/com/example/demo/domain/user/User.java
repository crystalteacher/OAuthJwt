package com.example.demo.domain.user;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class User {
    private Long id;
    private String username;
    private String password;
    private String name;
    private String email;
    private Integer enabled;
    private String provider;
    private String providerId;
    private String profileImage;
    private Date createdAt;
    private Date updatedAt;
    private Integer deleted = 0;

    // roles
    private List<Role> roles;
}
