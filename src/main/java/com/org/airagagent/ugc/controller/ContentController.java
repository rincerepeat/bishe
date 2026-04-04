package com.org.airagagent.ugc.controller;

import com.org.airagagent.ugc.common.ApiResponse;
import com.org.airagagent.ugc.dto.ContentGenerateRequest;
import com.org.airagagent.ugc.dto.CommentRequest;
import com.org.airagagent.ugc.security.RequireAdmin;
import com.org.airagagent.ugc.service.ContentService;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/content")
public class ContentController {

    @Resource
    private ContentService contentService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, List<String>>> uploadFiles(@RequestParam("files") List<MultipartFile> files) {
        List<String> fileIds = contentService.uploadFiles(files);
        return ApiResponse.success(Map.of("fileIds", fileIds));
    }

    @PostMapping("/generate")
    public ApiResponse<?> generateContent(@RequestBody ContentGenerateRequest request) {
        return ApiResponse.success("生成成功", contentService.generateContent(request));
    }

    @GetMapping("/recommend")
    public ApiResponse<?> getRecommendedContent(
            @RequestParam(defaultValue = "all") String category,
            @RequestParam(defaultValue = "recommended") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(contentService.getRecommendedContent(category, sort, page, limit));
    }

    @PostMapping("/like/{id}")
    public ApiResponse<?> likeContent(@PathVariable String id) {
        return ApiResponse.success(contentService.likeContent(id));
    }

    @PostMapping("/unlike/{id}")
    public ApiResponse<?> unlikeContent(@PathVariable String id) {
        return ApiResponse.success(contentService.unlikeContent(id));
    }

    @PostMapping("/comment/{id}")
    public ApiResponse<?> addComment(@PathVariable String id, @RequestBody CommentRequest request) {
        return ApiResponse.success("评论成功", contentService.addComment(id, request.getContent()));
    }

    @RequireAdmin
    @GetMapping("/pending")
    public ApiResponse<?> getPendingContent(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(contentService.getPendingContent(page, limit));
    }

    /** 管理端：按状态筛选全部内容（pending / approved / rejected / all） */
    @RequireAdmin
    @GetMapping("/moderation")
    public ApiResponse<?> getModerationList(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        return ApiResponse.success(contentService.getModerationList(status, page, limit));
    }

    @RequireAdmin
    @PutMapping("/approve/{id}")
    public ApiResponse<?> approveContent(@PathVariable String id) {
        return ApiResponse.success("审核通过", contentService.approveContent(id));
    }

    @RequireAdmin
    @PutMapping("/reject/{id}")
    public ApiResponse<?> rejectContent(@PathVariable String id) {
        return ApiResponse.success("拒绝成功", contentService.rejectContent(id));
    }
}
