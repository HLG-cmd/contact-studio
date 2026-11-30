package com.contact.controller;

import com.contact.common.BizException;
import com.contact.common.Result;
import com.contact.common.Validators;
import com.contact.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/groups")
public class GroupController {
    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(required = false) String keyword) {
        boolean admin = UserContext.isAdmin();
        List<Object> args = new ArrayList<>();
        String w = "WHERE 1=1 ";
        if (!admin) {
            w += "AND g.user_id=? ";
            args.add(UserContext.id());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            w += "AND g.name LIKE ? ";
            args.add("%" + keyword.trim() + "%");
        }
        List<Map<String, Object>> list = jdbc.queryForList(
                "SELECT g.id, g.name, g.sort_order AS sortOrder, g.user_id AS userId, u.nickname AS ownerName, "
                        + "DATE_FORMAT(g.created_at,'%Y-%m-%d %H:%i') AS createdAt, "
                        + "(SELECT COUNT(*) FROM contact c WHERE c.group_id=g.id AND c.user_id=g.user_id AND c.is_deleted=0) AS contactCount "
                        + "FROM contact_group g LEFT JOIN sys_user u ON g.user_id=u.id " + w + "ORDER BY g.sort_order, g.id DESC",
                args.toArray());
        String scope = admin ? "" : " AND user_id=" + UserContext.id();
        Map<String, Object> m = new HashMap<>();
        m.put("list", list);
        m.put("groupTotal", jdbc.queryForObject("SELECT COUNT(*) FROM contact_group WHERE 1=1" + scope, Integer.class));
        m.put("contactTotal", jdbc.queryForObject("SELECT COUNT(*) FROM contact WHERE is_deleted=0" + scope, Integer.class));
        m.put("favoriteTotal", jdbc.queryForObject("SELECT COUNT(*) FROM contact WHERE is_deleted=0 AND favorite=1" + scope, Integer.class));
        return Result.ok(m);
    }

    @GetMapping("/all")
    public Result<List<Map<String, Object>>> all() {
        String sql = "SELECT g.id, g.name, g.user_id AS userId, u.nickname AS ownerName FROM contact_group g LEFT JOIN sys_user u ON g.user_id=u.id "
                + (UserContext.isAdmin() ? "" : "WHERE g.user_id=" + UserContext.id() + " ") + "ORDER BY g.sort_order, g.id";
        return Result.ok(jdbc.queryForList(sql));
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        jdbc.update("INSERT INTO contact_group(name,sort_order,user_id) VALUES(?,?,?)", name(b), sort(b), UserContext.id());
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        access(id);
        jdbc.update("UPDATE contact_group SET name=?, sort_order=? WHERE id=?", name(b), sort(b), id);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @Transactional
    public Result<Void> delete(@PathVariable long id) {
        long ownerId = access(id);
        jdbc.update("UPDATE contact SET group_id=NULL WHERE group_id=? AND user_id=?", id, ownerId);
        jdbc.update("DELETE FROM contact_group WHERE id=?", id);
        return Result.ok();
    }

    private long access(long id) {
        List<Long> r = jdbc.queryForList("SELECT user_id FROM contact_group WHERE id=?", Long.class, id);
        if (r.isEmpty()) {
            throw new BizException("分组不存在");
        }
        if (!UserContext.isAdmin() && !r.get(0).equals(UserContext.id())) {
            throw new BizException(403, "无权操作该分组");
        }
        return r.get(0);
    }

    private static String name(Map<String, Object> b) {
        Object v = b.get("name");
        if (v == null || v.toString().trim().isEmpty()) {
            throw new BizException("分组名称不能为空");
        }
        String n = v.toString().trim();
        Validators.checkLength(n, "分组名称", 30);
        return n;
    }

    private static int sort(Map<String, Object> b) {
        Object v = b.get("sortOrder");
        if (v == null || v.toString().trim().isEmpty()) {
            return 1;
        }
        int s;
        try {
            if (v instanceof Number) {
                s = ((Number) v).intValue();
            } else {
                s = Integer.parseInt(v.toString().trim());
            }
        } catch (NumberFormatException e) {
            throw new BizException("排序序号格式不正确");
        }
        if (s < 0) {
            throw new BizException("排序序号不能为负数");
        }
        return s;
    }
}
