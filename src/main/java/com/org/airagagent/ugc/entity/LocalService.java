package com.org.airagagent.ugc.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class LocalService {
    private String id;
    private String name;
    private String description;
    private String image;
    private String price;
    private BigDecimal rating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
