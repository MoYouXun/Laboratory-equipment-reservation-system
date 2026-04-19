package com.labreserve.backend.common.interceptor;

import com.labreserve.backend.common.exception.BusinessException;
import com.labreserve.backend.common.utils.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authorization = request.getHeader("Authorization");
        
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或登录已过期");
        }
        
        String token = authorization.replace("Bearer ", "");
        
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "Token无效或已过期");
        }
        
        if (jwtUtil.isTokenExpired(token)) {
            throw new BusinessException(401, "Token已过期");
        }
        
        return true;
    }
}
