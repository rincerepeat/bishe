package com.org.airagagent.ugc.entity;

import lombok.Data;

@Data
public class User {
    private String id;
    private String username;
    private String email;
    private String registerDate;
    private String status; // active或disabled
    private String role;
}
