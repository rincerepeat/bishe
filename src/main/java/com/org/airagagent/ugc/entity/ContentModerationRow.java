package com.org.airagagent.ugc.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ContentModerationRow {
    private String id;
    private String type;
    private String title;
    private String description;
    private String url;
    private String author;
    private LocalDate date;
    private Integer likes;
    private String status;
}
