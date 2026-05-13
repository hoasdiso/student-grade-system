package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("grade_change_request")
public class GradeChangeRequest {
    @TableId(type = IdType.AUTO)
    private Long requestId;
    private Long gradeId;
    private String studentId;
    private String courseId;
    private String semester;
    private String requestType;
    private String reason;
    private String attachmentPath;
    private String status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String studentName;
    @TableField(exist = false)
    private String courseName;
}
