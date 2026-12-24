-- =============================================================
-- 驾校学员预约与成绩管理系统 · MySQL8 初始化脚本
-- 基线：JavaEE8 / javax.servlet / Tomcat9 / MySQL8
-- 用法：先建库，再执行本脚本导入表结构与测试数据
-- =============================================================

CREATE DATABASE IF NOT EXISTS driving_school DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE driving_school;

-- 用户表（管理员 / 教练 / 学员统一账号）
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password   VARCHAR(100) NOT NULL COMMENT '登录密码',
    real_name  VARCHAR(50)  COMMENT '姓名',
    phone      VARCHAR(20)  COMMENT '联系电话',
    role       VARCHAR(20)  NOT NULL COMMENT '角色：ADMIN / COACH / STUDENT',
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 教练表
DROP TABLE IF EXISTS coach;
CREATE TABLE coach (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    user_id             INT NOT NULL COMMENT '关联 sys_user.id',
    license_type        VARCHAR(10)  COMMENT '准驾车型，如 C1/C2',
    years_of_experience INT COMMENT '教龄（年）'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教练表';

-- 学员表
DROP TABLE IF EXISTS student;
CREATE TABLE student (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    user_id         INT NOT NULL COMMENT '关联 sys_user.id',
    student_no      VARCHAR(20)  COMMENT '学号/学员编号',
    id_card         VARCHAR(20)  COMMENT '身份证号',
    emergency_phone VARCHAR(20)  COMMENT '紧急联系电话'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学员表';

-- 预约表
DROP TABLE IF EXISTS appointment;
CREATE TABLE appointment (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    student_id  INT NOT NULL COMMENT '预约学员，关联 student.id',
    coach_id    INT NOT NULL COMMENT '授课教练，关联 coach.id',
    appoint_date DATE COMMENT '预约日期',
    time_slot   VARCHAR(20) COMMENT '时段，如 上午/下午/晚上',
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/CONFIRMED/REJECTED',
    created_at  DATETIME COMMENT '预约创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 成绩表
DROP TABLE IF EXISTS score;
CREATE TABLE score (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL COMMENT '学员，关联 student.id',
    coach_id   INT NOT NULL COMMENT '教练，关联 coach.id',
    subject    VARCHAR(30) COMMENT '科目，如 科目一/科目二/科目三',
    score_value INT COMMENT '成绩（0-100）',
    exam_date  DATE COMMENT '考试日期',
    status     VARCHAR(20) COMMENT '状态：PASS/FAIL'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩表';

-- -------------------- 测试数据 --------------------
INSERT INTO sys_user (username, password, real_name, phone, role) VALUES
('admin',    '123456', '超级管理员', '13800000000', 'ADMIN'),
('coach1',   '123456', '张教练',     '13900000001', 'COACH'),
('student1', '123456', '李小明',     '13700000001', 'STUDENT'),
('student2', '123456', '王小红',     '13700000002', 'STUDENT');

INSERT INTO coach (user_id, license_type, years_of_experience) VALUES
(2, 'C1', 8);

INSERT INTO student (user_id, student_no, id_card, emergency_phone) VALUES
(3, '2024001', '530100200001010011', '13700000001'),
(4, '2024002', '530100200001010022', '13700000002');

INSERT INTO appointment (student_id, coach_id, appoint_date, time_slot, status, created_at) VALUES
(1, 1, '2026-12-05', '上午', 'PENDING', NOW()),
(2, 1, '2026-12-06', '下午', 'CONFIRMED', NOW());

INSERT INTO score (student_id, coach_id, subject, score_value, exam_date, status) VALUES
(1, 1, '科目一', 92, '2026-11-20', 'PASS'),
(2, 1, '科目一', 58, '2026-11-21', 'FAIL');
