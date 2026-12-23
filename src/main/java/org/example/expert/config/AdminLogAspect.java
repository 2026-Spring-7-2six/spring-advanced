package org.example.expert.config;

import java.time.LocalDateTime;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.example.expert.domain.user.dto.request.UserRoleChangeRequest;
import org.springframework.stereotype.Component;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Aspect
@RequiredArgsConstructor
public class AdminLogAspect {
    private final HttpServletRequest httpRequest;

    @Around("execution(* org.example.expert.domain.comment.controller.CommentAdminController.deleteComment(..)) || execution(* org.example.expert.domain.user.controller.UserAdminController.changeUserRole(..))")
    public Object logAdmin(ProceedingJoinPoint joinPoint) throws Throwable {
        Long userId = (Long) httpRequest.getAttribute("userId");
        LocalDateTime nowTime = LocalDateTime.now();
        String requestUrl = httpRequest.getRequestURI();

        String requestBody = "null";
        for (Object arg : joinPoint.getArgs()) {
            if (arg instanceof UserRoleChangeRequest) {
                UserRoleChangeRequest request = (UserRoleChangeRequest) arg;
                requestBody = "{\"role\": \"" + request.getRole() + "\"}";
            }
        }

        log.info("[요청] userId={}, 시각={}, URL={}, requestBody={}", userId, nowTime, requestUrl, requestBody);

        Object result = joinPoint.proceed();

        String responseBody = "null";

        log.info("[응답] userId={}, URL={}, responseBody={}", userId, requestUrl, responseBody);

        return result;
    }
}
