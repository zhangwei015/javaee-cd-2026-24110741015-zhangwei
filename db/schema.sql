-- ============================================================
-- 驾校学员预约与成绩管理系统 数据库初始化脚本
-- 适用：MySQL 8.0 / 字符集 utf8mb4
-- 使用：mysql -u root -p < db/schema.sql
-- ============================================================
DROP DATABASE IF EXISTS driving_school;
CREATE DATABASE driving_school DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE driving_school;

-- 登录账号表：密码存储 SHA-256 十六进制摘要，不存明文
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '登录名',
    password    CHAR(64)     NOT NULL COMMENT 'SHA-256 摘要',
    real_name   VARCHAR(32)  NOT NULL COMMENT '姓名',
    role        VARCHAR(16)  NOT NULL DEFAULT 'ADMIN' COMMENT '角色：ADMIN/COACH',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统账号';

-- 教练表
CREATE TABLE coach (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(32) NOT NULL COMMENT '教练姓名',
    phone       CHAR(11)    NOT NULL COMMENT '手机号',
    subject     VARCHAR(8)  NOT NULL DEFAULT '科目二' COMMENT '教学科目',
    daily_limit INT         NOT NULL DEFAULT 4 COMMENT '每日最大预约人数',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_coach_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练';

-- 学员表
CREATE TABLE student (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    name         VARCHAR(32) NOT NULL COMMENT '学员姓名',
    phone        CHAR(11)    NOT NULL COMMENT '手机号',
    license_type VARCHAR(8)  NOT NULL DEFAULT 'C1' COMMENT '报考车型：C1/C2',
    status       VARCHAR(16) NOT NULL DEFAULT '在学' COMMENT '状态：在学/结业',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_student_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员';

-- 预约表：一个学员同一时间只能有一条有效预约
CREATE TABLE appointment (
    id           BIGINT      NOT NULL AUTO_INCREMENT,
    student_id   BIGINT      NOT NULL,
    coach_id     BIGINT      NOT NULL,
    appoint_time DATETIME    NOT NULL COMMENT '预约练车时间',
    status       VARCHAR(16) NOT NULL DEFAULT '已预约' COMMENT '状态：已预约/已完成/已取消',
    create_time  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_appoint_time (appoint_time),
    KEY idx_student (student_id),
    CONSTRAINT fk_app_student FOREIGN KEY (student_id) REFERENCES student (id),
    CONSTRAINT fk_app_coach FOREIGN KEY (coach_id) REFERENCES coach (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='练车预约';

-- 成绩表：记录录入人与录入时间，满足"成绩修改需留痕"的业务规则
CREATE TABLE score (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    student_id  BIGINT      NOT NULL,
    subject     VARCHAR(8)  NOT NULL COMMENT '科目：科目一~科目四',
    score_value INT         NOT NULL COMMENT '分数 0-100',
    examiner    VARCHAR(32) NOT NULL COMMENT '录入人',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_score_student (student_id),
    CONSTRAINT fk_score_student FOREIGN KEY (student_id) REFERENCES student (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='考试成绩';
