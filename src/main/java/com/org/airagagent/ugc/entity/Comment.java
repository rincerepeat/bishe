package com.org.airagagent.ugc.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class Comment {
    private String id;
    private String author;
    private String content;
    private String date;
    @JsonIgnore
    private String contentId;
}
