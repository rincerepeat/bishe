package com.org.airagagent.ugc.entity;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ContentFeedRow {
    private String id;
    private String type;
    private String title;
    private String description;
    private String url;
    private String author;
    private LocalDate date;
    private Integer likes;
    private String status;
    /** 数据库 0/1，由 EXISTS(likes) 得到 */
    private Integer liked;
}
