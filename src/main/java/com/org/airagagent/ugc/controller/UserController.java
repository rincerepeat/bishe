package com.org.airagagent.ugc.controller;

import com.org.airagagent.ugc.common.ApiResponse;
import com.org.airagagent.ugc.dto.LoginRequest;
import com.org.airagagent.ugc.dto.UserStatusRequest;
import com.org.airagagent.ugc.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/users")
    public ApiResponse<?> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(userService.getUsers(search, page, limit));
    }

    @PutMapping("/users/status/{id}")
    public ApiResponse<?> updateUserStatus(@PathVariable String id, @RequestBody UserStatusRequest request) {
        return ApiResponse.success("操作成功", userService.updateUserStatus(id, request.getStatus()));
    }

    @PostMapping("/auth/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", userService.login(request));
    }

    @GetMapping("/auth/me")
    public ApiResponse<?> getCurrentUser() {
        return ApiResponse.success("获取成功", userService.getCurrentUser());
    }
}
