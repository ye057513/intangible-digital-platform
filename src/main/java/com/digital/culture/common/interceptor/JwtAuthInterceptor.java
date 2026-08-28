package com.digital.culture.common.interceptor;

import com.digital.culture.common.jwt.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    // 公开接口白名单（无需 Token 即可访问）
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
            "/api/user/login",
            "/api/user/register",
            "/api/culture/list", // 非遗项目列表（公开）
            "/api/culture/tag/", // 按标签查询（公开）
            "/api/inheritor/list", // 传承人列表（公开）
            "/api/video/list", // 视频列表（公开）
            "/api/material/list", // 材料列表（公开）
            "/api/category/", // 分类接口（公开）
            "/api/news/", // 新闻资讯（公开）
            "/api/upload/avatar", // 上传头像（公开）
            "/ws/" // WebSocket
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestURI = request.getRequestURI();

        // 检查是否为公开接口
        if (isPublicEndpoint(requestURI)) {
            return true; // 放行，无需验证 Token
        }

        // 1. 获取请求头中的 token
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"请先登录\",\"data\":null}");
            return false;
        }
        token = token.substring(7); // 去掉 "Bearer " 前缀

        // 2. 校验 token 有效性
        if (!jwtUtil.validateToken(token)) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":0,\"msg\":\"token 无效或已过期\",\"data\":null}");
            return false;
        }

        // 3. 权限控制：后台接口（/api/admin/*）仅管理员可访问
        Integer role = jwtUtil.getRoleFromToken(token);
        Integer adminType = jwtUtil.getAdminTypeFromToken(token);
        if (requestURI.startsWith("/api/admin/")) {
            if (role == null || role != 3) {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":0,\"msg\":\"无管理员权限\",\"data\":null}");
                return false;
            }
            // 授权管理员（admin_type=2）不能管理管理员账号
            if (adminType != null && adminType == 2) {
                if (requestURI.contains("/user/admins") || requestURI.contains("/user/adminType")) {
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"code\":0,\"msg\":\"无权限管理管理员账号\",\"data\":null}");
                    return false;
                }
            }
        }

        // 4. 权限控制：传承人接口（/api/inheritor/**）需要 role >= 2（传承人或管理员）
        if (requestURI.startsWith("/api/inheritor/")) {
            if (role == null || role < 2) { // role >= 2 是传承人或管理员
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":0,\"msg\":\"无传承人权限\",\"data\":null}");
                return false;
            }
        }

        // 5. 解析用户信息，放入请求属性（后续接口可获取）
        Long userId = jwtUtil.getUserIdFromToken(token);
        String username = jwtUtil.getUsernameFromToken(token);
        request.setAttribute("userId", userId);
        request.setAttribute("username", username);
        request.setAttribute("role", role);
        request.setAttribute("adminType", adminType);
        return true;
    }

    /**
     * 判断请求是否为公开接口（无需认证）
     */
    private boolean isPublicEndpoint(String requestURI) {
        // 1. 先检查白名单前缀匹配
        for (String endpoint : PUBLIC_ENDPOINTS) {
            if (requestURI.startsWith(endpoint)) {
                return true;
            }
        }
        // 2. 详情接口：/api/culture/{id}、/api/inheritor/{id}、/api/video/{id}、/api/material/{id}（纯数字ID）
        if (requestURI.matches("/api/(culture|inheritor|video|material)/\\d+")) {
            return true;
        }
        return false;
    }
}
