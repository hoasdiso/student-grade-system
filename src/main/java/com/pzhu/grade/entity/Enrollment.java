package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("enrollment")
public class Enrollment {
    @TableId(type = IdType.AUTO)
    private Long enrollmentId;
    private String studentId;
    private String courseId;
    private String teacherId;
    private String semester;
    private String examType;
    private Integer isRetake;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime enrollmentTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
}
