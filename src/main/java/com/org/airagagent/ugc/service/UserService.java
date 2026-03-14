package com.org.airagagent.ugc.service;

import com.org.airagagent.ugc.common.PageResponse;
import com.org.airagagent.ugc.dto.LoginRequest;
import com.org.airagagent.ugc.entity.User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    private final Map<String, User> users = new HashMap<>();
    
    public UserService() {
        initSampleUsers();
    }
    
    private void initSampleUsers() {
        for (int i = 1; i <= 10; i++) {
            User user = new User();
            user.setId(String.valueOf(i));
            user.setUsername("用户" + i);
            user.setEmail("user" + i + "@example.com");
            user.setRegisterDate(LocalDateTime.now().minusDays(i).format(DateTimeFormatter.ISO_LOCAL_DATE));
            user.setStatus(i <= 8 ? "active" : "disabled");
            user.setRole(i == 1 ? "admin" : "user");
            users.put(user.getId(), user);
        }
    }
    
    public PageResponse<User> getUsers(String search, int page, int limit) {
        List<User> filteredUsers = users.values().stream()
                .filter(user -> search == null || search.isEmpty() || 
                        user.getUsername().toLowerCase().contains(search.toLowerCase()))
                .collect(Collectors.toList());
        
        int total = filteredUsers.size();
        int start = (page - 1) * limit;
        int end = Math.min(start + limit, filteredUsers.size());
        
        return new PageResponse<>(
                filteredUsers.subList(start, end),
                page,
                limit,
                total
        );
    }
    
    public User updateUserStatus(String id, String status) {
        User user = users.get(id);
        if (user != null) {
            user.setStatus(status);
        }
        return user;
    }
    
    public User login(LoginRequest request) {
        return users.values().stream()
                .filter(user -> user.getUsername().equals(request.getUsername()))
                .findFirst()
                .orElse(null);
    }
    
    public User getCurrentUser() {
        return users.get("1");
    }
}
