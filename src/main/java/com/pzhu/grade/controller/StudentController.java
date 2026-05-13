package com.pzhu.grade.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.pzhu.grade.common.Result;
import com.pzhu.grade.entity.*;
import com.pzhu.grade.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    @Autowired private GradeMapper gradeMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private SysUserMapper sysUserMapper;
    @Autowired private GradeChangeRequestMapper gradeChangeRequestMapper;
    @Autowired private NotificationMapper notificationMapper;

    private String getStudentId(Authentication auth) {
        SysUser user = sysUserMapper.findByUsername(auth.getName());
        return user != null ? user.getRefId() : "";
    }

    // ========= 仪表盘 =========
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        return "student/dashboard";
    }

    // ========= 成绩查询 =========
    @GetMapping("/grade/list")
    public String gradeList(Authentication auth,
                            @RequestParam(required = false) String semester, Model model) {
        String studentId = getStudentId(auth);
        LambdaQueryWrapper<Grade> wrapper = new LambdaQueryWrapper<Grade>()
            .eq(Grade::getStudentId, studentId);
        if (semester != null && !semester.isEmpty()) wrapper.eq(Grade::getSemester, semester);
        List<Grade> grades = gradeMapper.selectList(wrapper.orderByDesc(Grade::getSemester));
        StringBuilder chartNames = new StringBuilder();
        StringBuilder chartScores = new StringBuilder();
        StringBuilder chartColors = new StringBuilder();
        for (Grade g : grades) {
            Course c = courseMapper.selectById(g.getCourseId());
            if (c != null) g.setCourseName(c.getCourseName());
            if (chartNames.length() > 0) {
                chartNames.append(",");
                chartScores.append(",");
                chartColors.append(",");
            }
            String cn = g.getCourseName() != null ? g.getCourseName() : "未知";
            chartNames.append("'").append(cn).append("'");
            chartScores.append(g.getTotalScore());
            if (g.getTotalScore() >= 90) chartColors.append("'#1b5e20'");
            else if (g.getTotalScore() >= 80) chartColors.append("'#2e7d32'");
            else if (g.getTotalScore() >= 70) chartColors.append("'#f9a825'");
            else if (g.getTotalScore() >= 60) chartColors.append("'#ef6c00'");
            else chartColors.append("'#c62828'");
        }
        model.addAttribute("grades", grades);
        model.addAttribute("semester", semester);
        model.addAttribute("chartNames", chartNames.toString());
        model.addAttribute("chartScores", chartScores.toString());
        model.addAttribute("chartColors", chartColors.toString());
        return "student/grade_list";
    }

    // 成绩数据 JSON (供图表使用)
    @ResponseBody
    @GetMapping("/grade/list-data")
    public Result<List<Grade>> gradeListData(Authentication auth) {
        String studentId = getStudentId(auth);
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, studentId)
                .orderByDesc(Grade::getSemester));
        for (Grade g : grades) {
            Course c = courseMapper.selectById(g.getCourseId());
            if (c != null) g.setCourseName(c.getCourseName());
        }
        return Result.success(grades);
    }

    // ========= 成绩单打印 =========
    @GetMapping("/grade/transcript")
    public String transcript(Authentication auth, Model model) {
        String studentId = getStudentId(auth);
        Student student = studentMapper.selectById(studentId);
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, studentId)
                .eq(Grade::getIsArchived, 1));
        double totalCredits = 0, sumPoints = 0;
        for (Grade g : grades) {
            Course c = courseMapper.selectById(g.getCourseId());
            if (c == null) continue;
            double credit = c.getCredit();
            if (g.getTotalScore() != null && g.getTotalScore() >= 60) {
                totalCredits += credit;
                double gp = switch (g.getGradeLevel()) {
                    case "优秀" -> 4.0; case "良好" -> 3.5; case "中等" -> 3.0;
                    case "及格" -> 2.0; default -> 0.0;
                };
                sumPoints += gp * credit;
            }
            g.setCourseName(c.getCourseName());
        }
        model.addAttribute("student", student);
        model.addAttribute("grades", grades);
        model.addAttribute("totalCredits", totalCredits);
        model.addAttribute("gpa", totalCredits > 0 ? Math.round(sumPoints / totalCredits * 100.0) / 100.0 : 0);
        return "student/transcript";
    }

    // ========= 成绩复核申请 =========
    @GetMapping("/grade/change-request")
    public String changeRequest(Authentication auth, Model model) {
        String studentId = getStudentId(auth);
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>().eq(Grade::getStudentId, studentId));
        for (Grade g : grades) {
            Course c = courseMapper.selectById(g.getCourseId());
            if (c != null) g.setCourseName(c.getCourseName());
        }
        model.addAttribute("grades", grades);
        List<GradeChangeRequest> requests = gradeChangeRequestMapper.selectList(
            new LambdaQueryWrapper<GradeChangeRequest>()
                .eq(GradeChangeRequest::getStudentId, studentId)
                .orderByDesc(GradeChangeRequest::getCreateTime));
        model.addAttribute("requests", requests);
        return "student/change_request";
    }

    @ResponseBody
    @PostMapping("/grade/change-submit")
    public Result<?> submitChangeRequest(Long gradeId, String requestType, String reason, Authentication auth) {
        String studentId = getStudentId(auth);
        Grade grade = gradeMapper.selectById(gradeId);
        if (grade == null) return Result.error("成绩不存在");
        GradeChangeRequest req = new GradeChangeRequest();
        req.setGradeId(gradeId);
        req.setStudentId(studentId);
        req.setCourseId(grade.getCourseId());
        req.setSemester(grade.getSemester());
        req.setRequestType(requestType);
        req.setReason(reason);
        req.setStatus("待审核");
        gradeChangeRequestMapper.insert(req);
        return Result.success("申请已提交，请等待审核");
    }

    // ========= 通知列表 =========
    @GetMapping("/notification/list")
    public String notificationList(Authentication auth, Model model) {
        String studentId = getStudentId(auth);
        List<Notification> notifications = notificationMapper.selectList(
            new LambdaQueryWrapper<Notification>()
                .eq(Notification::getReceiverId, studentId)
                .eq(Notification::getReceiverRole, "STUDENT")
                .orderByDesc(Notification::getCreateTime));
        // 标记已读
        for (Notification n : notifications) {
            if (n.getIsRead() == 0) {
                n.setIsRead(1);
                notificationMapper.updateById(n);
            }
        }
        model.addAttribute("notifications", notifications);
        return "student/notification_list";
    }
}
