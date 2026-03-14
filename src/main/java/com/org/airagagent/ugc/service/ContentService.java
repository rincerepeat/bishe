package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.ContentGenerateRequest;
import com.org.airagagent.ugc.entity.Comment;
import com.org.airagagent.ugc.entity.Content;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContentService {
    
    private final Map<String, Content> contents = new HashMap<>();
    
    public ContentService() {
        initSampleContents();
    }
    
    private void initSampleContents() {
        String[] types = {"image", "video"};
        String[] titles = {
            "美丽的日落", "城市夜景", "美食探店", "旅行日记", 
            "日常vlog", "穿搭分享", "宠物日常", "健身记录"
        };
        
        for (int i = 1; i <= 15; i++) {
            Content content = new Content();
            content.setId(String.valueOf(i));
            content.setType(types[i % 2]);
            content.setTitle(titles[i % titles.length]);
            content.setDescription("这是一条精彩的UGC内容，讲述了" + titles[i % titles.length] + "的故事");
            content.setUrl("https://picsum.photos/400/300?random=" + i);
            content.setAuthor("用户" + (i % 10 + 1));
            content.setDate(LocalDateTime.now().minusHours(i).format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            content.setLikes(new Random().nextInt(1000));
            content.setLiked(false);
            content.setComments(new ArrayList<>());
            content.setAnnotations(Arrays.asList("场景1", "场景2", "场景3"));
            content.setStatus(i <= 10 ? "approved" : "pending");
            contents.put(content.getId(), content);
        }
    }
    
    public List<String> uploadFiles(List<String> filePaths) {
        return filePaths.stream()
                .map(path -> UUID.randomUUID().toString())
                .collect(Collectors.toList());
    }
    
    public Content generateContent(ContentGenerateRequest request) {
        Content content = new Content();
        content.setId(UUID.randomUUID().toString());
        content.setType(request.getContentType());
        content.setTitle("自动生成的内容");
        content.setDescription("通过AI自动生成的精彩内容");
        content.setUrl("https://picsum.photos/400/300?random=" + System.currentTimeMillis());
        content.setAuthor("用户");
        content.setDate(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        content.setLikes(0);
        content.setLiked(false);
        content.setComments(new ArrayList<>());
        content.setAnnotations(request.isEnableSceneAnnotation() ? 
                Arrays.asList("场景标注1", "场景标注2", "场景标注3") : new ArrayList<>());
        content.setStatus("pending");
        contents.put(content.getId(), content);
        return content;
    }
    
    public PageResponse<Content> getRecommendedContent(String category, String sort, int page, int limit) {
        List<Content> filteredContents = contents.values().stream()
                .filter(content -> "approved".equals(content.getStatus()))
                .filter(content -> "all".equals(category) || content.getType().equals(category))
                .collect(Collectors.toList());
        
        if ("latest".equals(sort)) {
            filteredContents.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        } else if ("popular".equals(sort)) {
            filteredContents.sort((a, b) -> b.getLikes() - a.getLikes());
        }
        
        int total = filteredContents.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, filteredContents.size());
        
        return new PageResponse<>(
                filteredContents.subList(start, end),
                page,
                limit,
                total
        );
    }
    
    public Content likeContent(String id) {
        Content content = contents.get(id);
        if (content != null) {
            content.setLikes(content.getLikes() + 1);
            content.setLiked(false);
        }
        return content;
    }
    
    public Content unlikeContent(String id) {
        Content content = contents.get(id);
        if (content != null && content.getLiked()) {
            content.setLikes(content.getLikes() - 1);
            content.setLiked(false);
        }
        return content;
    }
    
    public Comment addComment(String id, String contentText) {
        Content content = contents.get(id);
        if (content != null) {
            Comment comment = new Comment();
            comment.setId(UUID.randomUUID().toString());
            comment.setAuthor("用户");
            comment.setContent(contentText);
            comment.setDate(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            content.getComments().add(comment);
            return comment;
        }
        return null;
    }
    
    public PageResponse<Content> getPendingContent(int page, int limit) {
        List<Content> pendingContents = contents.values().stream()
                .filter(content -> "pending".equals(content.getStatus()))
                .collect(Collectors.toList());
        
        int total = pendingContents.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, pendingContents.size());
        
        return new PageResponse<>(
                pendingContents.subList(start, end),
                page,
                limit,
                total
        );
    }
    
    public Content approveContent(String id) {
        Content content = contents.get(id);
        if (content != null) {
            content.setStatus("approved");
        }
        return content;
    }
    
    public Content rejectContent(String id) {
        Content content = contents.get(id);
        if (content != null) {
            content.setStatus("rejected");
        }
        return content;
    }
}
