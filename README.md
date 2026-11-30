# 通讯录管理系统 使用手册

## 项目简介

这是一个基于 Spring Boot + Vue 3 的前后端分离通讯录管理系统（`contact-studio`），支持多用户数据隔离、联系人管理、回收站恢复、分组管理、CSV 模板导入导出、近期生日提醒及管理员用户管理等功能。

## 技术栈

- **后端**：Spring Boot 2.7.18、MySQL 8.0、Spring JDBC、JWT 认证、BCrypt 密码加密
- **前端**：Vue 3、Vite 5、Element Plus、Vue Router 4、Axios

## 环境要求

- JDK 1.8+（已在 JDK 21 验证通过）
- Maven 3.6+
- Node.js 16+
- MySQL 8.0+

## 快速开始

### 1. 准备数据库
1. 启动本地 MySQL 8.0 服务。
2. 编辑 `backend/src/main/resources/application.yml` 中的数据库用户名与密码（默认 `root / 123456`）。
3. **方式一（推荐，一键导入完整数据库）**：在 Navicat / DBeaver / MySQL 命令行中直接运行根目录下的 `contact_studio.sql`（已包含建库 `contact_studio`、建表结构及完整测试数据）。
4. **方式二（自动初始化）**：直接启动后端，系统会根据 `createDatabaseIfNotExist=true` 与 `schema.sql` 自动建表，并在 `sys_user` 为空时由 `DataInitializer` 自动写入 2 个用户、6 个分组和 11 个联系人（也可在建表后手动执行 `init_data.sql` 重灌测试数据）。

### 2. 启动后端
```bash
cd contact-studio/backend
mvn spring-boot:run
```
后端默认运行在 `http://localhost:8010`。

### 3. 启动前端
```bash
cd contact-studio/frontend
npm install
npm run dev
```
前端默认运行在 `http://localhost:5073`，并自动将 `/api` 请求代理至 `http://localhost:8010`。

## 默认账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 可管理所有用户、分组与联系人 |
| 普通用户 | `zhangsan` | `12345678` | 仅管理自己名下的分组与联系人 |

## 核心功能

1. **工作台**：联系人总数、本月新增、分组数、重点联系人占比、分组分布环形图、未来 30 天近期生日提醒。
2. **认证与个人中心**：注册（3–20 位用户名、8–20 位密码、确认密码、11 位手机号校验）、登录、个人资料修改、8–20 位修改密码。
3. **联系人与回收站**：新增/编辑（含手机/邮箱格式校验、同名同号重复确认提醒）、分页多条件搜索（支持 `Ctrl+K` 快捷搜索）、星标收藏、批量移动分组、软删除（`is_deleted=1`）移入回收站、回收站恢复/彻底删除/清空、CSV 模板下载与批量导入导出。
4. **分组管理**：新增、编辑、排序、关键字搜索分组、统计人数；删除分组后组内联系人自动归入“未分组”。
5. **用户管理（管理员）**：用户列表与按角色检索、新增/编辑用户、启用/禁用账号、重置密码为 `12345678`、级联删除用户。
