package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("student")
public class Student {
    @TableId
    private String studentId;
    private String studentName;
    private String gender;
    private LocalDate birthDate;
    private String phone;
    private String email;
    private String className;
    private String major;
    private String grade;
    private Integer enrollmentYear;
    private String address;
    private String password;
    private String status;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String roleDisplay = "学生";
}
