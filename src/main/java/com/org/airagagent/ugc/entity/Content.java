package com.org.airagagent.ugc.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.ArrayList;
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
    @JsonProperty("isLiked")
    private Boolean liked;
    private List<Comment> comments = new ArrayList<>();
    private List<String> annotations = new ArrayList<>();
    private String status;
}
