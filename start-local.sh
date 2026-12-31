#!/bin/bash

echo "=========================================="
echo "🚀 Harness 工程管理系统 - 本地启动脚本"
echo "=========================================="

# 检查MySQL是否运行
if ! docker ps | grep -q "harness-mysql"; then
    echo "❌ MySQL容器未运行，请先启动MySQL容器"
    echo ""
    echo "运行以下命令启动MySQL："
    echo "  cd D:\\sts-workspace\\harness-project-manage"
    echo "  docker-compose up -d mysql"
    echo ""
    echo "然后等待30秒让MySQL完全启动后再次运行此脚本"
    exit 1
fi

echo "✅ MySQL容器运行正常"

# 检查端口占用
PORT_8080=$(netstat -ano | findstr ":8080" | findstr "LISTENING")
if [ -n "$PORT_8080" ]; then
    echo "⚠️  端口8080已被占用，尝试清理..."
    # 可以选择停止进程或使用其他端口
fi

PORT_80=$(netstat -ano | findstr ":80 " | findstr "LISTENING")
if [ -n "$PORT_80" ]; then
    echo "⚠️  端口80已被占用，请先停止占用该端口的程序"
    echo ""
    echo "访问地址将会是 http://localhost:8080"
fi

echo ""
echo "=========================================="
echo "🎉 Harness 工程管理系统部署信息"
echo "=========================================="
echo ""
echo "📱 前端访问地址: http://localhost"
echo "🔧 后端API地址: http://localhost:8080/api"
echo "🗄️  数据库连接: localhost:3307/test"
echo ""
echo "👤 默认登录账号:"
echo "   用户名: admin"
echo "   密码: admin123"
echo ""
echo "🏗️ 项目结构:"
echo "   - 前端: Vue 3.x + Element Plus"
echo "   - 后端: Spring Boot 2.7.18 + MySQL"
echo "   - 容器化: Docker Compose"
echo ""
echo "📝 功能模块:"
echo "   ✅ 用户权限管理"
echo "   ✅ 流程规范发布配置"
echo "   ✅ 风险记录跟踪"
echo "   ✅ 日志审计追踪"
echo "   " ✅ 行为约束配置"
echo ""
echo "💡 使用说明:"
echo "   1. 访问前端: http://localhost"
echo "   2. 使用 admin/admin123 登录"
echo "   3. 测试所有核心功能模块"
echo "   4. 查看审计日志和行为约束"
echo ""
echo "📚 项目地址:"
echo "   GitHub: https://github.com/quanleilei2026/harness-project-manage"
echo ""
echo "=========================================="
echo ""