-- ============================================================
-- QRSignIn 二维码签到系统 - 数据库初始化脚本
-- 数据库: MySQL 5.7+/8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS qrsignin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE qrsignin;

-- 班级表
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    `name` VARCHAR(100) NOT NULL COMMENT '班级名称',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '班级描述',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级信息表';

-- 学生表
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '学生ID',
    `student_no` VARCHAR(20) NOT NULL COMMENT '学号',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `clazz_id` INT NOT NULL COMMENT '所属班级ID',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY `uk_student_no` (`student_no`),
    KEY `idx_clazz_id` (`clazz_id`),
    CONSTRAINT `fk_student_clazz` FOREIGN KEY (`clazz_id`) REFERENCES `clazz`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生信息表';

-- 签到会话表（一次签到活动对应一条记录）
DROP TABLE IF EXISTS `sign_in_session`;
CREATE TABLE `sign_in_session` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '签到会话ID',
    `title` VARCHAR(100) NOT NULL COMMENT '签到标题(如:第X次课)',
    `clazz_id` INT NOT NULL COMMENT '班级ID',
    `token` VARCHAR(64) NOT NULL COMMENT '签到令牌(用于二维码中的唯一标识,防伪造)',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '签到状态: 0-未开始, 1-进行中, 2-已结束',
    `start_time` DATETIME DEFAULT NULL COMMENT '签到开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '签到结束时间',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY `idx_clazz_id` (`clazz_id`),
    KEY `idx_token` (`token`),
    CONSTRAINT `fk_session_clazz` FOREIGN KEY (`clazz_id`) REFERENCES `clazz`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到会话表';

-- 签到记录表（学生每次签到对应一条记录）
DROP TABLE IF EXISTS `sign_in_record`;
CREATE TABLE `sign_in_record` (
    `id` INT AUTO_INCREMENT PRIMARY KEY COMMENT '签到记录ID',
    `session_id` INT NOT NULL COMMENT '签到会话ID',
    `student_id` INT NOT NULL COMMENT '学生ID',
    `sign_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '签到时间',
    `ip_address` VARCHAR(45) DEFAULT NULL COMMENT '签到IP地址',
    UNIQUE KEY `uk_session_student` (`session_id`, `student_id`),
    KEY `idx_session_id` (`session_id`),
    KEY `idx_student_id` (`student_id`),
    CONSTRAINT `fk_record_session` FOREIGN KEY (`session_id`) REFERENCES `sign_in_session`(`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_record_student` FOREIGN KEY (`student_id`) REFERENCES `student`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- ============================================================
-- 插入测试数据
-- ============================================================

-- 测试班级
INSERT INTO `clazz` (`name`, `description`) VALUES
('计算机2301班', '2023级计算机科学与技术1班'),
('计算机2302班', '2023级计算机科学与技术2班');

-- 测试学生
INSERT INTO `student` (`student_no`, `name`, `clazz_id`) VALUES
('2023010101', '张三', 1),
('2023010102', '李四', 1),
('2023010103', '王五', 1),
('2023010104', '赵六', 1),
('2023010105', '孙七', 1),
('2023010201', '周八', 2),
('2023010202', '吴九', 2),
('2023010203', '郑十', 2);
