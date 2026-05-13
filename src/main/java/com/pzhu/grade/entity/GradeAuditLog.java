package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("grade_audit_log")
public class GradeAuditLog {
    @TableId(type = IdType.AUTO)
    private Long logId;
    private Long gradeId;
    private String operatorId;
    private String operatorName;
    private String action;
    private String comment;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
