package com.pzhu.grade.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("admin")
public class Admin {
    @TableId
    private String adminId;
    private String adminName;
    private String gender;
    private String phone;
    private String email;
    private String password;
    private String status;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String roleDisplay = "管理员";
}
