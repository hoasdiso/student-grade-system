package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("graduation_check")
public class GraduationCheck {
    @TableId(type = IdType.AUTO)
    private Long checkId;
    private String studentId;
    private Double totalCredits;
    private Double requiredCredits;
    private Integer coreCoursesPass;
    private Double gpa;
    private Double minGpa;
    private Integer isQualified;
    private String failedCourses;
    private String checkStatus;
    private String checkComment;
    private LocalDateTime checkTime;
    private String operatorId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String className;
    @TableField(exist = false)
    private String major;
}
