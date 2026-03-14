package com.org.airagagent.ugc.entity;

import lombok.Data;
import java.util.List;

@Data
public class Content {
    private String id;
    private String type;
    private String title;
    private String description;
    private String url;
    private String author;
    private String date;
    private int likes;
    private Boolean liked;
    private List<Comment> comments;
    private List<String> annotations;
    private String status;
}
