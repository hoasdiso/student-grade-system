package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("retake_exam")
public class RetakeExam {
    @TableId(type = IdType.AUTO)
    private Long retakeId;
    private String studentId;
    private String courseId;
    private String semester;
    private String retakeSemester;
    private String retakeType;
    private Double regularScore;
    private Double finalScore;
    private Double totalScore;
    private String gradeLevel;
    private String status;
    private String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
}
