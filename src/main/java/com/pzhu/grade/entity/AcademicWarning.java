package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("academic_warning")
public class AcademicWarning {
    @TableId(type = IdType.AUTO)
    private Long warningId;
    private String studentId;
    private String semester;
    private String warningType;
    private String warningLevel;
    private String description;
    private Integer failedCourses;
    private Double gpa;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String className;
}
