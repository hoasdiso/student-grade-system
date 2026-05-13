# 攀枝花学院学生成绩管理系统

基于 Spring Boot 3 + Thymeleaf + MyBatis-Plus 的学生成绩管理系统。

## 技术栈

| 技术 | 版本 |
|------|------|
| Java | 17 |
| Spring Boot | 3.2.5 |
| MyBatis-Plus | 3.5.7 |
| MySQL | 8.0 |
| Thymeleaf | 3.1.2 |
| Spring Security | 6.2.4 |
| ECharts | 5.4.3 |
| Apache POI | 5.2.5 |
| Maven | 3.9+ |

## 系统功能

### 三大角色

| 角色 | 说明 |
|------|------|
| 管理员 (admin) | 用户管理、课程管理、成绩审核、统计报表、归档管理、毕业审核、学业预警 |
| 教师 (T001-T003) | 授课任务、成绩录入与提交、成绩查看、复核处理、课程统计、补考录入 |
| 学生 (S001-S005) | 成绩查询(含图表)、成绩单打印、成绩复核申请、系统通知 |

### 九大模块

1. **用户与权限管理** — 教师/学生账号管理，角色权限控制
2. **课程与教学任务** — 课程管理、班级管理、教师授课分配
3. **成绩录入与审核** — 按课程录入成绩（平时40%+期末60%），提交管理员审核
4. **成绩查询与显示** — 学生查成绩、ECharts柱状图展示、成绩单打印
5. **统计与报表** — 课程成绩分布统计（平均分/最高最低/及格率/分数段）
6. **归档与追溯** — 学期成绩批量归档，历史成绩查询
7. **成绩异动** — 学生提交复核申请→教师初审→管理员终审
8. **学业预警** — 自动统计不及格课程，生成预警记录
9. **毕业审核** — 统计已修学分和平均绩点，批量审核毕业资格

## 快速启动

### 环境要求

- JDK 17+
- Maven 3.9+
- MySQL 8.0
- 操作系统：Windows / Linux / macOS

### 启动步骤

**方式一：一键启动（Windows）**

双击 `start.bat`，自动完成数据库初始化和应用启动。

**方式二：手动启动**

```bash
# 1. 创建数据库并导入数据
mysql -u root -proot < database/grade_system_v2.sql --default-character-set=utf8mb4

# 2. 启动应用
mvn spring-boot:run

# 3. 访问系统
# http://localhost:8080
```

### 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 管理员 |
| T001 | 123456 | 教师 |
| T002 | 123456 | 教师 |
| T003 | 123456 | 教师 |
| S001 | 123456 | 学生 |
| S002 | 123456 | 学生 |
| S003 | 123456 | 学生 |
| S004 | 123456 | 学生 |
| S005 | 123456 | 学生 |

## 页面一览

### 管理员端（11页）

| 页面 | 路由 | 功能 |
|------|------|------|
| 控制台 | `/admin/dashboard` | 系统概览 + ECharts统计图表 |
| 用户管理 | `/admin/user/list` | 教师/学生管理，增删改查，密码重置 |
| 课程管理 | `/admin/course/list` | 课程 CRUD |
| 班级管理 | `/admin/class/list` | 班级管理，班主任分配 |
| 成绩审核 | `/admin/grade/audit` | 待审核成绩通过/退回 |
| 成绩查询 | `/admin/grade/query` | 多维度查询成绩 |
| 统计面板 | `/admin/stats/dashboard` | 成绩分布饼图 + 课程对比柱状图 |
| 归档管理 | `/admin/archive/list` | 按学期归档成绩 |
| 变更审批 | `/admin/grade/change-approve` | 异动申请最终审批 |
| 毕业审核 | `/admin/graduation/list` | 学分/GPA统计，批量毕业审核 |
| 学业预警 | `/admin/warning/list` | 不及格学生预警列表 |

### 教师端（7页）

| 页面 | 路由 | 功能 |
|------|------|------|
| 工作台 | `/teacher/dashboard` | 教学任务概览 |
| 授课列表 | `/teacher/teaching/list` | 查看和确认授课任务 |
| 成绩录入 | `/teacher/grade/entry` | 按学生录入平时+期末成绩 |
| 成绩查看 | `/teacher/grade/course` | 查看已录入成绩 |
| 复核处理 | `/teacher/grade/change-review` | 审核学生复核申请 |
| 课程统计 | `/teacher/stats/course` | ECharts课程成绩分布图 |
| 补考录入 | `/teacher/retake/list` | 补考/重修成绩录入 |

### 学生端（5页）

| 页面 | 路由 | 功能 |
|------|------|------|
| 学生中心 | `/student/dashboard` | 个人成绩概览 + 雷达图 |
| 成绩查询 | `/student/grade/list` | 按学期筛选 + ECharts柱状图 |
| 成绩单 | `/student/grade/transcript` | 打印格式成绩单 |
| 成绩复核 | `/student/grade/change-request` | 提交复核申请 + 历史记录 |
| 系统通知 | `/student/notification/list` | 系统通知列表，自动标记已读 |

## 数据库

- 数据库名：`grade_system`
- SQL脚本：`database/grade_system_v2.sql`（17张表 + 测试数据）
- 表清单：sys_user, admin, teacher, student, course, class_info, teaching, enrollment, grade, grade_audit_log, grade_change_request, grade_change_log, archive_record, academic_warning, notification, retake_exam, graduation_check

## 成绩计算规则

```
总成绩 = 平时成绩 × 40% + 期末成绩 × 60%

等级划分：
  优秀：total >= 90
  良好：80 <= total < 90
  中等：70 <= total < 80
  及格：60 <= total < 70
  不及格：total < 60

绩点计算：
  优秀 → 4.0，良好 → 3.5，中等 → 3.0，及格 → 2.0，不及格 → 0.0
```
