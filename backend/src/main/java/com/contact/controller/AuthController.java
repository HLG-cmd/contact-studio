package com.contact.controller;

import com.contact.common.BizException;
import com.contact.common.Result;
import com.contact.common.Validators;
import com.contact.security.JwtUtil;
import com.contact.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final BCryptPasswordEncoder ENC = new BCryptPasswordEncoder();
    private static final String COLS = "id, username, nickname, phone, email, role, status + 0 AS status, password";
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private JwtUtil jwt;

    private static String val(Map<String, String> b, String k) {
        String v = b.get(k);
        return v == null ? "" : v.trim();
    }

    private Map<String, Object> profile(Map<String, Object> u) {
        Map<String, Object> p = new HashMap<>(u);
        p.remove("password");
        return p;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String account = val(body, "username");
        String password = val(body, "password");
        if (account.isEmpty() || password.isEmpty()) {
            throw new BizException("用户名和密码不能为空");
        }
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLS + " FROM sys_user WHERE username=? OR phone=?", account, account);
        if (rows.isEmpty() || !ENC.matches(password, (String) rows.get(0).get("password"))) {
            throw new BizException("用户名或密码错误");
        }
        Map<String, Object> u = rows.get(0);
        if (((Number) u.get("status")).intValue() != 1) {
            throw new BizException("账号已被禁用");
        }
        Map<String, Object> res = new HashMap<>();
        res.put("token", jwt.create(((Number) u.get("id")).longValue(), (String) u.get("role")));
        res.put("user", profile(u));
        return Result.ok(res);
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody Map<String, String> body) {
        String username = val(body, "username");
        String password = val(body, "password");
        String confirmPassword = val(body, "confirmPassword");
        Validators.checkUsername(username);
        Validators.checkPassword(password);
        if (confirmPassword.isEmpty()) {
            throw new BizException("确认密码不能为空");
        }
        if (!password.equals(confirmPassword)) {
            throw new BizException("两次输入的密码不一致");
        }
        String nickname = val(body, "nickname").isEmpty() ? username : val(body, "nickname");
        Validators.checkLength(nickname, "昵称", 50);
        String phone = val(body, "phone");
        Validators.checkPhone(phone, false);
        String email = val(body, "email");
        Validators.checkEmail(email);

        jdbc.update("INSERT INTO sys_user(username,password,nickname,phone,email,role) VALUES(?,?,?,?,?,'USER')",
                username, ENC.encode(password), nickname, phone.isEmpty() ? null : phone, email.isEmpty() ? null : email);
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me() {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLS + " FROM sys_user WHERE id=?", UserContext.id());
        if (rows.isEmpty()) {
            throw new BizException(401, "用户不存在或登录已失效");
        }
        return Result.ok(profile(rows.get(0)));
    }

    @PutMapping("/me")
    public Result<Map<String, Object>> updateMe(@RequestBody Map<String, String> body) {
        String nickname = val(body, "nickname");
        if (nickname.isEmpty()) {
            throw new BizException("昵称不能为空");
        }
        Validators.checkLength(nickname, "昵称", 50);
        String phone = val(body, "phone");
        Validators.checkPhone(phone, false);
        String email = val(body, "email");
        Validators.checkEmail(email);

        jdbc.update("UPDATE sys_user SET nickname=?, phone=?, email=? WHERE id=?",
                nickname, phone.isEmpty() ? null : phone, email.isEmpty() ? null : email, UserContext.id());
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT " + COLS + " FROM sys_user WHERE id=?", UserContext.id());
        if (rows.isEmpty()) {
            throw new BizException(401, "用户不存在或登录已失效");
        }
        return Result.ok(profile(rows.get(0)));
    }

    @PutMapping("/password")
    public Result<Void> password(@RequestBody Map<String, String> body) {
        String np = val(body, "newPassword");
        Validators.checkPassword(np);
        String old = jdbc.queryForObject("SELECT password FROM sys_user WHERE id=?", String.class, UserContext.id());
        if (!ENC.matches(val(body, "oldPassword"), old)) {
            throw new BizException("原密码错误");
        }
        jdbc.update("UPDATE sys_user SET password=? WHERE id=?", ENC.encode(np), UserContext.id());
        return Result.ok();
    }
}
