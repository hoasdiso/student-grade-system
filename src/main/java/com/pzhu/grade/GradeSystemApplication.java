package com.pzhu.grade;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.pzhu.grade.mapper")
public class GradeSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(GradeSystemApplication.class, args);
        System.out.println("========================================");
        System.out.println("  攀枝花学院学生成绩管理系统启动成功");
        System.out.println("  访问地址：http://localhost:8080");
        System.out.println("========================================");
    }
}
