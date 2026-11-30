package com.contact.controller;

import com.contact.common.Result;
import com.contact.security.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    @Autowired
    private JdbcTemplate jdbc;

    private int count(String sql) {
        Integer n = jdbc.queryForObject(sql, Integer.class);
        return n == null ? 0 : n;
    }

    @GetMapping
    public Result<Map<String, Object>> index() {
        boolean admin = UserContext.isAdmin();
        String uid = admin ? "" : " AND c.user_id=" + UserContext.id();
        String gUid = admin ? "" : " AND user_id=" + UserContext.id();
        int contactTotal = count("SELECT COUNT(*) FROM contact c WHERE c.is_deleted=0" + uid);
        int monthNew = count("SELECT COUNT(*) FROM contact c WHERE c.is_deleted=0 AND DATE_FORMAT(c.created_at,'%Y-%m')=DATE_FORMAT(NOW(),'%Y-%m')" + uid);
        int favorite = count("SELECT COUNT(*) FROM contact c WHERE c.is_deleted=0 AND c.favorite=1" + uid);
        int recycleTotal = count("SELECT COUNT(*) FROM contact c WHERE c.is_deleted=1" + uid);
        int groupTotal = count("SELECT COUNT(*) FROM contact_group WHERE 1=1" + gUid);
        int userTotal = admin ? count("SELECT COUNT(*) FROM sys_user") : 1;

        List<Map<String, Object>> distribution = jdbc.queryForList(
                "SELECT IFNULL(g.name,'未分组') AS name, COUNT(*) AS total FROM contact c LEFT JOIN contact_group g ON c.group_id=g.id "
                        + "WHERE c.is_deleted=0" + uid + " GROUP BY IFNULL(g.name,'未分组') ORDER BY total DESC");

        LocalDate today = LocalDate.now();
        List<Map<String, Object>> birthdays = new ArrayList<>();
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT c.name, g.name AS groupName, DATE_FORMAT(c.birthday,'%Y-%m-%d') AS birthday FROM contact c "
                        + "LEFT JOIN contact_group g ON c.group_id=g.id WHERE c.is_deleted=0 AND c.birthday IS NOT NULL" + uid);
        for (Map<String, Object> r : rows) {
            LocalDate b = LocalDate.parse((String) r.get("birthday"));
            long days = ChronoUnit.DAYS.between(today, nextBirthday(b, today));
            if (days <= 30) {
                r.put("daysLeft", days);
                birthdays.add(r);
            }
        }
        birthdays.sort(Comparator.comparingLong((Map<String, Object> x) -> (Long) x.get("daysLeft")));

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("contactTotal", contactTotal);
        m.put("monthNew", monthNew);
        m.put("groupTotal", groupTotal);
        m.put("favoriteTotal", favorite);
        m.put("recycleTotal", recycleTotal);
        m.put("favoritePercent", contactTotal == 0 ? 0 : Math.round(favorite * 100f / contactTotal));
        m.put("userTotal", userTotal);
        m.put("distribution", distribution);
        m.put("birthdays", birthdays);
        return Result.ok(m);
    }

    private static LocalDate nextBirthday(LocalDate b, LocalDate today) {
        LocalDate d = inYear(b, today.getYear());
        return d.isBefore(today) ? inYear(b, today.getYear() + 1) : d;
    }

    private static LocalDate inYear(LocalDate b, int year) {
        int day = b.getDayOfMonth();
        if (b.getMonthValue() == 2 && day == 29 && !Year.isLeap(year)) {
            day = 28;
        }
        return LocalDate.of(year, b.getMonthValue(), day);
    }
}
