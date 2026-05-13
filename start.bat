@echo off
chcp 65001 >nul
title 攀枝花学院成绩管理系统

echo ========================================
echo  攀枝花学院学生成绩管理系统
echo  Panzhihua University Grade System
echo ========================================
echo.

:: 检查 MySQL 是否运行
echo [检查] MySQL 服务状态...
sc query MySQL80 >nul 2>&1
if %errorlevel% equ 0 (
    echo [OK] MySQL 服务已安装
) else (
    echo [警告] 未检测到 MySQL80 服务，请确保 MySQL 已启动
)

:: 检查数据库是否存在，不存在则创建
echo [检查] 数据库状态...
mysql -u root -proot -e "USE grade_system;" >nul 2>&1
if %errorlevel% neq 0 (
    echo [初始化] 创建数据库并导入数据...
    mysql -u root -proot < database\grade_system_v2.sql --default-character-set=utf8mb4
    if %errorlevel% equ 0 (
        echo [OK] 数据库初始化完成
    ) else (
        echo [错误] 数据库初始化失败，请手动执行 database\grade_system_v2.sql
        pause
        exit /b 1
    )
) else (
    echo [OK] 数据库已存在
)

:: 启动应用
echo.
echo [启动] 正在启动应用 (端口 8080)...
echo [信息] 启动完成后访问: http://localhost:8080
echo [信息] 按 Ctrl+C 停止服务
echo.
mvn spring-boot:run

pause
