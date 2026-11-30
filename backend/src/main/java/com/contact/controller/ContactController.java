package com.contact.controller;

import com.contact.common.BizException;
import com.contact.common.Result;
import com.contact.common.Validators;
import com.contact.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/contacts")
public class ContactController {
    @Autowired
    private JdbcTemplate jdbc;

    private static final String SELECT = "SELECT c.id, c.name, c.company, c.position, c.phone, c.email, c.group_id AS groupId, g.name AS groupName, "
            + "c.user_id AS userId, u.nickname AS ownerName, DATE_FORMAT(c.birthday,'%Y-%m-%d') AS birthday, c.favorite + 0 AS favorite, c.remark, "
            + "DATE_FORMAT(c.deleted_at,'%Y-%m-%d %H:%i') AS deletedAt "
            + "FROM contact c LEFT JOIN contact_group g ON c.group_id=g.id LEFT JOIN sys_user u ON c.user_id=u.id ";
    private static final String INSERT = "INSERT INTO contact(name,phone,email,company,position,group_id,user_id,birthday,remark) VALUES(?,?,?,?,?,?,?,?,?)";

    private String where(List<Object> args, String keyword, Long groupId, Integer favorite, int deletedFlag) {
        StringBuilder sb = new StringBuilder("WHERE c.is_deleted=? ");
        args.add(deletedFlag);
        if (!UserContext.isAdmin()) {
            sb.append("AND c.user_id=? ");
            args.add(UserContext.id());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sb.append("AND (c.name LIKE ? OR c.phone LIKE ? OR c.email LIKE ? OR c.company LIKE ? OR c.remark LIKE ?) ");
            String k = "%" + keyword.trim() + "%";
            for (int i = 0; i < 5; i++) {
                args.add(k);
            }
        }
        if (groupId != null) {
            if (groupId == 0) {
                sb.append("AND c.group_id IS NULL ");
            } else {
                sb.append("AND c.group_id=? ");
                args.add(groupId);
            }
        }
        if (favorite != null) {
            sb.append("AND c.favorite=? ");
            args.add(favorite);
        }
        return sb.toString();
    }

    @GetMapping
    public Result<Map<String, Object>> list(@RequestParam(required = false) String keyword,
                                            @RequestParam(required = false) Long groupId,
                                            @RequestParam(required = false) Integer favorite,
                                            @RequestParam(defaultValue = "1") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        List<Object> args = new ArrayList<>();
        String w = where(args, keyword, groupId, favorite, 0);
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM contact c " + w, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> list = jdbc.queryForList(SELECT + w + "ORDER BY c.favorite DESC, c.id DESC LIMIT ? OFFSET ?", args.toArray());
        Map<String, Object> m = new HashMap<>();
        m.put("list", list);
        m.put("total", total);
        return Result.ok(m);
    }

    @GetMapping("/recycle")
    public Result<Map<String, Object>> recycleList(@RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int size) {
        int safePage = Math.max(1, page);
        int safeSize = Math.max(1, Math.min(size, 100));
        List<Object> args = new ArrayList<>();
        String w = where(args, null, null, null, 1);
        Integer total = jdbc.queryForObject("SELECT COUNT(*) FROM contact c " + w, Integer.class, args.toArray());
        args.add(safeSize);
        args.add((safePage - 1) * safeSize);
        List<Map<String, Object>> list = jdbc.queryForList(SELECT + w + "ORDER BY c.deleted_at DESC, c.id DESC LIMIT ? OFFSET ?", args.toArray());
        Map<String, Object> m = new HashMap<>();
        m.put("list", list);
        m.put("total", total);
        return Result.ok(m);
    }

    @PostMapping
    public Result<Void> create(@RequestBody Map<String, Object> b) {
        String name = str(b, "name");
        String phone = str(b, "phone");
        String email = str(b, "email");
        String company = str(b, "company");
        String position = str(b, "position");
        String remark = str(b, "remark");
        validateContactFields(name, phone, email, company, position, remark);

        long ownerId = UserContext.id();
        boolean force = Boolean.TRUE.equals(b.get("force"));
        if (!force && hasDuplicate(ownerId, name, phone, null)) {
            throw new BizException(409, "通讯录中已存在相同姓名和手机号的联系人，是否仍要继续保存？");
        }

        jdbc.update(INSERT, name, phone, email, company, position,
                groupOf(b, ownerId), ownerId, birthdayOf(b), remark);
        return Result.ok();
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody Map<String, Object> b) {
        long ownerId = access(id);
        String name = str(b, "name");
        String phone = str(b, "phone");
        String email = str(b, "email");
        String company = str(b, "company");
        String position = str(b, "position");
        String remark = str(b, "remark");
        validateContactFields(name, phone, email, company, position, remark);

        boolean force = Boolean.TRUE.equals(b.get("force"));
        if (!force && hasDuplicate(ownerId, name, phone, id)) {
            throw new BizException(409, "通讯录中已存在相同姓名和手机号的联系人，是否仍要继续保存？");
        }

        if (b.containsKey("groupId")) {
            Long gid = groupOf(b, ownerId);
            jdbc.update("UPDATE contact SET name=?, phone=?, email=?, company=?, position=?, group_id=?, birthday=?, remark=? WHERE id=?",
                    name, phone, email, company, position, gid, birthdayOf(b), remark, id);
        } else {
            jdbc.update("UPDATE contact SET name=?, phone=?, email=?, company=?, position=?, birthday=?, remark=? WHERE id=?",
                    name, phone, email, company, position, birthdayOf(b), remark, id);
        }
        return Result.ok();
    }

    @PutMapping("/{id}/favorite")
    public Result<Void> favorite(@PathVariable long id) {
        access(id);
        jdbc.update("UPDATE contact SET favorite=1-favorite WHERE id=? AND is_deleted=0", id);
        return Result.ok();
    }

    @PutMapping("/batch-group")
    public Result<Void> batchGroup(@RequestBody Map<String, Object> b) {
        Object rawIds = b.get("ids");
        if (!(rawIds instanceof List<?>)) {
            throw new BizException("请选择要移动的联系人");
        }
        List<Long> validIds = new ArrayList<>();
        List<Long> targetGroupIds = new ArrayList<>();
        for (Object item : (List<?>) rawIds) {
            if (item instanceof Number) {
                long id = ((Number) item).longValue();
                long ownerId = access(id);
                validIds.add(id);
                targetGroupIds.add(groupOf(b, ownerId));
            }
        }
        for (int i = 0; i < validIds.size(); i++) {
            jdbc.update("UPDATE contact SET group_id=? WHERE id=? AND is_deleted=0", targetGroupIds.get(i), validIds.get(i));
        }
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        access(id);
        jdbc.update("UPDATE contact SET is_deleted=1, deleted_at=NOW() WHERE id=?", id);
        return Result.ok();
    }

    @PostMapping("/batch-delete")
    public Result<Void> batchDelete(@RequestBody Map<String, List<Number>> b) {
        List<Number> ids = b.get("ids");
        if (ids != null) {
            for (Number id : ids) {
                access(id.longValue());
                jdbc.update("UPDATE contact SET is_deleted=1, deleted_at=NOW() WHERE id=?", id.longValue());
            }
        }
        return Result.ok();
    }

    @PutMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable long id) {
        access(id);
        jdbc.update("UPDATE contact SET is_deleted=0, deleted_at=NULL WHERE id=?", id);
        return Result.ok();
    }

    @DeleteMapping("/{id}/permanent")
    public Result<Void> permanentDelete(@PathVariable long id) {
        access(id);
        jdbc.update("DELETE FROM contact WHERE id=?", id);
        return Result.ok();
    }

    @DeleteMapping("/recycle/clear")
    public Result<Void> clearRecycle() {
        if (UserContext.isAdmin()) {
            jdbc.update("DELETE FROM contact WHERE is_deleted=1");
        } else {
            jdbc.update("DELETE FROM contact WHERE is_deleted=1 AND user_id=?", UserContext.id());
        }
        return Result.ok();
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long groupId,
                       @RequestParam(required = false) Integer favorite,
                       HttpServletResponse resp) throws IOException {
        List<Object> args = new ArrayList<>();
        String w = where(args, keyword, groupId, favorite, 0);
        List<Map<String, Object>> rows = jdbc.queryForList(SELECT + w + "ORDER BY c.id", args.toArray());
        String[] cols = {"name", "phone", "email", "company", "position", "groupName", "birthday"};
        StringBuilder sb = new StringBuilder(String.valueOf((char) 0xFEFF));
        sb.append("姓名,手机号,邮箱,公司,职位,分组,生日\n");
        for (Map<String, Object> r : rows) {
            for (int i = 0; i < cols.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(csv(r.get(cols[i])));
            }
            sb.append('\n');
        }
        resp.setContentType("text/csv;charset=UTF-8");
        resp.setHeader("Content-Disposition", "attachment; filename=contacts.csv");
        resp.getOutputStream().write(sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    @PostMapping("/import")
    public Result<Map<String, Object>> importCsv(@RequestParam("file") MultipartFile file) throws IOException {
        String text = new String(file.getBytes(), StandardCharsets.UTF_8);
        if (text.startsWith(String.valueOf((char) 0xFEFF))) {
            text = text.substring(1);
        }
        int ok = 0;
        int fail = 0;
        int skipped = 0;
        List<String> errors = new ArrayList<>();
        boolean first = true;
        int lineNo = 0;
        long uid = UserContext.id();
        BufferedReader br = new BufferedReader(new StringReader(text));
        String line;
        while ((line = br.readLine()) != null) {
            lineNo++;
            if (line.trim().isEmpty()) {
                continue;
            }
            List<String> c = parseLine(line);
            if (first) {
                first = false;
                if (!c.isEmpty() && "姓名".equals(c.get(0))) {
                    continue;
                }
            }
            try {
                // 严格校验 7 列：姓名,手机号,邮箱,公司,职位,分组,生日，防止缺列导致字段错位
                if (c.size() != 7) {
                    throw new BizException("列数应为 7 列（当前 " + c.size() + " 列）");
                }
                String name = cell(c, 0);
                String phone = cell(c, 1);
                String email = cell(c, 2);
                String company = cell(c, 3);
                String position = cell(c, 4);
                String gn = cell(c, 5);
                String birthday = cell(c, 6);

                validateContactFields(name, phone, email, company, position, null);
                if (gn != null) {
                    Validators.checkLength(gn, "分组名称", 30);
                }
                if (birthday != null) {
                    try {
                        LocalDate.parse(birthday);
                    } catch (Exception ex) {
                        throw new BizException("生日格式应为 yyyy-MM-dd");
                    }
                }
                if (hasDuplicate(uid, name, phone, null)) {
                    skipped++;
                    continue;
                }
                // 全部校验通过后再按需创建分组，避免失败行残留脏分组
                Long gid = gn == null ? null : groupByName(gn);
                jdbc.update(INSERT, name, phone, email, company, position, gid, uid, birthday, null);
                ok++;
            } catch (BizException e) {
                fail++;
                if (errors.size() < 50) {
                    errors.add("第 " + lineNo + " 行：" + e.getMessage());
                }
            } catch (Exception e) {
                fail++;
                if (errors.size() < 50) {
                    errors.add("第 " + lineNo + " 行：数据格式错误");
                }
            }
        }
        Map<String, Object> m = new HashMap<>();
        m.put("ok", ok);
        m.put("fail", fail);
        m.put("skipped", skipped);
        m.put("errors", errors);
        return Result.ok(m);
    }

    private void validateContactFields(String name, String phone, String email, String company, String position, String remark) {
        if (name == null || name.isEmpty()) {
            throw new BizException("姓名不能为空");
        }
        Validators.checkLength(name, "姓名", 50);
        Validators.checkPhone(phone, true);
        Validators.checkEmail(email);
        Validators.checkLength(company, "公司", 100);
        Validators.checkLength(position, "职位", 50);
        Validators.checkLength(remark, "备注", 255);
    }

    private boolean hasDuplicate(long userId, String name, String phone, Long excludeId) {
        if (excludeId == null) {
            Integer cnt = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM contact WHERE user_id=? AND name=? AND phone=? AND is_deleted=0",
                    Integer.class, userId, name, phone);
            return cnt != null && cnt > 0;
        }
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM contact WHERE user_id=? AND name=? AND phone=? AND is_deleted=0 AND id<>?",
                Integer.class, userId, name, phone, excludeId);
        return cnt != null && cnt > 0;
    }

    private Long groupByName(String name) {
        List<Long> ids = jdbc.queryForList("SELECT id FROM contact_group WHERE user_id=? AND name=?", Long.class, UserContext.id(), name);
        if (!ids.isEmpty()) {
            return ids.get(0);
        }
        final long uid = UserContext.id();
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement("INSERT INTO contact_group(name,user_id) VALUES(?,?)", Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setLong(2, uid);
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }

    private long access(long id) {
        List<Long> r = jdbc.queryForList("SELECT user_id FROM contact WHERE id=?", Long.class, id);
        if (r.isEmpty()) {
            throw new BizException("联系人不存在");
        }
        if (!UserContext.isAdmin() && !r.get(0).equals(UserContext.id())) {
            throw new BizException(403, "无权操作该联系人");
        }
        return r.get(0);
    }

    private static String str(Map<String, Object> b, String k) {
        Object v = b.get(k);
        if (v == null) {
            return null;
        }
        String s = v.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private Long groupOf(Map<String, Object> b, long ownerId) {
        String g = str(b, "groupId");
        if (g == null) {
            return null;
        }
        long gid;
        try {
            gid = Long.parseLong(g);
        } catch (NumberFormatException e) {
            throw new BizException("分组编号格式不正确");
        }
        List<Long> owners = jdbc.queryForList("SELECT user_id FROM contact_group WHERE id=?", Long.class, gid);
        if (owners.isEmpty() || !owners.get(0).equals(ownerId)) {
            throw new BizException("分组不存在或不属于该联系人所属用户");
        }
        return gid;
    }

    private static String birthdayOf(Map<String, Object> b) {
        String s = str(b, "birthday");
        if (s == null) {
            return null;
        }
        try {
            return LocalDate.parse(s).toString();
        } catch (Exception e) {
            throw new BizException("生日格式应为 yyyy-MM-dd");
        }
    }

    private static String cell(List<String> c, int i) {
        if (i >= c.size() || c.get(i).isEmpty()) {
            return null;
        }
        return c.get(i);
    }

    private static String csv(Object o) {
        if (o == null) {
            return "";
        }
        String q = String.valueOf((char) 34);
        String s = o.toString();
        // 防 CSV 公式注入（Excel 中 =、+、-、@、Tab、CR 开头的单元格会被当作公式执行）
        if (!s.isEmpty()) {
            char first = s.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                s = "'" + s;
            }
        }
        if (s.contains(",") || s.contains(q) || s.contains("\n") || s.contains("\r")) {
            return q + s.replace(q, q + q) + q;
        }
        return s;
    }

    private static List<String> parseLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuote) {
                if (ch == 34) {
                    if (i + 1 < line.length() && line.charAt(i + 1) == 34) {
                        sb.append((char) 34);
                        i++;
                    } else {
                        inQuote = false;
                    }
                } else {
                    sb.append(ch);
                }
            } else if (ch == 34) {
                inQuote = true;
            } else if (ch == ',') {
                out.add(sb.toString().trim());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        out.add(sb.toString().trim());
        return out;
    }
}
