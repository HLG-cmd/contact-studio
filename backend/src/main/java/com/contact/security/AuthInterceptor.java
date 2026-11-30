package com.contact.security;

import com.contact.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtUtil jwt;
    @Autowired
    private JdbcTemplate jdbc;
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            return true;
        }
        String h = req.getHeader("Authorization");
        try {
            if (h == null || !h.startsWith("Bearer ")) {
                throw new IllegalArgumentException();
            }
            Claims c = jwt.parse(h.substring(7));
            long id = Long.parseLong(c.getSubject());
            List<Map<String, Object>> rows = jdbc.queryForList("SELECT role, status + 0 AS status FROM sys_user WHERE id=?", id);
            if (rows.isEmpty() || ((Number) rows.get(0).get("status")).intValue() != 1) {
                throw new IllegalArgumentException();
            }
            UserContext.set(id, (String) rows.get(0).get("role"));
            return true;
        } catch (Exception e) {
            resp.setStatus(401);
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write(mapper.writeValueAsString(Result.fail(401, "未登录或登录已失效")));
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) {
        UserContext.clear();
    }
}
