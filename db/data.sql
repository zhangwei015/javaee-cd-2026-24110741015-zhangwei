-- ============================================================
-- 驾校学员预约与成绩管理系统 测试数据（至少 2 组，实际给 5 组以上）
-- 使用：mysql -u root -p driving_school < db/data.sql
-- 账号 admin / 123456（password 字段为 SHA-256 摘要，不存明文）
-- ============================================================
USE driving_school;

INSERT INTO sys_user (username, password, real_name, role) VALUES
('admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '张伟',   'ADMIN'),
('coach01', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '李国强', 'COACH');

INSERT INTO coach (name, phone, subject, daily_limit) VALUES
('李国强', '13800000001', '科目二', 4),
('王海峰', '13800000002', '科目三', 3),
('赵晓东', '13800000003', '科目二', 4);

INSERT INTO student (name, phone, license_type, status) VALUES
('陈晨',   '13900000001', 'C1', '在学'),
('刘洋',   '13900000002', 'C2', '在学'),
('周敏',   '13900000003', 'C1', '在学'),
('吴浩然', '13900000004', 'C1', '结业'),
('孙悦',   '13900000005', 'C2', '在学');

INSERT INTO score (student_id, subject, score_value, examiner) VALUES
(1, '科目一', 96, '张伟'),
(2, '科目一', 88, '张伟'),
(3, '科目二', 90, '李国强'),
(4, '科目三', 95, '王海峰');
