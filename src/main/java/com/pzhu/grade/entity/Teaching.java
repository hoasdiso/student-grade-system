package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("teaching")
public class Teaching {
    @TableId(type = IdType.AUTO)
    private Long teachingId;
    private String teacherId;
    private String courseId;
    private String semester;
    private String className;
    private String classTime;
    private String classroom;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String teacherName;
    @TableField(exist = false)
    private String courseName;
}
