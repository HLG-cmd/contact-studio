package com.contact.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private JdbcTemplate jdbc;

    @Override
    public void run(String... args) {
        Integer n = jdbc.queryForObject("SELECT COUNT(*) FROM sys_user", Integer.class);
        if (n != null && n > 0) {
            return;
        }
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();

        // 创建用户（默认密码均满足 8-20 位规范）
        String userSql = "INSERT INTO sys_user(username,password,nickname,phone,email,role) VALUES(?,?,?,?,?,?)";
        jdbc.update(userSql, "admin", enc.encode("admin123"), "管理员", "13800138000", "admin@contact.com", "ADMIN");
        long adminId = jdbc.queryForObject("SELECT id FROM sys_user WHERE username='admin'", Long.class);

        jdbc.update(userSql, "zhangsan", enc.encode("12345678"), "张三", "13800138001", "zhangsan@contact.com", "USER");
        long userId = jdbc.queryForObject("SELECT id FROM sys_user WHERE username='zhangsan'", Long.class);

        // 为管理员创建分组
        String groupSql = "INSERT INTO contact_group(name,sort_order,user_id) VALUES(?,?,?)";
        jdbc.update(groupSql, "同事", 1, adminId);
        jdbc.update(groupSql, "家人", 2, adminId);
        jdbc.update(groupSql, "朋友", 3, adminId);
        jdbc.update(groupSql, "合作伙伴", 4, adminId);

        Long group1 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='同事' AND user_id=?", Long.class, adminId);
        Long group2 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='家人' AND user_id=?", Long.class, adminId);
        Long group3 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='朋友' AND user_id=?", Long.class, adminId);
        Long group4 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='合作伙伴' AND user_id=?", Long.class, adminId);

        // 为管理员创建联系人
        String contactSql = "INSERT INTO contact(name,phone,email,company,position,group_id,user_id,birthday,favorite,remark) VALUES(?,?,?,?,?,?,?,?,?,?)";
        jdbc.update(contactSql, "程未央", "13800138008", "chengweiyang@tanwei-coder.cn", "云信科技", "产品经理", group1, adminId, "1996-12-24", 1, "产品部负责人");
        jdbc.update(contactSql, "许知野", "13800138009", "xuzhiye@tanwei-coder.cn", "腾讯", "高级工程师", group1, adminId, "1984-06-02", 0, "后端开发专家");
        jdbc.update(contactSql, "林皖", "13800138003", "linwan@tanwei-coder.cn", "阿里巴巴", "架构师", group1, adminId, "1982-09-17", 1, "技术架构负责人");
        jdbc.update(contactSql, "沈清和", "13800138004", "shenqinghe@tanwei-coder.cn", "字节跳动", "前端工程师", group1, adminId, "1994-08-15", 0, "Vue 专家");
        jdbc.update(contactSql, "江砚", "13800138007", "jiangyan@tanwei-coder.cn", "百度", "算法工程师", group1, adminId, "1989-10-25", 1, "AI 方向");

        jdbc.update(contactSql, "苏婉晴", "13801380006", "suwanqing@tanwei-coder.cn", "", "自由职业", group3, adminId, "1993-10-24", 1, "大学同学");
        jdbc.update(contactSql, "顾舟", "13801380002", "guzhou@tanwei-coder.cn", "某创业公司", "CEO", group4, adminId, "1985-03-11", 1, "创业合作");
        jdbc.update(contactSql, "谢亦安", "13801380005", "xieyian@tanwei-coder.cn", "", "学生", group2, adminId, "1967-11-14", 1, "表哥");
        jdbc.update(contactSql, "程未央母亲", "15800138001", "mother@tanwei-coder.cn", "", "退休", group2, adminId, "1965-05-20", 1, "妈妈");

        // 为普通用户创建分组
        jdbc.update(groupSql, "同事", 1, userId);
        jdbc.update(groupSql, "朋友", 2, userId);
        Long userGroup1 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='同事' AND user_id=?", Long.class, userId);
        Long userGroup2 = jdbc.queryForObject("SELECT id FROM contact_group WHERE name='朋友' AND user_id=?", Long.class, userId);

        // 为普通用户创建联系人
        jdbc.update(contactSql, "李四", "13900139001", "lisi@example.com", "华为", "工程师", userGroup1, userId, "1990-05-15", 0, "部门同事");
        jdbc.update(contactSql, "王五", "13900139002", "wangwu@example.com", "", "设计师", userGroup2, userId, "1992-08-20", 1, "好朋友");

        System.out.println("测试数据初始化完成：2个用户、6个分组、11个联系人");
    }
}
