package com.pzhu.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pzhu.grade.entity.SysUser;
import org.apache.ibatis.annotations.Select;

public interface SysUserMapper extends BaseMapper<SysUser> {
    @Select("SELECT * FROM sys_user WHERE username = #{username}")
    SysUser findByUsername(String username);
}
