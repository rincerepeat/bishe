package com.org.airagagent.ugc.controller;

import com.org.airagagent.ugc.common.ApiResponse;
import com.org.airagagent.ugc.dto.LoginRequest;
import com.org.airagagent.ugc.dto.RegisterRequest;
import com.org.airagagent.ugc.dto.UserStatusRequest;
import com.org.airagagent.ugc.entity.User;
import com.org.airagagent.ugc.security.RequireAdmin;
import com.org.airagagent.ugc.security.UgcSessionKeys;
import com.org.airagagent.ugc.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping
public class UserController {

    @Resource
    private UserService userService;

    @RequireAdmin
    @GetMapping("/users")
    public ApiResponse<?> getUsers(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        return ApiResponse.success(userService.getUsers(search, page, limit));
    }

    @RequireAdmin
    @PutMapping("/users/status/{id}")
    public ApiResponse<?> updateUserStatus(@PathVariable String id, @RequestBody UserStatusRequest request) {
        return ApiResponse.success("操作成功", userService.updateUserStatus(id, request.getStatus()));
    }

    @PostMapping("/auth/register")
    public ApiResponse<?> register(@RequestBody RegisterRequest request, HttpSession session) {
        User user = userService.register(request);
        session.setAttribute(UgcSessionKeys.USER_ID, user.getId());
        session.setAttribute(UgcSessionKeys.ROLE, user.getRole() != null ? user.getRole() : "user");
        return ApiResponse.success("注册成功", user);
    }

    @PostMapping("/auth/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request, HttpSession session) {
        User user = userService.login(request);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        session.setAttribute(UgcSessionKeys.USER_ID, user.getId());
        session.setAttribute(UgcSessionKeys.ROLE, user.getRole() != null ? user.getRole() : "user");
        return ApiResponse.success("登录成功", user);
    }

    @PostMapping("/auth/logout")
    public ApiResponse<?> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.success("已退出", null);
    }

    @GetMapping("/auth/me")
    public ApiResponse<?> getCurrentUser(HttpSession session) {
        Object id = session.getAttribute(UgcSessionKeys.USER_ID);
        if (id == null) {
            return ApiResponse.success("未登录", null);
        }
        User user = userService.getUserByIdForMe(id.toString());
        return ApiResponse.success("获取成功", user);
    }
}
