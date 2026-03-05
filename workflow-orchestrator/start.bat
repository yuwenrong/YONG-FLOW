@echo off
echo ========================================
echo 工作流编排工具 - 快速启动脚本
echo ========================================
echo.

echo [1/3] 检查Java环境...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo 错误: 未找到Java环境，请确保已安装JDK 17或更高版本
    pause
    exit /b 1
)
echo Java环境检查通过
echo.

echo [2/3] 编译项目...
call mvn clean install -DskipTests
if %errorlevel% neq 0 (
    echo 错误: 项目编译失败
    pause
    exit /b 1
)
echo 项目编译成功
echo.

echo [3/3] 启动应用...
echo 正在启动工作流编排工具...
echo 后端服务: http://localhost:8080
echo H2控制台: http://localhost:8080/h2-console
echo.
echo 请在浏览器中打开 frontend\index.html 访问前端界面
echo.
call mvn spring-boot:run

pause
