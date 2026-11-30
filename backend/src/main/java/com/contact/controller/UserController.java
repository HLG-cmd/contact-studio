package com.contact.controller;

import com.contact.common.BizException;
import com.contact.common.Result;
import com.contact.common.Validators;
import com.contact.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final BCryptPasswordEncoder ENC = new BCryptPasswordEncoder();
    private static final String COLS = "id, username, nickname, phone, email, role, status + 0 AS status, DATE_FORMAT(created_at,'%Y-%m-%d') AS createdAt";
    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword,
                                                  @RequestParam(required = false) String role) {
        UserContext.requireAdmin();
        StringBuilder sql = new StringBuilder("SELECT " + COLS + " FROM sys_user WHERE 1=1 ");
        List<Object> args = new ArrayList<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (username LIKE ? OR nickname LIKE ? OR phone LIKE ?) ");
            String k = "%" + keyword.trim() + "%";
            args.add(k);
            args.add(k);
            args.add(k);
        }
        if (role != null && !role.isEmpty()) {
            sql.append("AND role=? ");
            args.add(role);
        }
        sql.append("ORDER BY id DESC");
        return Result.ok(jdbc.queryForList(sql.toString(), args.toArray()));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        UserContext.requireAdmin();
        String username = str(b, "username");
        String password = str(b, "password");
        Validators.checkUsername(username);
        Validators.checkPassword(password);
        String nickname = str(b, "nickname") == null ? username : str(b, "nickname");
        Validators.checkLength(nickname, "昵称", 50);
        String phone = str(b, "phone");
        Validators.checkPhone(phone, false);
        String email = str(b, "email");
        Validators.checkEmail(email);

        jdbc.update("INSERT INTO sys_user(username,password,nickname,phone,email,role) VALUES(?,?,?,?,?,?)",
                username, ENC.encode(password), nickname, phone, email, role(b));
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        UserContext.requireAdmin();
        String nickname = str(b, "nickname");
        if (nickname == null) {
            throw new BizException("昵称不能为空");
        }
        Validators.checkLength(nickname, "昵称", 50);
        String phone = str(b, "phone");
        Validators.checkPhone(phone, false);
        String email = str(b, "email");
        Validators.checkEmail(email);

        String role = role(b);
        if (id == UserContext.id() && !"ADMIN".equals(role)) {
            throw new BizException("不能取消自己的管理员身份");
        }
        jdbc.update("UPDATE sys_user SET nickname=?, phone=?, email=?, role=? WHERE id=?",
                nickname, phone, email, role, id);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<Void> status(@PathVariable long id, @RequestBody Map<String, Object> b) {
        UserContext.requireAdmin();
        if (id == UserContext.id()) {
            throw new BizException("不能禁用自己");
        }
        Object raw = b.get("status");
        if (raw == null) {
            throw new BizException("状态参数不能为空");
        }
        int parsed;
        try {
            parsed = raw instanceof Number ? ((Number) raw).intValue() : Integer.parseInt(raw.toString().trim());
        } catch (NumberFormatException e) {
            throw new BizException("状态参数格式不正确");
        }
        int s = parsed == 1 ? 1 : 0;
        jdbc.update("UPDATE sys_user SET status=? WHERE id=?", s, id);
        return Result.ok();
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> reset(@PathVariable long id) {
        UserContext.requireAdmin();
        jdbc.update("UPDATE sys_user SET password=? WHERE id=?", ENC.encode("12345678"), id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Result<Void> delete(@PathVariable long id) {
        UserContext.requireAdmin();
        if (id == UserContext.id()) {
            throw new BizException("不能删除自己");
        }
        jdbc.update("DELETE FROM contact WHERE user_id=?", id);
        jdbc.update("DELETE FROM contact_group WHERE user_id=?", id);
        jdbc.update("DELETE FROM sys_user WHERE id=?", id);
        return Result.ok();
    }

    private static String str(Map<String, Object> b, String k) {
        Object v = b.get(k);
        if (v == null) {
            return null;
        }
        String s = v.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private static String role(Map<String, Object> b) {
        return "ADMIN".equals(str(b, "role")) ? "ADMIN" : "USER";
    }
}
