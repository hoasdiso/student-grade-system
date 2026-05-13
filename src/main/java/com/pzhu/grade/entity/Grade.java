package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("grade")
public class Grade {
    @TableId(type = IdType.AUTO)
    private Long gradeId;
    private String studentId;
    private String courseId;
    private String semester;
    private Double regularScore;
    private Double finalScore;
    private Double totalScore;
    private String gradeLevel;
    private Integer isAbsent;
    private Integer isDeferred;
    private String absentReason;
    private String auditStatus;
    private Integer isArchived;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
    @TableField(exist = false)
    private String className;
}
