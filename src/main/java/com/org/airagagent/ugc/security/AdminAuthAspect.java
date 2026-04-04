package com.org.airagagent.ugc.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.server.ResponseStatusException;

@Aspect
@Component
@Order(0)
public class AdminAuthAspect {

    private static final String ADMIN_ROLE = "admin";

    @Around("@annotation(com.org.airagagent.ugc.security.RequireAdmin) "
            + "|| @within(com.org.airagagent.ugc.security.RequireAdmin)")
    public Object requireAdmin(ProceedingJoinPoint pjp) throws Throwable {
        HttpServletRequest request = currentRequest();
        HttpSession session = request != null ? request.getSession(false) : null;
        if (session == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "请先登录管理员账号");
        }
        Object role = session.getAttribute(UgcSessionKeys.ROLE);
        if (!ADMIN_ROLE.equals(role)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "需要管理员权限");
        }
        return pjp.proceed();
    }

    private static HttpServletRequest currentRequest() {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs != null ? attrs.getRequest() : null;
    }
}
