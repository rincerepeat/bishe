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
    /** 与 UGC 内容类型偏好关联：image / video / any，见 docs/schema-ugc-pref.sql */
    private String matchContentType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
