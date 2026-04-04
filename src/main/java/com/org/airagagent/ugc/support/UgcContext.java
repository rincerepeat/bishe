package com.org.airagagent.ugc.support;

import com.org.airagagent.ugc.mapper.UserMapper;
import com.org.airagagent.ugc.security.UgcSessionKeys;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前请求用户：优先 HttpSession（登录后），否则匿名用户（可配置 ugc.anonymous-user-id，否则取 users 表最早一条）。
 */
@Component
public class UgcContext {

    @Value("${ugc.anonymous-user-id:}")
    private String configuredAnonymousUserId;

    @Resource
    private UserMapper userMapper;

    private volatile String cachedAnonymousUserId;

    /** 已登录用 Session 中的用户 id，否则走匿名逻辑 */
    public String currentUserId() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpSession session = attrs.getRequest().getSession(false);
                if (session != null) {
                    Object id = session.getAttribute(UgcSessionKeys.USER_ID);
                    if (id instanceof String s && !s.isBlank()) {
                        return s;
                    }
                }
            }
        } catch (Exception ignored) {
            // 非 Web 线程（如定时任务）回落匿名
        }
        return anonymousUserId();
    }

    public String anonymousUserId() {
        if (configuredAnonymousUserId != null && !configuredAnonymousUserId.isBlank()) {
            return configuredAnonymousUserId.trim();
        }
        if (cachedAnonymousUserId == null) {
            synchronized (this) {
                if (cachedAnonymousUserId == null) {
                    String id = userMapper.selectFirstUserId();
                    if (id == null) {
                        throw new IllegalStateException("users 表为空，无法执行需要 user_id 的操作");
                    }
                    cachedAnonymousUserId = id;
                }
            }
        }
        return cachedAnonymousUserId;
    }
}
