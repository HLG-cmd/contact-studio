-- 通讯录管理系统测试数据初始化脚本
-- 注意：后端首次启动时（sys_user 表为空）也会通过 DataInitializer 自动创建数据库表并写入以下测试数据

USE contact_studio;

-- 清空现有数据
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE contact;
TRUNCATE TABLE contact_group;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 插入用户数据
-- 密码分别为 admin123 和 12345678 的 BCrypt 加密结果（满足 8-20 位密码规范）
INSERT INTO sys_user (id, username, password, nickname, phone, email, role, status) VALUES
(1, 'admin', '$2a$10$K0zpEMtYJJQ.4uwL.Q1BhOrblrTK6Dqj8JmXAdtTr6vcT.cni1xYe', '管理员', '13800138000', 'admin@contact.com', 'ADMIN', 1),
(2, 'zhangsan', '$2a$10$6CmE3Z51ERHbaMA/8wCKje9Lu.QA/d7RtsvfoJT0i1aGtkI/EzFz.', '张三', '13800138001', 'zhangsan@contact.com', 'USER', 1);

-- 插入分组数据
INSERT INTO contact_group (id, name, sort_order, user_id) VALUES
(1, '同事', 1, 1),
(2, '家人', 2, 1),
(3, '朋友', 3, 1),
(4, '合作伙伴', 4, 1),
(5, '同事', 1, 2),
(6, '朋友', 2, 2);

-- 插入联系人数据
INSERT INTO contact (name, phone, email, company, position, group_id, user_id, birthday, favorite, is_deleted, remark) VALUES
-- 管理员 - 同事组
('程未央', '13800138008', 'chengweiyang@tanwei-coder.cn', '云信科技', '产品经理', 1, 1, '1996-12-24', 1, 0, '产品部负责人'),
('许知野', '13800138009', 'xuzhiye@tanwei-coder.cn', '腾讯', '高级工程师', 1, 1, '1984-06-02', 0, 0, '后端开发专家'),
('林皖', '13800138003', 'linwan@tanwei-coder.cn', '阿里巴巴', '架构师', 1, 1, '1982-09-17', 1, 0, '技术架构负责人'),
('沈清和', '13800138004', 'shenqinghe@tanwei-coder.cn', '字节跳动', '前端工程师', 1, 1, '1994-08-15', 0, 0, 'Vue 专家'),
('江砚', '13800138007', 'jiangyan@tanwei-coder.cn', '百度', '算法工程师', 1, 1, '1989-10-25', 1, 0, 'AI 方向'),
-- 管理员 - 家人组
('程未央母亲', '15800138001', 'mother@tanwei-coder.cn', '', '退休', 2, 1, '1965-05-20', 1, 0, '妈妈'),
('谢亦安', '13801380005', 'xieyian@tanwei-coder.cn', '', '学生', 2, 1, '1967-11-14', 1, 0, '表哥'),
-- 管理员 - 朋友组
('苏婉晴', '13801380006', 'suwanqing@tanwei-coder.cn', '', '自由职业', 3, 1, '1993-10-24', 1, 0, '大学同学'),
-- 管理员 - 合作伙伴组
('顾舟', '13801380002', 'guzhou@tanwei-coder.cn', '某创业公司', 'CEO', 4, 1, '1985-03-11', 1, 0, '创业合作'),
-- 张三的联系人
('李四', '13900139001', 'lisi@example.com', '华为', '工程师', 5, 2, '1990-05-15', 0, 0, '部门同事'),
('王五', '13900139002', 'wangwu@example.com', '', '设计师', 6, 2, '1992-08-20', 1, 0, '好朋友');

-- 重置自增ID
ALTER TABLE sys_user AUTO_INCREMENT = 3;
ALTER TABLE contact_group AUTO_INCREMENT = 7;
ALTER TABLE contact AUTO_INCREMENT = 12;

SELECT '测试数据初始化完成！' AS message;
SELECT CONCAT('用户数: ', COUNT(*)) AS info FROM sys_user
UNION ALL
SELECT CONCAT('分组数: ', COUNT(*)) FROM contact_group
UNION ALL
SELECT CONCAT('联系人数: ', COUNT(*)) FROM contact;
