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
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired private TeachingMapper teachingMapper;
    @Autowired private CourseMapper courseMapper;
    @Autowired private GradeMapper gradeMapper;
    @Autowired private StudentMapper studentMapper;
    @Autowired private GradeAuditLogMapper gradeAuditLogMapper;
    @Autowired private GradeChangeRequestMapper gradeChangeRequestMapper;
    @Autowired private RetakeExamMapper retakeExamMapper;
    @Autowired private SysUserMapper sysUserMapper;

    private String getTeacherId(Authentication auth) {
        SysUser user = sysUserMapper.findByUsername(auth.getName());
        return user != null ? user.getRefId() : "";
    }

    // ========= 仪表盘 =========
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        model.addAttribute("username", auth.getName());
        return "teacher/dashboard";
    }

    // ========= 教学任务 =========
    @GetMapping("/teaching/list")
    public String teachingList(Authentication auth, Model model) {
        String teacherId = getTeacherId(auth);
        List<Teaching> list = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        for (Teaching t : list) {
            Course c = courseMapper.selectById(t.getCourseId());
            if (c != null) t.setCourseName(c.getCourseName());
        }
        model.addAttribute("teachings", list);
        return "teacher/teaching_list";
    }

    // 获取教学列表JSON
    @ResponseBody
    @GetMapping("/teaching/list-data")
    public Result<List<Teaching>> teachingListData(Authentication auth) {
        String teacherId = getTeacherId(auth);
        List<Teaching> list = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        return Result.success(list);
    }

    @ResponseBody
    @PostMapping("/teaching/confirm")
    public Result<?> confirmTeaching(Long teachingId) {
        Teaching t = teachingMapper.selectById(teachingId);
        if (t != null) { t.setStatus("已确认"); teachingMapper.updateById(t); }
        return Result.success("已确认");
    }

    // ========= 成绩录入 =========
    @GetMapping("/grade/entry")
    public String gradeEntry(@RequestParam(required = false) Long teachingId, Authentication auth, Model model) {
        String teacherId = getTeacherId(auth);
        List<Teaching> teachings = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        for (Teaching t : teachings) {
            Course c = courseMapper.selectById(t.getCourseId());
            if (c != null) t.setCourseName(c.getCourseName());
        }
        model.addAttribute("teachings", teachings);

        if (teachingId != null) {
            Teaching t = teachingMapper.selectById(teachingId);
            if (t != null) {
                List<Student> students = studentMapper.selectList(
                    new LambdaQueryWrapper<Student>().eq(Student::getClassName, t.getClassName()));
                // 已有成绩
                List<Grade> existing = gradeMapper.selectList(
                    new LambdaQueryWrapper<Grade>()
                        .eq(Grade::getCourseId, t.getCourseId())
                        .eq(Grade::getSemester, t.getSemester()));
                model.addAttribute("students", students);
                model.addAttribute("grades", existing);
                model.addAttribute("selectedTeaching", t);
                model.addAttribute("teachingId", teachingId);
            }
        }
        return "teacher/grade_entry";
    }

    @ResponseBody
    @PostMapping("/grade/save")
    public Result<?> saveGrade(String studentId, String courseId, String semester,
                               @RequestParam(required = false) Double regularScore,
                               @RequestParam(required = false) Double finalScore,
                               @RequestParam(required = false, defaultValue = "0") Integer isAbsent,
                               @RequestParam(required = false, defaultValue = "0") Integer isDeferred,
                               String remark) {
        // 计算总成绩：平时40% + 期末60%
        double rScore = regularScore != null ? regularScore : 0;
        double fScore = finalScore != null ? finalScore : 0;
        double total = rScore * 0.4 + fScore * 0.6;
        total = Math.round(total * 100.0) / 100.0;

        String level;
        if (total >= 90) level = "优秀";
        else if (total >= 80) level = "良好";
        else if (total >= 70) level = "中等";
        else if (total >= 60) level = "及格";
        else level = "不及格";

        // 查找或创建
        Grade g = gradeMapper.selectOne(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getStudentId, studentId)
                .eq(Grade::getCourseId, courseId)
                .eq(Grade::getSemester, semester));
        if (g == null) {
            g = new Grade();
            g.setStudentId(studentId);
            g.setCourseId(courseId);
            g.setSemester(semester);
            g.setAuditStatus("草稿");
        }
        g.setRegularScore(rScore);
        g.setFinalScore(fScore);
        g.setTotalScore(total);
        g.setGradeLevel(level);
        g.setIsAbsent(isAbsent);
        g.setIsDeferred(isDeferred);
        g.setRemark(remark);

        if (g.getGradeId() != null) gradeMapper.updateById(g);
        else gradeMapper.insert(g);
        return Result.success("保存成功");
    }

    @ResponseBody
    @PostMapping("/grade/submit")
    public Result<?> submitGrade(String courseId, String semester) {
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getCourseId, courseId)
                .eq(Grade::getSemester, semester));
        for (Grade g : grades) {
            g.setAuditStatus("待审核");
            gradeMapper.updateById(g);
            GradeAuditLog log = new GradeAuditLog();
            log.setGradeId(g.getGradeId());
            log.setOperatorId("T001");
            log.setOperatorName("教师");
            log.setAction("提交审核");
            gradeAuditLogMapper.insert(log);
        }
        return Result.success("已提交审核，共 " + grades.size() + " 条");
    }

    // ========= 成绩查看 =========
    @GetMapping("/grade/course")
    public String gradeView(Authentication auth, Model model) {
        String teacherId = getTeacherId(auth);
        List<Teaching> teachings = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        for (Teaching t : teachings) {
            Course c = courseMapper.selectById(t.getCourseId());
            if (c != null) t.setCourseName(c.getCourseName());
        }
        model.addAttribute("teachings", teachings);

        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .inSql(Grade::getCourseId,
                    "SELECT course_id FROM teaching WHERE teacher_id='" + teacherId + "'")
                .orderByDesc(Grade::getUpdateTime));
        for (Grade g : grades) {
            Student s = studentMapper.selectById(g.getStudentId());
            Course c = courseMapper.selectById(g.getCourseId());
            if (s != null) g.setStudentName(s.getStudentName());
            if (c != null) g.setCourseName(c.getCourseName());
        }
        model.addAttribute("grades", grades);
        return "teacher/grade_view";
    }

    // ========= 成绩复核 =========
    @GetMapping("/grade/change-review")
    public String changeReview(Model model) {
        List<GradeChangeRequest> requests = gradeChangeRequestMapper.selectList(
            new LambdaQueryWrapper<GradeChangeRequest>()
                .eq(GradeChangeRequest::getStatus, "待审核")
                .orderByDesc(GradeChangeRequest::getCreateTime));
        for (GradeChangeRequest r : requests) {
            Student s = studentMapper.selectById(r.getStudentId());
            Course c = courseMapper.selectById(r.getCourseId());
            if (s != null) r.setStudentName(s.getStudentName());
            if (c != null) r.setCourseName(c.getCourseName());
        }
        model.addAttribute("requests", requests);
        return "teacher/change_review";
    }

    @ResponseBody
    @PostMapping("/grade/change-review-action")
    public Result<?> reviewChange(Long requestId, boolean approved) {
        GradeChangeRequest req = gradeChangeRequestMapper.selectById(requestId);
        if (req == null) return Result.error("申请不存在");
        req.setStatus(approved ? "教师已审核" : "已驳回");
        gradeChangeRequestMapper.updateById(req);
        return Result.success(approved ? "审核通过，等待管理员审批" : "已驳回");
    }

    // ========= 课程统计 =========
    @GetMapping("/stats/course")
    public String courseStats(Authentication auth, Model model) {
        String teacherId = getTeacherId(auth);
        List<Teaching> teachings = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        for (Teaching t : teachings) {
            Course c = courseMapper.selectById(t.getCourseId());
            if (c != null) t.setCourseName(c.getCourseName());
        }
        model.addAttribute("teachings", teachings);
        return "teacher/course_stats";
    }

    @ResponseBody
    @GetMapping("/stats/course-data")
    public Result<?> courseStatsData(String courseId, String semester) {
        List<Grade> grades = gradeMapper.selectList(
            new LambdaQueryWrapper<Grade>()
                .eq(Grade::getCourseId, courseId)
                .eq(Grade::getSemester, semester));
        double sum = 0, max = 0, min = 100;
        int excellent = 0, good = 0, medium = 0, pass = 0, fail = 0;
        for (Grade g : grades) {
            if (g.getTotalScore() != null) {
                sum += g.getTotalScore();
                max = Math.max(max, g.getTotalScore());
                min = Math.min(min, g.getTotalScore());
                switch (g.getGradeLevel()) {
                    case "优秀" -> excellent++;
                    case "良好" -> good++;
                    case "中等" -> medium++;
                    case "及格" -> pass++;
                    case "不及格" -> fail++;
                }
            }
        }
        double avg = grades.isEmpty() ? 0 : Math.round(sum / grades.size() * 100.0) / 100.0;
        return Result.success(java.util.Map.of(
            "count", grades.size(), "avg", avg, "max", max, "min", min,
            "excellent", excellent, "good", good, "medium", medium, "pass", pass, "fail", fail,
            "passRate", grades.isEmpty() ? 0 : Math.round((double)(grades.size() - fail) / grades.size() * 10000) / 100.0
        ));
    }

    // ========= 补考管理 =========
    @GetMapping("/retake/list")
    public String retakeList(Authentication auth, Model model) {
        String teacherId = getTeacherId(auth);
        List<Teaching> teachings = teachingMapper.selectList(
            new LambdaQueryWrapper<Teaching>().eq(Teaching::getTeacherId, teacherId));
        model.addAttribute("teachings", teachings);
        List<RetakeExam> retakes = retakeExamMapper.selectList(
            new LambdaQueryWrapper<RetakeExam>().orderByDesc(RetakeExam::getCreateTime));
        for (RetakeExam r : retakes) {
            Student s = studentMapper.selectById(r.getStudentId());
            Course c = courseMapper.selectById(r.getCourseId());
            if (s != null) r.setStudentName(s.getStudentName());
            if (c != null) r.setCourseName(c.getCourseName());
        }
        model.addAttribute("retakes", retakes);
        return "teacher/retake_list";
    }

    @ResponseBody
    @PostMapping("/retake/save")
    public Result<?> saveRetake(RetakeExam retake) {
        double total = (retake.getRegularScore() != null ? retake.getRegularScore() : 0) * 0.4
                     + (retake.getFinalScore() != null ? retake.getFinalScore() : 0) * 0.6;
        total = Math.round(total * 100.0) / 100.0;
        retake.setTotalScore(total);
        retake.setGradeLevel(total >= 60 ? "及格" : "不及格");
        retake.setStatus(total >= 60 ? "已通过" : "未通过");
        if (retake.getRetakeId() != null) retakeExamMapper.updateById(retake);
        else retakeExamMapper.insert(retake);
        return Result.success("保存成功");
    }
}
