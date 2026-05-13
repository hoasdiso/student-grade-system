package com.pzhu.grade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pzhu.grade.common.Result;
import com.pzhu.grade.entity.*;
import com.pzhu.grade.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired private SysUserMapper sysUserMapper;
    @Autowired private AdminMapper adminMapper;
    @Autowired private TeacherMapper teacherMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private ClassInfoMapper classInfoMapper;
    @Autowired private TeachingMapper teachingMapper;
    @Autowired private GradeMapper gradeMapper;
    @Autowired private GradeAuditLogMapper gradeAuditLogMapper;
    @Autowired private GradeChangeRequestMapper gradeChangeRequestMapper;
    @Autowired private GradeChangeLogMapper gradeChangeLogMapper;
    @Autowired private GraduationCheckMapper graduationCheckMapper;
    @Autowired private ArchiveRecordMapper archiveRecordMapper;
    @Autowired private PasswordEncoder passwordEncoder;

    // ========= 仪表盘 =========
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        model.addAttribute("studentCount", studentMapper.selectCount(null));
        model.addAttribute("teacherCount", teacherMapper.selectCount(null));
        model.addAttribute("courseCount", courseMapper.selectCount(null));
        model.addAttribute("pendingCount",
            gradeMapper.selectCount(new LambdaQueryWrapper<Grade>().eq(Grade::getAuditStatus, "待审核")));
        return "admin/dashboard";
    }

    // ========= 用户管理 =========
    @GetMapping("/user/list")
    public String userList(Model model) {
        // 教师列表
        List<Teacher> teachers = teacherMapper.selectList(null);
        // 学生列表
        List<Student> students = studentMapper.selectList(null);
        model.addAttribute("teachers", teachers);
        model.addAttribute("students", students);
        return "admin/user_list";
    }

    @ResponseBody
    @PostMapping("/teacher/add")
    public Result<?> addTeacher(Teacher teacher) {
        teacher.setPassword(passwordEncoder.encode("123456"));
        teacherMapper.insert(teacher);
        // 同步创建系统用户
        SysUser sysUser = new SysUser();
        sysUser.setUsername(teacher.getTeacherId());
        sysUser.setPassword(teacher.getPassword());
        sysUser.setRealName(teacher.getTeacherName());
        sysUser.setRole("TEACHER");
        sysUser.setRefId(teacher.getTeacherId());
        sysUserMapper.insert(sysUser);
        return Result.success("添加成功");
    }

    @ResponseBody
    @PostMapping("/teacher/edit")
    public Result<?> editTeacher(Teacher teacher) {
        teacherMapper.updateById(teacher);
        return Result.success("修改成功");
    }

    @ResponseBody
    @PostMapping("/student/add")
    public Result<?> addStudent(Student student) {
        student.setPassword(passwordEncoder.encode("123456"));
        studentMapper.insert(student);
        SysUser sysUser = new SysUser();
        sysUser.setUsername(student.getStudentId());
        sysUser.setPassword(student.getPassword());
        sysUser.setRealName(student.getStudentName());
        sysUser.setRole("STUDENT");
        sysUser.setRefId(student.getStudentId());
        sysUserMapper.insert(sysUser);
        return Result.success("添加成功");
    }

    @ResponseBody
    @PostMapping("/student/edit")
    public Result<?> editStudent(Student student) {
        studentMapper.updateById(student);
        return Result.success("修改成功");
    }

    @ResponseBody
    @PostMapping("/user/reset-password")
    public Result<?> resetPassword(String userId, String role) {
        String encodedPwd = passwordEncoder.encode("123456");
        if ("TEACHER".equals(role)) {
            Teacher t = teacherMapper.selectById(userId);
            if (t != null) { t.setPassword(encodedPwd); teacherMapper.updateById(t); }
        } else if ("STUDENT".equals(role)) {
            Student s = studentMapper.selectById(userId);
            if (s != null) { s.setPassword(encodedPwd); studentMapper.updateById(s); }
        }
        // 同步更新 sys_user
        SysUser su = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, userId));
        if (su != null) { su.setPassword(encodedPwd); sysUserMapper.updateById(su); }
        return Result.success("密码已重置为 123456");
    }

    // ========= 课程管理 =========
    @GetMapping("/course/list")
    public String courseList(Model model) {
        model.addAttribute("courses", courseMapper.selectList(null));
        return "admin/course_list";
    }

    @ResponseBody
    @PostMapping("/course/save")
    public Result<?> saveCourse(Course course) {
        if (course.getCourseId() != null) {
            courseMapper.updateById(course);
        } else {
            courseMapper.insert(course);
        }
        return Result.success("保存成功");
    }

    @ResponseBody
    @PostMapping("/course/delete")
    public Result<?> deleteCourse(String courseId) {
        courseMapper.deleteById(courseId);
        return Result.success("删除成功");
    }

    // ========= 班级管理 =========
    @GetMapping("/class/list")
    public String classList(Model model) {
        List<ClassInfo> classes = classInfoMapper.selectList(null);
        for (ClassInfo c : classes) {
            if (c.getTeacherId() != null) {
                Teacher t = teacherMapper.selectById(c.getTeacherId());
                if (t != null) c.setTeacherName(t.getTeacherName());
            }
        }
        model.addAttribute("classes", classes);
        model.addAttribute("teachers", teacherMapper.selectList(null));
        return "admin/class_list";
    }

    @ResponseBody
    @PostMapping("/class/save")
    public Result<?> saveClass(ClassInfo classInfo) {
        if (classInfo.getClassId() != null) {
            classInfoMapper.updateById(classInfo);
        } else {
            classInfoMapper.insert(classInfo);
        }
        return Result.success("保存成功");
    }

    @ResponseBody
    @PostMapping("/class/delete")
    public Result<?> deleteClass(Long classId) {
        classInfoMapper.deleteById(classId);
        return Result.success("删除成功");
    }

    // ========= 成绩审核 =========
    @GetMapping("/grade/audit")
    public String gradeAudit(Model model) {
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getAuditStatus, "待审核")
                .orderByDesc(Grade::getUpdateTime));
        enrichGrades(grades);
        model.addAttribute("grades", grades);
        return "admin/grade_audit";
    }

    @ResponseBody
    @PostMapping("/grade/approve")
    public Result<?> approveGrade(Long gradeId, @RequestParam(defaultValue = "") String comment) {
        Grade grade = gradeMapper.selectById(gradeId);
        if (grade == null) return Result.error("成绩不存在");
        grade.setAuditStatus("已通过");
        gradeMapper.updateById(grade);
        // 记录审核日志
        GradeAuditLog log = new GradeAuditLog();
        log.setGradeId(gradeId);
        log.setOperatorId("A001");
        log.setOperatorName("系统管理员");
        log.setAction("审核通过");
        log.setComment(comment);
        gradeAuditLogMapper.insert(log);
        return Result.success("审核通过");
    }

    @ResponseBody
    @PostMapping("/grade/reject")
    public Result<?> rejectGrade(Long gradeId, String comment) {
        Grade grade = gradeMapper.selectById(gradeId);
        if (grade == null) return Result.error("成绩不存在");
        grade.setAuditStatus("已退回");
        gradeMapper.updateById(grade);
        GradeAuditLog log = new GradeAuditLog();
        log.setGradeId(gradeId);
        log.setOperatorId("A001");
        log.setOperatorName("系统管理员");
        log.setAction("审核退回");
        log.setComment(comment);
        gradeAuditLogMapper.insert(log);
        return Result.success("已退回");
    }

    // ========= 成绩查询 =========
    @GetMapping("/grade/query")
    public String gradeQuery(@RequestParam(required = false) String semester,
                             @RequestParam(required = false) String courseId,
                             @RequestParam(required = false) String className,
                             Model model) {
        LambdaQueryWrapper<Grade> wrapper = new LambdaQueryWrapper<>();
        if (semester != null && !semester.isEmpty()) wrapper.eq(Grade::getSemester, semester);
        if (courseId != null && !courseId.isEmpty()) wrapper.eq(Grade::getCourseId, courseId);
        List<Grade> grades = gradeMapper.selectList(wrapper.orderByDesc(Grade::getUpdateTime));
        enrichGrades(grades);
        model.addAttribute("grades", grades);
        model.addAttribute("courses", courseMapper.selectList(null));
        model.addAttribute("semester", semester);
        model.addAttribute("courseId", courseId);
        return "admin/grade_query";
    }

    // ========= 统计仪表盘 =========
    @GetMapping("/stats/dashboard")
    public String statsDashboard(Model model) {
        List<Grade> allGrades = gradeMapper.selectList(null);
        int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
        for (Grade g : allGrades) {
            if ("优秀".equals(g.getGradeLevel())) excellent++;
            else if ("良好".equals(g.getGradeLevel())) good++;
            else if ("中等".equals(g.getGradeLevel())) medium++;
            else if ("及格".equals(g.getGradeLevel())) pass++;
            else if ("不及格".equals(g.getGradeLevel())) fail++;
        }
        model.addAttribute("excellent", excellent);
        model.addAttribute("good", good);
        model.addAttribute("medium", medium);
        model.addAttribute("pass", pass);
        model.addAttribute("fail", fail);
        model.addAttribute("totalGrades", allGrades.size());
        return "admin/stats_dashboard";
    }

    // ========= 成绩归档 =========
    @GetMapping("/archive/list")
    public String archiveList(Model model) {
        model.addAttribute("archives", archiveRecordMapper.selectList(
            new LambdaQueryWrapper<ArchiveRecord>().orderByDesc(ArchiveRecord::getCreateTime)));
        return "admin/archive_list";
    }

    @ResponseBody
    @PostMapping("/archive/create")
    public Result<?> createArchive(String semester, Authentication auth) {
        // 将该学期已审核的成绩归档
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getSemester, semester)
                .eq(Grade::getAuditStatus, "已通过"));
        for (Grade g : grades) {
            g.setIsArchived(1);
            gradeMapper.updateById(g);
        }
        ArchiveRecord record = new ArchiveRecord();
        record.setSemester(semester);
        record.setArchiveName(semester + "成绩归档");
        record.setTotalStudents(grades.stream().map(Grade::getStudentId).distinct().toArray().length);
        record.setTotalCourses(grades.stream().map(Grade::getCourseId).distinct().toArray().length);
        record.setOperatorId("A001");
        record.setOperatorName("系统管理员");
        archiveRecordMapper.insert(record);
        return Result.success("归档成功，共归档 " + grades.size() + " 条成绩");
    }

    // ========= 成绩异动审批 =========
    @GetMapping("/grade/change-approve")
    public String changeApprove(Model model) {
        List<GradeChangeRequest> requests = gradeChangeRequestMapper.selectList(
            new LambdaQueryWrapper<GradeChangeRequest>().orderByDesc(GradeChangeRequest::getCreateTime));
        for (GradeChangeRequest r : requests) {
            Student s = studentMapper.selectById(r.getStudentId());
            Course c = courseMapper.selectById(r.getCourseId());
            if (s != null) r.setStudentName(s.getStudentName());
            if (c != null) r.setCourseName(c.getCourseName());
        }
        model.addAttribute("requests", requests);
        return "admin/change_approve";
    }

    @ResponseBody
    @PostMapping("/grade/change-approve-action")
    public Result<?> approveChange(Long requestId, boolean approved) {
        GradeChangeRequest req = gradeChangeRequestMapper.selectById(requestId);
        if (req == null) return Result.error("申请不存在");
        req.setStatus(approved ? "已通过" : "已驳回");
        gradeChangeRequestMapper.updateById(req);
        return Result.success(approved ? "已审批通过" : "已驳回");
    }

    // ========= 毕业审核 =========
    @GetMapping("/graduation/list")
    public String graduationList(Model model) {
        List<Student> students = studentMapper.selectList(
            new LambdaQueryWrapper<Student>().eq(Student::getStatus, "正常"));
        model.addAttribute("students", students);
        return "admin/graduation_list";
    }

    @ResponseBody
    @PostMapping("/graduation/check")
    public Result<?> graduationCheck(String studentId) {
        // 计算学生已修总学分和绩点
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, studentId)
                .eq(Grade::getIsArchived, 1));
        double totalCredits = 0;
        double totalPoints = 0;
        int passedCourses = 0;
        StringBuilder failed = new StringBuilder();
        for (Grade g : grades) {
            Course c = courseMapper.selectById(g.getCourseId());
            if (c == null) continue;
            double credit = c.getCredit();
            if (g.getTotalScore() != null && g.getTotalScore() >= 60) {
                totalCredits += credit;
                passedCourses++;
                // 绩点: 优秀4.0, 良好3.5, 中等3.0, 及格2.0
                double gp = switch (g.getGradeLevel()) {
                    case "优秀" -> 4.0; case "良好" -> 3.5; case "中等" -> 3.0;
                    case "及格" -> 2.0; default -> 0.0;
                };
                totalPoints += gp * credit;
            } else {
                if (failed.length() > 0) failed.append("、");
                failed.append(c.getCourseName());
            }
        }
        double gpa = totalCredits > 0 ? Math.round(totalPoints / totalCredits * 100.0) / 100.0 : 0;
        GraduationCheck check = new GraduationCheck();
        check.setStudentId(studentId);
        check.setTotalCredits(totalCredits);
        check.setRequiredCredits(150.0); // 示例值
        check.setCoreCoursesPass(failed.length() == 0 ? 1 : 0);
        check.setGpa(gpa);
        check.setMinGpa(2.0);
        check.setIsQualified((totalCredits >= 150 && gpa >= 2.0) ? 1 : 0);
        check.setFailedCourses(failed.toString());
        check.setCheckStatus("已通过");
        check.setCheckTime(LocalDateTime.now());
        check.setOperatorId("A001");
        // 插入或更新
        GraduationCheck existing = graduationCheckMapper.selectOne(
            new LambdaQueryWrapper<GraduationCheck>().eq(GraduationCheck::getStudentId, studentId));
        if (existing != null) { check.setCheckId(existing.getCheckId()); graduationCheckMapper.updateById(check); }
        else { graduationCheckMapper.insert(check); }
        return Result.success("审核完成", check);
    }

    // ========= 学业预警 =========
    @GetMapping("/warning/list")
    public String warningList(Model model) {
        List<Grade> allGrades = gradeMapper.selectList(null);
        // 找出不及格学生
        java.util.Map<String, Integer> failCount = new java.util.HashMap<>();
        for (Grade g : allGrades) {
            if ("不及格".equals(g.getGradeLevel())) {
                failCount.merge(g.getStudentId(), 1, Integer::sum);
            }
        }
        List<java.util.Map<String, Object>> warnings = new java.util.ArrayList<>();
        for (var entry : failCount.entrySet()) {
            Student s = studentMapper.selectById(entry.getKey());
            if (s == null) continue;
            java.util.Map<String, Object> w = new java.util.HashMap<>();
            w.put("studentId", entry.getKey());
            w.put("studentName", s.getStudentName());
            w.put("className", s.getClassName());
            w.put("failedCount", entry.getValue());
            w.put("level", entry.getValue() >= 2 ? "严重" : "一般");
            warnings.add(w);
        }
        model.addAttribute("warnings", warnings);
        return "admin/warning_list";
    }

    // ========= 辅助方法 =========
    private void enrichGrades(List<Grade> grades) {
        for (Grade g : grades) {
            Student s = studentMapper.selectById(g.getStudentId());
            Course c = courseMapper.selectById(g.getCourseId());
            if (s != null) {
                g.setStudentName(s.getStudentName());
                g.setClassName(s.getClassName());
            }
            if (c != null) g.setCourseName(c.getCourseName());
        }
    }
}
