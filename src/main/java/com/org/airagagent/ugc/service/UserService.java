package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.LoginRequest;
import com.org.airagagent.ugc.dto.RegisterRequest;
import com.org.airagagent.ugc.entity.User;
import com.org.airagagent.ugc.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Pattern EMAIL_LOOSE =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    @Resource
    private UserMapper userMapper;

    public PageResponse<User> getUsers(String search, int page, int limit) {
        int p = Math.max(page, 1);
        int offset = (p - 1) * limit;
        String q = search == null || search.isBlank() ? null : search.trim();
        int total = userMapper.countByUsernameLike(q);
        var list = userMapper.selectPage(q, offset, limit);
        return new PageResponse<>(list, page, limit, total);
    }

    @Transactional
    public User updateUserStatus(String id, String status) {
        if (userMapper.updateStatus(id, status) > 0) {
            return userMapper.selectById(id);
        }
        return null;
    }

    public User login(LoginRequest request) {
        User user = userMapper.selectByUsername(trim(request.getUsername()));
        if (user == null || !Objects.equals(user.getPassword(), request.getPassword())) {
            return null;
        }
        if (!"active".equals(user.getStatus())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "账号已禁用，无法登录");
        }
        user.setPassword(null);
        return user;
    }

    @Transactional
    public User register(RegisterRequest request) {
        String username = trim(request.getUsername());
        String password = request.getPassword();
        String email = normalizeEmail(request.getEmail());
        if (username.length() < 2 || username.length() > 32) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名为 2～32 个字符");
        }
        if (password == null || password.length() < 4 || password.length() > 64) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码长度为 4～64 位");
        }
        if (email.isEmpty() || email.length() > 128 || !EMAIL_LOOSE.matcher(email).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请填写有效邮箱");
        }
        if (userMapper.selectByUsername(username) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名已被占用");
        }
        if (userMapper.selectByEmail(email) != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "该邮箱已注册");
        }
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setRegisterDate(LocalDate.now());
        user.setStatus("active");
        user.setRole("user");
        userMapper.insert(user);
        User created = userMapper.selectById(user.getId());
        if (created != null) {
            created.setPassword(null);
        }
        return created;
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }

    private static String normalizeEmail(String email) {
        return trim(email).toLowerCase();
    }

    /** 供 /auth/me 使用：仅返回已登录 Session 对应的用户，不回落匿名用户 */
    public User getUserByIdForMe(String userId) {
        if (userId == null || userId.isBlank()) {
            return null;
        }
        User user = userMapper.selectById(userId.trim());
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
