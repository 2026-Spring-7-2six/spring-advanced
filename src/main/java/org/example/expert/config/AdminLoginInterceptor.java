package org.example.expert.config;

import java.io.IOException;
import java.time.LocalDateTime;

import org.example.expert.domain.common.exception.ForbiddenException;
import org.example.expert.domain.user.enums.UserRole;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {        
        LocalDateTime nowTime = LocalDateTime.now();
        String path = request.getRequestURI();
        String role = (String) request.getAttribute("userRole");
        if (!UserRole.ADMIN.name().equals(role)) {
            log.warn("관리자 권한 없음 - userRole: {}, 요청 시각: {}, 요청 URL: {}", role, nowTime, path);
            throw new ForbiddenException("관리자 권한이 없습니다.");
        }
        log.info("관리자 확인 완료, 요청 시각: {}, 요청 URL: {}", nowTime, path);
        return true;
    }
}
