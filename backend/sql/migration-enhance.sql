-- Migration: 增强版功能字段
-- 1. users: 学号、院系、专业
ALTER TABLE users ADD COLUMN student_no VARCHAR(30) DEFAULT NULL COMMENT '学号' AFTER username;
ALTER TABLE users ADD COLUMN department VARCHAR(100) DEFAULT NULL COMMENT '院系' AFTER phone;
ALTER TABLE users ADD COLUMN major VARCHAR(100) DEFAULT NULL COMMENT '专业' AFTER department;
ALTER TABLE users ADD UNIQUE KEY uk_student_no (student_no);

-- 2. activities: 报名时间、审核开关、签到token
ALTER TABLE activities ADD COLUMN registration_start_time DATETIME DEFAULT NULL COMMENT '报名开始时间' AFTER end_time;
ALTER TABLE activities ADD COLUMN registration_end_time DATETIME DEFAULT NULL COMMENT '报名截止时间' AFTER registration_start_time;
ALTER TABLE activities ADD COLUMN need_review TINYINT NOT NULL DEFAULT 0 COMMENT '是否需要审核 1是 0否' AFTER registration_end_time;
ALTER TABLE activities ADD COLUMN qr_token VARCHAR(64) DEFAULT NULL COMMENT '签到二维码token' AFTER need_review;

-- 3. registrations: 驳回原因
ALTER TABLE registrations ADD COLUMN reject_reason VARCHAR(500) DEFAULT NULL COMMENT '驳回原因' AFTER status;

-- 更新演示数据的学号
UPDATE users SET student_no='A00000001', department='学生会', major='系统管理员' WHERE username='admin';
UPDATE users SET student_no='2024010001', department='计算机学院', major='软件工程' WHERE username='student';
