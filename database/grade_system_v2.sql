-- ============================================================
-- 攀枝花学院学生成绩管理系统 - 数据库脚本 V2
-- MySQL 8.0+
-- ============================================================

DROP DATABASE IF EXISTS grade_system;
CREATE DATABASE grade_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grade_system;
SET NAMES utf8mb4;
SET character_set_client = utf8mb4;
SET character_set_connection = utf8mb4;

-- ============================================================
-- 1. 基础数据表
-- ============================================================

-- 1.1 管理员表
CREATE TABLE admin (
    admin_id VARCHAR(20) PRIMARY KEY COMMENT '管理员编号',
    admin_name VARCHAR(50) NOT NULL COMMENT '管理员姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    password VARCHAR(255) NOT NULL DEFAULT '123456' COMMENT '密码(BCrypt加密)',
    status VARCHAR(10) DEFAULT '正常' COMMENT '状态：正常/禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 1.2 教师表
CREATE TABLE teacher (
    teacher_id VARCHAR(20) PRIMARY KEY COMMENT '教师编号',
    teacher_name VARCHAR(50) NOT NULL COMMENT '教师姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    password VARCHAR(255) NOT NULL DEFAULT '123456' COMMENT '密码(BCrypt加密)',
    title VARCHAR(50) COMMENT '职称',
    department VARCHAR(50) COMMENT '所属院系',
    status VARCHAR(10) DEFAULT '正常' COMMENT '状态：正常/禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教师表';

-- 1.3 学生表
CREATE TABLE student (
    student_id VARCHAR(20) PRIMARY KEY COMMENT '学号',
    student_name VARCHAR(50) NOT NULL COMMENT '学生姓名',
    gender VARCHAR(10) COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    phone VARCHAR(20) COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    class_name VARCHAR(50) COMMENT '班级',
    major VARCHAR(50) COMMENT '专业',
    grade VARCHAR(20) COMMENT '年级',
    enrollment_year INT COMMENT '入学年份',
    address VARCHAR(200) COMMENT '地址',
    password VARCHAR(255) NOT NULL DEFAULT '123456' COMMENT '密码(BCrypt加密)',
    status VARCHAR(10) DEFAULT '正常' COMMENT '状态：正常/休学/退学/毕业',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 1.4 系统用户表（统一登录认证）
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    role VARCHAR(20) NOT NULL COMMENT '角色：ADMIN/TEACHER/STUDENT',
    ref_id VARCHAR(20) NOT NULL COMMENT '关联ID（admin_id/teacher_id/student_id）',
    status VARCHAR(10) DEFAULT '正常' COMMENT '状态：正常/禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 1.5 课程表
CREATE TABLE course (
    course_id VARCHAR(20) PRIMARY KEY COMMENT '课程编号',
    course_name VARCHAR(100) NOT NULL COMMENT '课程名称',
    credit DECIMAL(3,1) NOT NULL COMMENT '学分',
    course_hours INT COMMENT '学时',
    course_type VARCHAR(20) COMMENT '课程类型：专业课/公共课/选修课',
    department VARCHAR(50) COMMENT '开课院系',
    description TEXT COMMENT '课程描述',
    status VARCHAR(10) DEFAULT '正常' COMMENT '状态：正常/停用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='课程表';

-- 1.6 班级表
CREATE TABLE class_info (
    class_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '班级ID',
    class_name VARCHAR(50) NOT NULL UNIQUE COMMENT '班级名称',
    major VARCHAR(50) COMMENT '专业',
    grade VARCHAR(20) COMMENT '年级',
    teacher_id VARCHAR(20) COMMENT '班主任（教师编号）',
    student_count INT DEFAULT 0 COMMENT '学生人数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='班级表';

-- 1.7 授课表（教师-课程关系）
CREATE TABLE teaching (
    teaching_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '授课ID',
    teacher_id VARCHAR(20) NOT NULL COMMENT '教师编号',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    class_name VARCHAR(50) NOT NULL COMMENT '授课班级',
    class_time VARCHAR(100) COMMENT '上课时间',
    classroom VARCHAR(50) COMMENT '教室',
    status VARCHAR(20) DEFAULT '待确认' COMMENT '状态：待确认/已确认',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_teaching (teacher_id, course_id, semester, class_name),
    FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='授课表';

-- 1.8 选课表（学生-课程关系）
CREATE TABLE enrollment (
    enrollment_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '选课ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    teacher_id VARCHAR(20) COMMENT '授课教师',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    exam_type VARCHAR(20) DEFAULT '正常' COMMENT '考试类型：正常/补考/重修',
    is_retake TINYINT DEFAULT 0 COMMENT '是否重修：0否/1是',
    status VARCHAR(20) DEFAULT '已选' COMMENT '选课状态：已选/退选/通过/未通过',
    enrollment_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '选课时间',
    UNIQUE KEY uk_enrollment (student_id, course_id, semester),
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE,
    FOREIGN KEY (teacher_id) REFERENCES teacher(teacher_id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='选课表';

-- ============================================================
-- 2. 成绩核心表
-- ============================================================

-- 2.1 成绩主表
CREATE TABLE grade (
    grade_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '成绩ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    regular_score DECIMAL(5,2) DEFAULT 0 COMMENT '平时成绩(40%)',
    final_score DECIMAL(5,2) COMMENT '期末成绩(60%)',
    total_score DECIMAL(5,2) COMMENT '总成绩',
    grade_level VARCHAR(10) COMMENT '等级：优秀/良好/中等/及格/不及格',
    is_absent TINYINT DEFAULT 0 COMMENT '是否缺考：0否/1是',
    is_deferred TINYINT DEFAULT 0 COMMENT '是否缓考：0否/1是',
    absent_reason VARCHAR(200) COMMENT '缺考/缓考原因',
    audit_status VARCHAR(20) DEFAULT '草稿' COMMENT '审核状态：草稿/待审核/已通过/已退回',
    is_archived TINYINT DEFAULT 0 COMMENT '是否归档：0否/1是',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_grade (student_id, course_id, semester),
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩主表';

-- 2.2 成绩审核日志表
CREATE TABLE grade_audit_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    grade_id BIGINT NOT NULL COMMENT '成绩ID',
    operator_id VARCHAR(20) NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人姓名',
    action VARCHAR(20) NOT NULL COMMENT '操作：提交审核/审核通过/审核退回',
    comment VARCHAR(500) COMMENT '审核意见',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (grade_id) REFERENCES grade(grade_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩审核日志表';

-- 2.3 成绩异动申请表
CREATE TABLE grade_change_request (
    request_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    grade_id BIGINT NOT NULL COMMENT '成绩ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学生学号',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    request_type VARCHAR(20) NOT NULL COMMENT '申请类型：成绩复核/成绩修改',
    reason VARCHAR(500) COMMENT '申请原因',
    attachment_path VARCHAR(200) COMMENT '佐证材料路径',
    status VARCHAR(20) DEFAULT '待审核' COMMENT '状态：待审核/教师已审核/已通过/已驳回',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (grade_id) REFERENCES grade(grade_id) ON DELETE CASCADE,
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩异动申请表';

-- 2.4 成绩异动日志表
CREATE TABLE grade_change_log (
    change_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '变更ID',
    grade_id BIGINT NOT NULL COMMENT '成绩ID',
    request_id BIGINT COMMENT '关联申请ID',
    change_type VARCHAR(20) NOT NULL COMMENT '变更类型：成绩修改',
    old_total_score DECIMAL(5,2) COMMENT '修改前总成绩',
    new_total_score DECIMAL(5,2) COMMENT '修改后总成绩',
    old_grade_level VARCHAR(10) COMMENT '修改前等级',
    new_grade_level VARCHAR(10) COMMENT '修改后等级',
    change_reason VARCHAR(500) COMMENT '变更原因',
    operator_id VARCHAR(20) NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人姓名',
    approver_id VARCHAR(20) COMMENT '审批人ID',
    approver_name VARCHAR(50) COMMENT '审批人姓名',
    approved TINYINT DEFAULT 0 COMMENT '是否审批通过：0否/1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (grade_id) REFERENCES grade(grade_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='成绩异动日志表';

-- ============================================================
-- 3. 归档与预警表
-- ============================================================

-- 3.1 归档记录表
CREATE TABLE archive_record (
    archive_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '归档ID',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    archive_name VARCHAR(100) NOT NULL COMMENT '归档名称',
    total_students INT DEFAULT 0 COMMENT '归档学生数',
    total_courses INT DEFAULT 0 COMMENT '归档课程数',
    operator_id VARCHAR(20) NOT NULL COMMENT '操作人ID',
    operator_name VARCHAR(50) NOT NULL COMMENT '操作人姓名',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '归档时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档记录表';

-- 3.2 学业预警表
CREATE TABLE academic_warning (
    warning_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '预警ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学生学号',
    semester VARCHAR(20) NOT NULL COMMENT '学期',
    warning_type VARCHAR(30) NOT NULL COMMENT '预警类型：单科不及格/多科挂科/绩点过低/缺勤过多',
    warning_level VARCHAR(10) DEFAULT '一般' COMMENT '预警等级：一般/严重/特别严重',
    description VARCHAR(500) COMMENT '预警描述',
    failed_courses INT DEFAULT 0 COMMENT '不及格课程数',
    gpa DECIMAL(4,2) COMMENT '当前绩点',
    status VARCHAR(20) DEFAULT '未处理' COMMENT '状态：未处理/已处理/已解除',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学业预警表';

-- 3.3 系统通知表
CREATE TABLE notification (
    notification_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
    receiver_id VARCHAR(20) NOT NULL COMMENT '接收人ID',
    receiver_role VARCHAR(20) NOT NULL COMMENT '接收人角色：ADMIN/TEACHER/STUDENT',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    notification_type VARCHAR(30) NOT NULL COMMENT '通知类型：成绩发布/学业预警/审核通知/系统通知',
    related_id BIGINT COMMENT '关联业务ID',
    is_read TINYINT DEFAULT 0 COMMENT '是否已读：0否/1是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_receiver (receiver_id, receiver_role, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';

-- 3.4 补考/重修表
CREATE TABLE retake_exam (
    retake_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '补考ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学生学号',
    course_id VARCHAR(20) NOT NULL COMMENT '课程编号',
    semester VARCHAR(20) NOT NULL COMMENT '原学期',
    retake_semester VARCHAR(20) NOT NULL COMMENT '补考/重修学期',
    retake_type VARCHAR(20) NOT NULL COMMENT '类型：补考/重修',
    regular_score DECIMAL(5,2) COMMENT '平时成绩',
    final_score DECIMAL(5,2) COMMENT '期末成绩',
    total_score DECIMAL(5,2) COMMENT '总成绩',
    grade_level VARCHAR(10) COMMENT '等级',
    status VARCHAR(20) DEFAULT '报名中' COMMENT '状态：报名中/已录入/已通过/未通过',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES course(course_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='补考/重修表';

-- 3.5 毕业审核表
CREATE TABLE graduation_check (
    check_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '审核ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学生学号',
    total_credits DECIMAL(5,1) DEFAULT 0 COMMENT '已修总学分',
    required_credits DECIMAL(5,1) DEFAULT 0 COMMENT '应修总学分',
    core_courses_pass TINYINT DEFAULT 0 COMMENT '核心课程是否达标：0否/1是',
    gpa DECIMAL(4,2) COMMENT '总绩点',
    min_gpa DECIMAL(4,2) DEFAULT 2.0 COMMENT '最低绩点要求',
    is_qualified TINYINT DEFAULT 0 COMMENT '是否合格：0否/1是',
    failed_courses VARCHAR(500) COMMENT '未通过课程',
    check_status VARCHAR(20) DEFAULT '待审核' COMMENT '审核状态：待审核/已通过/未通过',
    check_comment VARCHAR(500) COMMENT '审核意见',
    check_time DATETIME COMMENT '审核时间',
    operator_id VARCHAR(20) COMMENT '审核人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_student (student_id),
    FOREIGN KEY (student_id) REFERENCES student(student_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='毕业审核表';

-- ============================================================
-- 4. 测试数据
-- ============================================================

-- 4.1 管理员
INSERT INTO admin (admin_id, admin_name, gender, phone, email, password) VALUES
('A001', '系统管理员', '男', '13900139000', 'admin@pzhu.edu.cn', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi');

-- 4.2 教师
INSERT INTO teacher (teacher_id, teacher_name, gender, phone, email, password, title, department) VALUES
('T001', '张教授', '男', '13800138001', 'zhang@pzhu.edu.cn', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '教授', '计算机学院'),
('T002', '李老师', '女', '13800138002', 'li@pzhu.edu.cn', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '副教授', '计算机学院'),
('T003', '王老师', '男', '13800138003', 'wang@pzhu.edu.cn', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '讲师', '数学学院');

-- 4.3 学生
INSERT INTO student (student_id, student_name, gender, birth_date, phone, email, class_name, major, grade, enrollment_year, address, password) VALUES
('S001', '张三', '男', '2000-01-15', '13900139001', 'zhangsan@student.edu', '计算机2021-1班', '计算机科学与技术', '2021级', 2021, '北京市海淀区', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi'),
('S002', '李四', '女', '2000-03-20', '13900139002', 'lisi@student.edu', '计算机2021-1班', '计算机科学与技术', '2021级', 2021, '上海市浦东区', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi'),
('S003', '王五', '男', '2000-05-10', '13900139003', 'wangwu@student.edu', '计算机2021-2班', '计算机科学与技术', '2021级', 2021, '广州市天河区', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi'),
('S004', '赵六', '女', '2000-07-25', '13900139004', 'zhaoliu@student.edu', '计算机2021-2班', '计算机科学与技术', '2021级', 2021, '深圳市南山区', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi'),
('S005', '孙七', '男', '2000-09-30', '13900139005', 'sunqi@student.edu', '计算机2021-1班', '计算机科学与技术', '2021级', 2021, '成都市武侯区', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi');

-- 4.4 系统用户（统一登录）
-- 默认密码：123456（BCrypt加密）
INSERT INTO sys_user (username, password, real_name, role, ref_id) VALUES
('admin', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '系统管理员', 'ADMIN', 'A001'),
('T001', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '张教授', 'TEACHER', 'T001'),
('T002', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '李老师', 'TEACHER', 'T002'),
('T003', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '王老师', 'TEACHER', 'T003'),
('S001', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '张三', 'STUDENT', 'S001'),
('S002', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '李四', 'STUDENT', 'S002'),
('S003', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '王五', 'STUDENT', 'S003'),
('S004', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '赵六', 'STUDENT', 'S004'),
('S005', '$2a$10$ozhs.jF40mXAvMct2ZQXiO5b694bXejz7xTFpTpbpLNYI0kG4nTsi', '孙七', 'STUDENT', 'S005');

-- 4.5 班级
INSERT INTO class_info (class_name, major, grade, teacher_id, student_count) VALUES
('计算机2021-1班', '计算机科学与技术', '2021级', 'T001', 3),
('计算机2021-2班', '计算机科学与技术', '2021级', 'T002', 2);

-- 4.6 课程
INSERT INTO course (course_id, course_name, credit, course_hours, course_type, department, description) VALUES
('C001', 'Java程序设计', 4.0, 64, '专业课', '计算机学院', 'Java编程语言基础与进阶'),
('C002', '数据库原理', 3.0, 48, '专业课', '计算机学院', '数据库系统原理与应用'),
('C003', '数据结构', 4.0, 64, '专业课', '计算机学院', '数据结构与算法分析'),
('C004', '高等数学', 5.0, 80, '公共课', '数学学院', '高等数学基础'),
('C005', '大学英语', 4.0, 64, '公共课', '外国语学院', '大学英语综合');

-- 4.7 授课
INSERT INTO teaching (teacher_id, course_id, semester, class_name, class_time, classroom, status) VALUES
('T001', 'C001', '2024-2025-1', '计算机2021-1班', '周一 8:00-10:00', '教学楼A101', '已确认'),
('T001', 'C001', '2024-2025-1', '计算机2021-2班', '周三 8:00-10:00', '教学楼A102', '已确认'),
('T002', 'C002', '2024-2025-1', '计算机2021-1班', '周三 10:00-12:00', '教学楼B201', '已确认'),
('T002', 'C002', '2024-2025-1', '计算机2021-2班', '周五 10:00-12:00', '教学楼B202', '已确认'),
('T003', 'C004', '2024-2025-1', '计算机2021-1班', '周四 8:00-10:00', '教学楼C101', '已确认'),
('T003', 'C004', '2024-2025-1', '计算机2021-2班', '周四 10:00-12:00', '教学楼C102', '已确认');

-- 4.8 选课
INSERT INTO enrollment (student_id, course_id, teacher_id, semester, exam_type, is_retake, status) VALUES
('S001', 'C001', 'T001', '2024-2025-1', '正常', 0, '已选'),
('S001', 'C002', 'T002', '2024-2025-1', '正常', 0, '已选'),
('S001', 'C004', 'T003', '2024-2025-1', '正常', 0, '已选'),
('S002', 'C001', 'T001', '2024-2025-1', '正常', 0, '已选'),
('S002', 'C002', 'T002', '2024-2025-1', '正常', 0, '已选'),
('S002', 'C004', 'T003', '2024-2025-1', '正常', 0, '已选'),
('S003', 'C001', 'T001', '2024-2025-1', '正常', 0, '已选'),
('S003', 'C002', 'T002', '2024-2025-1', '正常', 0, '已选'),
('S004', 'C001', 'T001', '2024-2025-1', '正常', 0, '已选'),
('S004', 'C002', 'T002', '2024-2025-1', '正常', 0, '已选'),
('S005', 'C001', 'T001', '2024-2025-1', '正常', 0, '已选'),
('S005', 'C004', 'T003', '2024-2025-1', '正常', 0, '已选');

-- 4.9 成绩（示例数据 - 已审核归档）
INSERT INTO grade (student_id, course_id, semester, regular_score, final_score, total_score, grade_level, audit_status, is_archived) VALUES
('S001', 'C001', '2024-2025-1', 85, 78, 80.8, '良好', '已通过', 1),
('S001', 'C002', '2024-2025-1', 90, 88, 88.8, '良好', '已通过', 1),
('S001', 'C004', '2024-2025-1', 75, 82, 79.2, '中等', '已通过', 1),
('S002', 'C001', '2024-2025-1', 92, 95, 93.8, '优秀', '已通过', 1),
('S002', 'C002', '2024-2025-1', 88, 90, 89.2, '优秀', '已通过', 1),
('S002', 'C004', '2024-2025-1', 70, 65, 67.0, '及格', '已通过', 1),
('S003', 'C001', '2024-2025-1', 60, 55, 57.0, '不及格', '已通过', 1),
('S003', 'C002', '2024-2025-1', 78, 72, 74.4, '中等', '已通过', 1),
('S004', 'C001', '2024-2025-1', 95, 92, 93.2, '优秀', '已通过', 1);

-- 4.10 归档记录
INSERT INTO archive_record (semester, archive_name, total_students, total_courses, operator_id, operator_name) VALUES
('2024-2025-1', '2024-2025学年第一学期成绩归档', 4, 3, 'A001', '系统管理员');
