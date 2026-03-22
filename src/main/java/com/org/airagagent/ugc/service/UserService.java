package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.LoginRequest;
import com.org.airagagent.ugc.entity.User;
import com.org.airagagent.ugc.mapper.UserMapper;
import com.org.airagagent.ugc.support.UgcContext;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private UgcContext ugcContext;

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
        User user = userMapper.selectByUsername(request.getUsername());
        if (user == null || !Objects.equals(user.getPassword(), request.getPassword())) {
            return null;
        }
        user.setPassword(null);
        return user;
    }

    public User getCurrentUser() {
        User user = userMapper.selectById(ugcContext.anonymousUserId());
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
