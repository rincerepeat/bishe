package com.org.airagagent.ugc.support;

import com.org.airagagent.ugc.mapper.UserMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 未接入登录态时，点赞/预约/联系商家等操作关联的数据库用户（可配置 ugc.anonymous-user-id，否则取 users 表最早一条）。
 */
@Component
public class UgcContext {

    @Value("${ugc.anonymous-user-id:}")
    private String configuredAnonymousUserId;

    @Resource
    private UserMapper userMapper;

    private volatile String cachedAnonymousUserId;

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
