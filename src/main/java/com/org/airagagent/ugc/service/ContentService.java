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
import com.org.airagagent.ugc.storage.AliyunOssStorageService;
import com.org.airagagent.ugc.support.UgcContext;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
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
    @Resource
    private AliyunOssStorageService aliyunOssStorageService;

    /** 为 true 时生成内容直接为已审核，便于毕设演示；正式环境建议 false */
    @Value("${ugc.auto-approve-generated:false}")
    private boolean autoApproveGenerated;

    @Transactional
    public List<String> uploadFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择要上传的文件");
        }
        String userId = ugcContext.currentUserId();
        List<String> ids = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                continue;
            }
            String id = UUID.randomUUID().toString();
            String filename = file.getOriginalFilename() != null ? file.getOriginalFilename() : "unknown";
            String url;
            try {
                url = aliyunOssStorageService.upload(file, userId);
            } catch (IOException e) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "上传到 OSS 失败，请稍后重试", e);
            }
            String type = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
            fileMapper.insert(id, userId, filename, url, type, file.getSize());
            ids.add(id);
        }
        if (ids.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "没有有效的文件");
        }
        return ids;
    }

    @Transactional
    public Content generateContent(ContentGenerateRequest request) {
        String userId = ugcContext.currentUserId();
        String contentId = UUID.randomUUID().toString();
        String url = "https://picsum.photos/400/300?random=" + System.currentTimeMillis();
        if (request.getFileIds() != null && !request.getFileIds().isEmpty()) {
            List<String> paths = fileMapper.selectPathsByIds(request.getFileIds());
            if (!paths.isEmpty()) {
                url = paths.getFirst();
            }
        }
        LocalDate today = LocalDate.now();
        String type = request.getContentType() == null ? "image" : request.getContentType();
        String title = buildGeneratedTitle(type);
        String description = buildGeneratedDescription(type, request.getEditStyle(), request.isEnableSceneAnnotation());
        String initialStatus = autoApproveGenerated ? "approved" : "pending";
        contentMapper.insert(
                contentId,
                type,
                title,
                description,
                url,
                userId,
                today,
                0,
                initialStatus
        );
        if (request.isEnableSceneAnnotation()) {
            for (String line : buildSceneAnnotations(type, request.getEditStyle())) {
                annotationMapper.insert(UUID.randomUUID().toString(), contentId, line);
            }
        }
        ContentFeedRow row = contentMapper.selectByIdForViewer(contentId, userId);
        return toContent(row, List.of(), loadAnnotationsForOne(contentId));
    }

    public PageResponse<Content> getRecommendedContent(String category, String sort, int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        String userId = ugcContext.currentUserId();
        int total = contentMapper.countFeed(category == null ? "all" : category);
        String sortKey = sort == null ? "recommended" : sort;
        String preferredType = null;
        if (!"latest".equals(sortKey) && !"popular".equals(sortKey)) {
            preferredType = likeMapper.selectDominantLikedContentType(userId);
        }
        List<ContentFeedRow> rows = contentMapper.selectFeed(
                category == null ? "all" : category,
                sortKey,
                userId,
                preferredType,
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
        String userId = ugcContext.currentUserId();
        if (likeMapper.exists(id, userId) > 0) {
            return reloadContent(id, userId);
        }
        likeMapper.insert(UUID.randomUUID().toString(), id, userId);
        contentMapper.incrementLikes(id);
        return reloadContent(id, userId);
    }

    @Transactional
    public Content unlikeContent(String id) {
        String userId = ugcContext.currentUserId();
        if (likeMapper.exists(id, userId) == 0) {
            return reloadContent(id, userId);
        }
        likeMapper.delete(id, userId);
        contentMapper.decrementLikes(id);
        return reloadContent(id, userId);
    }

    @Transactional
    public Comment addComment(String id, String contentText) {
        String userId = ugcContext.currentUserId();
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
        return getModerationList("pending", page, limit);
    }

    public PageResponse<Content> getModerationList(String status, int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        String st = status == null || status.isBlank() ? "all" : status.trim();
        int total = contentMapper.countModeration(st);
        List<ContentModerationRow> rows = contentMapper.selectModerationList(st, offset, limit);
        List<Content> list = rows.stream().map(this::fromModerationRow).collect(Collectors.toList());
        return new PageResponse<>(list, page, limit, total);
    }

    private static String buildGeneratedTitle(String contentType) {
        return "video".equalsIgnoreCase(contentType) ? "沉浸式短视频作品" : "沉浸式图文作品";
    }

    private static String buildGeneratedDescription(String contentType, String editStyle, boolean sceneOn) {
        String styleLabel = switch (editStyle == null ? "" : editStyle) {
            case "vlog" -> "Vlog 风格";
            case "dynamic" -> "动感节奏";
            case "cinematic" -> "电影感";
            default -> "电影感";
        };
        String base = "video".equalsIgnoreCase(contentType)
                ? "基于上传素材完成短视频剪辑与氛围包装，突出场景代入与节奏变化。"
                : "基于上传素材完成图文排版与视觉强化，突出场景氛围与信息层次。";
        String tail = sceneOn ? " 已启用场景化信息标注，便于浏览时理解画面要点。" : "";
        return "剪辑风格：" + styleLabel + "。" + base + tail;
    }

    private static String[] buildSceneAnnotations(String contentType, String editStyle) {
        boolean video = "video".equalsIgnoreCase(contentType);
        String s = editStyle == null ? "" : editStyle;
        if (video) {
            return new String[]{
                    "场景节奏：" + ("dynamic".equals(s) ? "快切+鼓点强化" : "舒缓转场+情绪铺垫"),
                    "画面重点：主体与环境光比已优化",
                    "互动引导：适合本地生活打卡与分享"
            };
        }
        return new String[]{
                "构图层次：前景/中景信息分区呈现",
                "色彩氛围：" + ("vlog".equals(s) ? "自然清新" : "统一主色+轻微胶片感"),
                "信息标注：关键元素已做场景化说明"
        };
    }

    @Transactional
    public Content approveContent(String id) {
        contentMapper.updateStatus(id, "approved");
        return reloadContent(id, ugcContext.currentUserId());
    }

    @Transactional
    public Content rejectContent(String id) {
        contentMapper.updateStatus(id, "rejected");
        return reloadContent(id, ugcContext.currentUserId());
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
