-- =============================================
-- 学生会官方活动报名系统 - 数据库初始化脚本
-- 数据库: student_activity
-- 测试账号: admin / 123456, student / 123456
-- =============================================

CREATE DATABASE IF NOT EXISTS student_activity
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE student_activity;

-- ----------------------------
-- 用户表
-- ----------------------------
DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username      VARCHAR(50)     NOT NULL                COMMENT '用户名',
    password      VARCHAR(255)    NOT NULL                COMMENT '密码(BCrypt加密)',
    nickname      VARCHAR(50)     DEFAULT NULL            COMMENT '昵称',
    email         VARCHAR(100)    DEFAULT NULL            COMMENT '邮箱',
    phone         VARCHAR(20)     DEFAULT NULL            COMMENT '手机号',
    avatar        VARCHAR(255)    DEFAULT NULL            COMMENT '头像URL',
    role          VARCHAR(20)     NOT NULL DEFAULT 'student' COMMENT '角色: admin/student',
    status        TINYINT         NOT NULL DEFAULT 1      COMMENT '状态: 1正常 0禁用',
    created_at    DATETIME        DEFAULT NULL            COMMENT '创建时间',
    updated_at    DATETIME        DEFAULT NULL            COMMENT '更新时间',
    deleted       TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除: 0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

-- ----------------------------
-- 活动表
-- ----------------------------
DROP TABLE IF EXISTS activities;
CREATE TABLE activities (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '活动ID',
    title                 VARCHAR(200)    NOT NULL                COMMENT '活动标题',
    description           TEXT            DEFAULT NULL            COMMENT '活动描述',
    category              VARCHAR(50)     DEFAULT NULL            COMMENT '活动分类',
    location              VARCHAR(200)    DEFAULT NULL            COMMENT '活动地点',
    start_time            DATETIME        DEFAULT NULL            COMMENT '开始时间',
    end_time              DATETIME        DEFAULT NULL            COMMENT '结束时间',
    max_participants      INT             DEFAULT NULL            COMMENT '最大参与人数',
    current_participants  INT             NOT NULL DEFAULT 0      COMMENT '当前报名人数',
    cover_image           VARCHAR(255)    DEFAULT NULL            COMMENT '封面图片URL',
    organizer_id          BIGINT          DEFAULT NULL            COMMENT '组织者用户ID',
    status                VARCHAR(20)     NOT NULL DEFAULT 'upcoming' COMMENT '状态: upcoming/ongoing/ended/cancelled',
    created_at            DATETIME        DEFAULT NULL            COMMENT '创建时间',
    updated_at            DATETIME        DEFAULT NULL            COMMENT '更新时间',
    deleted               TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_status (status),
    KEY idx_category (category),
    KEY idx_start_time (start_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='活动表';

-- ----------------------------
-- 报名表
-- ----------------------------
DROP TABLE IF EXISTS registrations;
CREATE TABLE registrations (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '报名ID',
    activity_id   BIGINT UNSIGNED NOT NULL                COMMENT '活动ID',
    user_id       BIGINT UNSIGNED NOT NULL                COMMENT '用户ID',
    remark        VARCHAR(500)    DEFAULT NULL            COMMENT '备注',
    status        VARCHAR(20)     NOT NULL DEFAULT 'registered' COMMENT '状态: registered/checked_in/cancelled',
    checkin_time  DATETIME        DEFAULT NULL            COMMENT '签到时间',
    created_at    DATETIME        DEFAULT NULL            COMMENT '创建时间',
    updated_at    DATETIME        DEFAULT NULL            COMMENT '更新时间',
    deleted       TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_activity_user (activity_id, user_id, deleted),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='报名表';

-- ----------------------------
-- 公告表
-- ----------------------------
DROP TABLE IF EXISTS notifications;
CREATE TABLE notifications (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '公告ID',
    title         VARCHAR(200)    NOT NULL                COMMENT '公告标题',
    content       TEXT            DEFAULT NULL            COMMENT '公告内容',
    type          VARCHAR(20)     NOT NULL DEFAULT 'info' COMMENT '类型: info/warning/important',
    creator_id    BIGINT          DEFAULT NULL            COMMENT '创建者用户ID',
    created_at    DATETIME        DEFAULT NULL            COMMENT '创建时间',
    updated_at    DATETIME        DEFAULT NULL            COMMENT '更新时间',
    deleted       TINYINT         NOT NULL DEFAULT 0      COMMENT '逻辑删除',
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT ='公告表';

-- ----------------------------
-- 测试数据
-- ----------------------------

-- 管理员账号: 明文 admin / 123456
INSERT INTO users (username, password, nickname, email, phone, role, status, created_at, updated_at, deleted)
VALUES ('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', 'admin@example.com', '13800000000', 'admin', 1, NOW(), NOW(), 0);

-- 普通学生账号: 明文 student / 123456
INSERT INTO users (username, password, nickname, email, phone, role, status, created_at, updated_at, deleted)
VALUES ('student', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '小明同学', 'student@example.com', '13900000000', 'student', 1, NOW(), NOW(), 0);

-- 活动数据 (6条)
INSERT INTO activities (title, description, category, location, start_time, end_time, max_participants, current_participants, organizer_id, status, created_at, updated_at, deleted) VALUES
('2026年春季运动会', '一年一度的校园春季运动会，欢迎全体师生积极参与，展现青春活力！', '体育', '学校体育场', '2026-04-15 08:00:00', '2026-04-17 18:00:00', 500, 128, 1, 'upcoming', NOW(), NOW(), 0),
('技术分享会 - SpringBoot实战', '邀请资深工程师分享 SpringBoot 3.x 开发实战经验，包含项目架构、性能优化等内容。', '学术', '教学楼A301', '2026-03-20 14:00:00', '2026-03-20 17:00:00', 100, 56, 1, 'upcoming', NOW(), NOW(), 0),
('校园歌手大赛', '校园歌手大赛决赛之夜，十强选手巅峰对决！', '文艺', '学校大礼堂', '2026-03-25 19:00:00', '2026-03-25 22:00:00', 800, 432, 1, 'upcoming', NOW(), NOW(), 0),
('志愿者公益活动 - 敬老院探访', '组织志愿者前往敬老院开展爱心探访活动，传递温暖与关怀。', '公益', '阳光敬老院', '2026-03-15 09:00:00', '2026-03-15 16:00:00', 50, 50, 1, 'ongoing', NOW(), NOW(), 0),
('创新创业大赛启动仪式', '校创新创业大赛正式启动，欢迎有志于创新创业的同学踊跃报名！', '竞赛', '创新创业中心', '2026-02-28 10:00:00', '2026-02-28 12:00:00', 200, 200, 1, 'ended', NOW(), NOW(), 0),
('电影之夜 - 《流浪地球3》观影会', '学生会组织的周末电影之夜，免费观看最新科幻大片！', '娱乐', '学生活动中心', '2026-03-22 19:30:00', '2026-03-22 21:30:00', 300, 89, 1, 'upcoming', NOW(), NOW(), 0);

-- 公告数据
INSERT INTO notifications (title, content, type, creator_id, created_at, updated_at, deleted) VALUES
('系统上线通知', '学生会官方活动报名系统正式上线！欢迎广大同学使用。如有问题请联系管理员。', 'important', 1, NOW(), NOW(), 0),
('活动报名流程说明', '请同学们在活动开始前完成报名，活动当天凭报名记录到场签到。取消报名请提前操作。', 'info', 1, NOW(), NOW(), 0),
('春季运动会筹备通知', '春季运动会各项筹备工作已启动，请各学院积极组织参赛队伍。', 'warning', 1, NOW(), NOW(), 0);
