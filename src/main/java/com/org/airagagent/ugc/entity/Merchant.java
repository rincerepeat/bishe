package com.org.airagagent.ugc.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Merchant {
    private String id;
    private String name;
    private String description;
    private List<String> services = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
