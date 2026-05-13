package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("grade_change_log")
public class GradeChangeLog {
    @TableId(type = IdType.AUTO)
    private Long changeId;
    private Long gradeId;
    private Long requestId;
    private String changeType;
    private Double oldTotalScore;
    private Double newTotalScore;
    private String oldGradeLevel;
    private String newGradeLevel;
    private String changeReason;
    private String operatorId;
    private String operatorName;
    private String approverId;
    private String approverName;
    private Integer approved;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
