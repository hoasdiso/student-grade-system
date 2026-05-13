@echo off
chcp 65001 >nul
title 攀枝花学院成绩管理系统 (Docker版)

echo ========================================
echo  攀枝花学院学生成绩管理系统
echo  Docker 一键启动
echo ========================================
echo.

:: 检查 Docker 是否安装
docker --version >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] 未检测到 Docker，请先安装 Docker Desktop
    echo 下载地址：https://www.docker.com/products/docker-desktop/
    pause
    exit /b 1
)

:: 检查 Docker 是否在运行
docker info >nul 2>&1
if %errorlevel% neq 0 (
    echo [错误] Docker 未启动，请先打开 Docker Desktop
    pause
    exit /b 1
)

echo [信息] Docker 已就绪

:: 构建并启动
echo.
echo [构建] 正在构建 Docker 镜像并启动...
echo [信息] 首次启动需要下载依赖和构建，可能需要 5-10 分钟
echo.
docker-compose up -d --build

if %errorlevel% equ 0 (
    echo.
    echo [OK] 启动成功！
    echo.
    echo ========================================
    echo  访问地址：http://localhost:8080
    echo.
    echo  测试账号：
    echo  管理员：admin / 123456
    echo  教师：  T001  / 123456
    echo  学生：  S001  / 123456
    echo ========================================
    echo.
    echo 查看日志：docker-compose logs -f
    echo 停止服务：docker-compose down
) else (
    echo [错误] 启动失败，请检查日志
)

pause
