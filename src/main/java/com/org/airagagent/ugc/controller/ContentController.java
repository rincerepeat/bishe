package com.org.airagagent.ugc.controller;

import com.org.airagagent.ugc.common.ApiResponse;
import com.org.airagagent.ugc.dto.ContentGenerateRequest;
import com.org.airagagent.ugc.dto.CommentRequest;
import com.org.airagagent.ugc.service.ContentService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/content")
public class ContentController {

    @Resource
    private ContentService contentService;

    @PostMapping("/upload")
    public ApiResponse<Map<String, List<String>>> uploadFiles(@RequestParam List<String> filePaths) {
        List<String> fileIds = contentService.uploadFiles(filePaths);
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

    @GetMapping("/pending")
    public ApiResponse<?> getPendingContent(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(contentService.getPendingContent(page, limit));
    }

    @PutMapping("/approve/{id}")
    public ApiResponse<?> approveContent(@PathVariable String id) {
        return ApiResponse.success("审核通过", contentService.approveContent(id));
    }

    @PutMapping("/reject/{id}")
    public ApiResponse<?> rejectContent(@PathVariable String id) {
        return ApiResponse.success("拒绝成功", contentService.rejectContent(id));
    }
}
