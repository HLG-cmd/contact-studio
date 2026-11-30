-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: localhost    Database: contact_studio
-- ------------------------------------------------------
-- Server version	8.0.40

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `contact_studio`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `contact_studio` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `contact_studio`;

--
-- Table structure for table `contact`
--

DROP TABLE IF EXISTS `contact`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contact` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `phone` varchar(20) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `company` varchar(100) DEFAULT NULL,
  `position` varchar(50) DEFAULT NULL,
  `group_id` bigint DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `birthday` date DEFAULT NULL,
  `favorite` tinyint NOT NULL DEFAULT '0',
  `remark` varchar(255) DEFAULT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0' COMMENT '逻辑删除标识: 0正常 1回收站',
  `deleted_at` datetime DEFAULT NULL COMMENT '移入回收站时间',
  `back_up` varchar(150) DEFAULT NULL COMMENT '预留扩展字段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_group` (`group_id`),
  KEY `idx_deleted` (`is_deleted`),
  CONSTRAINT `fk_contact_group` FOREIGN KEY (`group_id`) REFERENCES `contact_group` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_contact_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=12 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contact`
--

LOCK TABLES `contact` WRITE;
/*!40000 ALTER TABLE `contact` DISABLE KEYS */;
INSERT INTO `contact` VALUES (1,'程未央','13800138008','chengweiyang@tanwei-coder.cn','云信科技','产品经理',1,1,'1996-12-24',1,'产品部负责人',0,NULL,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(2,'许知野','13800138009','xuzhiye@tanwei-coder.cn','腾讯','高级工程师',1,1,'1984-06-02',0,'后端开发专家',0,NULL,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(3,'林皖','13800138003','linwan@tanwei-coder.cn','阿里巴巴','架构师',1,1,'1982-09-17',1,'技术架构负责人',0,NULL,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(4,'沈清和','13800138004','shenqinghe@tanwei-coder.cn','字节跳动','前端工程师',1,1,'1994-08-15',0,'Vue 专家',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(5,'江砚','13800138007','jiangyan@tanwei-coder.cn','百度','算法工程师',1,1,'1989-10-25',1,'AI 方向',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(6,'苏婉晴','13801380006','suwanqing@tanwei-coder.cn','','自由职业',3,1,'1993-10-24',1,'大学同学',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(7,'顾舟','13801380002','guzhou@tanwei-coder.cn','某创业公司','CEO',4,1,'1985-03-11',1,'创业合作',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(8,'谢亦安','13801380005','xieyian@tanwei-coder.cn','','学生',2,1,'1967-11-14',1,'表哥',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(9,'程未央母亲','15800138001','mother@tanwei-coder.cn','','退休',2,1,'1965-05-20',1,'妈妈',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(10,'李四','13900139001','lisi@example.com','华为','工程师',5,2,'1990-05-15',0,'部门同事',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(11,'王五','13900139002','wangwu@example.com','','设计师',6,2,'1992-08-20',1,'好朋友',0,NULL,NULL,'2026-11-30 14:25:01','2026-11-30 14:26:14');
/*!40000 ALTER TABLE `contact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `contact_group`
--

DROP TABLE IF EXISTS `contact_group`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `contact_group` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  `sort_order` int NOT NULL DEFAULT '1',
  `user_id` bigint NOT NULL,
  `back_up` varchar(150) DEFAULT NULL COMMENT '预留扩展字段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_name` (`user_id`,`name`),
  CONSTRAINT `fk_group_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `contact_group`
--

LOCK TABLES `contact_group` WRITE;
/*!40000 ALTER TABLE `contact_group` DISABLE KEYS */;
INSERT INTO `contact_group` VALUES (1,'同事',1,1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(2,'家人',2,1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(3,'朋友',3,1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(4,'合作伙伴',4,1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(5,'同事',1,2,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01'),(6,'朋友',2,2,NULL,'2026-11-30 14:25:01','2026-11-30 14:25:01');
/*!40000 ALTER TABLE `contact_group` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sys_user`
--

DROP TABLE IF EXISTS `sys_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL,
  `password` varchar(100) NOT NULL,
  `nickname` varchar(50) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `role` varchar(10) NOT NULL DEFAULT 'USER',
  `status` tinyint NOT NULL DEFAULT '1',
  `back_up` varchar(150) DEFAULT NULL COMMENT '预留扩展字段',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sys_user`
--

LOCK TABLES `sys_user` WRITE;
/*!40000 ALTER TABLE `sys_user` DISABLE KEYS */;
INSERT INTO `sys_user` VALUES (1,'admin','$2a$10$K0zpEMtYJJQ.4uwL.Q1BhOrblrTK6Dqj8JmXAdtTr6vcT.cni1xYe','管理员','13800138000','admin@contact.com','ADMIN',1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00'),(2,'zhangsan','$2a$10$6CmE3Z51ERHbaMA/8wCKje9Lu.QA/d7RtsvfoJT0i1aGtkI/EzFz.','张三','13800138001','zhangsan@contact.com','USER',1,NULL,'2026-11-30 14:25:00','2026-11-30 14:25:00');
/*!40000 ALTER TABLE `sys_user` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-30 14:32:17
