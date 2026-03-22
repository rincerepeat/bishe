package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.ContentGenerateRequest;
import com.org.airagagent.ugc.entity.AnnotationRow;
import com.org.airagagent.ugc.entity.Comment;
import com.org.airagagent.ugc.entity.Content;
import com.org.airagagent.ugc.entity.ContentFeedRow;
import com.org.airagagent.ugc.entity.ContentModerationRow;
import com.org.airagagent.ugc.entity.User;
import com.org.airagagent.ugc.mapper.AnnotationMapper;
import com.org.airagagent.ugc.mapper.CommentMapper;
import com.org.airagagent.ugc.mapper.ContentMapper;
import com.org.airagagent.ugc.mapper.FileMapper;
import com.org.airagagent.ugc.mapper.LikeMapper;
import com.org.airagagent.ugc.mapper.UserMapper;
import com.org.airagagent.ugc.support.UgcContext;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ContentService {

    @Resource
    private ContentMapper contentMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private LikeMapper likeMapper;
    @Resource
    private AnnotationMapper annotationMapper;
    @Resource
    private FileMapper fileMapper;
    @Resource
    private UgcContext ugcContext;
    @Resource
    private UserMapper userMapper;

    @Transactional
    public List<String> uploadFiles(List<String> filePaths) {
        String userId = ugcContext.anonymousUserId();
        List<String> ids = new ArrayList<>();
        for (String path : filePaths) {
            String id = UUID.randomUUID().toString();
            String name = path;
            int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
            if (slash >= 0 && slash < path.length() - 1) {
                name = path.substring(slash + 1);
            }
            fileMapper.insert(id, userId, name, path, "application/octet-stream", 0L);
            ids.add(id);
        }
        return ids;
    }

    @Transactional
    public Content generateContent(ContentGenerateRequest request) {
        String userId = ugcContext.anonymousUserId();
        String contentId = UUID.randomUUID().toString();
        String url = "https://picsum.photos/400/300?random=" + System.currentTimeMillis();
        if (request.getFileIds() != null && !request.getFileIds().isEmpty()) {
            List<String> paths = fileMapper.selectPathsByIds(request.getFileIds());
            if (!paths.isEmpty()) {
                url = paths.getFirst();
            }
        }
        LocalDate today = LocalDate.now();
        contentMapper.insert(
                contentId,
                request.getContentType(),
                "自动生成的内容",
                "通过AI自动生成的精彩内容",
                url,
                userId,
                today,
                0,
                "pending"
        );
        if (request.isEnableSceneAnnotation()) {
            annotationMapper.insert(UUID.randomUUID().toString(), contentId, "场景标注1");
            annotationMapper.insert(UUID.randomUUID().toString(), contentId, "场景标注2");
            annotationMapper.insert(UUID.randomUUID().toString(), contentId, "场景标注3");
        }
        ContentFeedRow row = contentMapper.selectByIdForViewer(contentId, userId);
        return toContent(row, List.of(), loadAnnotationsForOne(contentId));
    }

    public PageResponse<Content> getRecommendedContent(String category, String sort, int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        String userId = ugcContext.anonymousUserId();
        int total = contentMapper.countFeed(category == null ? "all" : category);
        List<ContentFeedRow> rows = contentMapper.selectFeed(
                category == null ? "all" : category,
                sort == null ? "recommended" : sort,
                userId,
                offset,
                limit
        );
        List<String> ids = rows.stream().map(ContentFeedRow::getId).toList();
        Map<String, List<Comment>> commentsBy = loadCommentsByContentIds(ids);
        Map<String, List<String>> annBy = loadAnnotationsByContentIds(ids);
        List<Content> list = rows.stream()
                .map(r -> toContent(r, commentsBy.getOrDefault(r.getId(), List.of()), annBy.getOrDefault(r.getId(), List.of())))
                .collect(Collectors.toList());
        return new PageResponse<>(list, page, limit, total);
    }

    @Transactional
    public Content likeContent(String id) {
        String userId = ugcContext.anonymousUserId();
        if (likeMapper.exists(id, userId) > 0) {
            return reloadContent(id, userId);
        }
        likeMapper.insert(UUID.randomUUID().toString(), id, userId);
        contentMapper.incrementLikes(id);
        return reloadContent(id, userId);
    }

    @Transactional
    public Content unlikeContent(String id) {
        String userId = ugcContext.anonymousUserId();
        if (likeMapper.exists(id, userId) == 0) {
            return reloadContent(id, userId);
        }
        likeMapper.delete(id, userId);
        contentMapper.decrementLikes(id);
        return reloadContent(id, userId);
    }

    @Transactional
    public Comment addComment(String id, String contentText) {
        String userId = ugcContext.anonymousUserId();
        String commentId = UUID.randomUUID().toString();
        commentMapper.insert(commentId, id, userId, contentText, LocalDate.now());
        Comment c = new Comment();
        c.setId(commentId);
        c.setAuthor(resolveUsername(userId));
        c.setContent(contentText);
        c.setDate(LocalDate.now().toString());
        return c;
    }

    public PageResponse<Content> getPendingContent(int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        int total = contentMapper.countAll();
        List<ContentModerationRow> rows = contentMapper.selectForModeration(offset, limit);
        List<Content> list = rows.stream().map(this::fromModerationRow).collect(Collectors.toList());
        return new PageResponse<>(list, page, limit, total);
    }

    @Transactional
    public Content approveContent(String id) {
        contentMapper.updateStatus(id, "approved");
        return reloadContent(id, ugcContext.anonymousUserId());
    }

    @Transactional
    public Content rejectContent(String id) {
        contentMapper.updateStatus(id, "rejected");
        return reloadContent(id, ugcContext.anonymousUserId());
    }

    private String resolveUsername(String userId) {
        User u = userMapper.selectById(userId);
        return u != null ? u.getUsername() : userId;
    }

    private Content reloadContent(String id, String userId) {
        ContentFeedRow row = contentMapper.selectByIdForViewer(id, userId);
        if (row == null) {
            return null;
        }
        List<String> ids = List.of(id);
        Map<String, List<Comment>> cb = loadCommentsByContentIds(ids);
        Map<String, List<String>> ab = loadAnnotationsByContentIds(ids);
        return toContent(row, cb.getOrDefault(id, List.of()), ab.getOrDefault(id, List.of()));
    }

    private Map<String, List<Comment>> loadCommentsByContentIds(List<String> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<Comment> all = commentMapper.selectByContentIds(ids);
        Map<String, List<Comment>> map = new HashMap<>();
        for (Comment c : all) {
            String cid = c.getContentId();
            c.setContentId(null);
            map.computeIfAbsent(cid, k -> new ArrayList<>()).add(c);
        }
        return map;
    }

    private Map<String, List<String>> loadAnnotationsByContentIds(List<String> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<AnnotationRow> rows = annotationMapper.selectByContentIds(ids);
        Map<String, List<String>> map = new HashMap<>();
        for (AnnotationRow r : rows) {
            map.computeIfAbsent(r.getContentId(), k -> new ArrayList<>()).add(r.getAnnotation());
        }
        return map;
    }

    private List<String> loadAnnotationsForOne(String contentId) {
        return annotationMapper.selectByContentIds(List.of(contentId)).stream()
                .map(AnnotationRow::getAnnotation)
                .collect(Collectors.toList());
    }

    private Content toContent(ContentFeedRow row, List<Comment> comments, List<String> annotations) {
        Content c = new Content();
        c.setId(row.getId());
        c.setType(row.getType());
        c.setTitle(row.getTitle());
        c.setDescription(row.getDescription());
        c.setUrl(row.getUrl());
        c.setAuthor(row.getAuthor());
        c.setDate(row.getDate() != null ? row.getDate().toString() : "");
        c.setLikes(row.getLikes() != null ? row.getLikes() : 0);
        c.setLiked(row.getLiked() != null && row.getLiked() > 0);
        c.setComments(new ArrayList<>(comments));
        c.setAnnotations(new ArrayList<>(annotations));
        c.setStatus(row.getStatus());
        return c;
    }

    private Content fromModerationRow(ContentModerationRow row) {
        Content c = new Content();
        c.setId(row.getId());
        c.setType(row.getType());
        c.setTitle(row.getTitle());
        c.setDescription(row.getDescription());
        c.setUrl(row.getUrl());
        c.setAuthor(row.getAuthor());
        c.setDate(row.getDate() != null ? row.getDate().toString() : "");
        c.setLikes(row.getLikes() != null ? row.getLikes() : 0);
        c.setLiked(false);
        c.setComments(new ArrayList<>());
        c.setAnnotations(new ArrayList<>());
        c.setStatus(row.getStatus());
        return c;
    }
}
