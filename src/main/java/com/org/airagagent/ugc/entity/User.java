package com.org.airagagent.ugc.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class User {
    private String id;
    private String username;
    private String email;
    @JsonIgnore
    private String password;
    private LocalDate registerDate;
    private String status;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
