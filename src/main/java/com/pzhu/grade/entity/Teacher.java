package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("teacher")
public class Teacher {
    @TableId
    private String teacherId;
    private String teacherName;
    private String gender;
    private String phone;
    private String email;
    private String password;
    private String title;
    private String department;
    private String status;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String roleDisplay = "教师";
}
