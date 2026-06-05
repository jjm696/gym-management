package com.graduation.gym.auth;

import com.graduation.gym.common.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtUtil jwtUtil, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        RoleRequired roleRequired = handlerMethod.getMethodAnnotation(RoleRequired.class);
        if (roleRequired == null) {
            roleRequired = handlerMethod.getBeanType().getAnnotation(RoleRequired.class);
        }
        if (roleRequired == null) {
            return true;
        }

        // All protected APIs are gated here so controllers can stay focused on business logic.
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, "未登录或登录已过期");
            return false;
        }

        try {
            Claims claims = jwtUtil.parseToken(authorization.substring(7));
            Long userId = ((Number) claims.get("userId")).longValue();
            String username = claims.getSubject();
            String role = String.valueOf(claims.get("role"));
            if (!Arrays.asList(roleRequired.value()).contains(role)) {
                writeForbidden(response, "当前账号无权限访问该接口");
                return false;
            }
            // Expose the current user to the rest of the request lifecycle.
            SecurityContext.set(new SecurityUser(userId, username, role));
            return true;
        } catch (Exception exception) {
            writeUnauthorized(response, "登录令牌无效，请重新登录");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        SecurityContext.clear();
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws Exception {
        writeJson(response, 401, ApiResponse.fail(message));
    }

    private void writeForbidden(HttpServletResponse response, String message) throws Exception {
        writeJson(response, 403, ApiResponse.fail(message));
    }

    private void writeJson(HttpServletResponse response, int status, ApiResponse<Void> body) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }
}
