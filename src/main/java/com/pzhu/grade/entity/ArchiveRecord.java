package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("archive_record")
public class ArchiveRecord {
    @TableId(type = IdType.AUTO)
    private Long archiveId;
    private String semester;
    private String archiveName;
    private Integer totalStudents;
    private Integer totalCourses;
    private String operatorId;
    private String operatorName;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
