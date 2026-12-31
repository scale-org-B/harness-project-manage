#!/bin/bash

# ========================================
# Harness 工程管理系统 - 自动化构建和部署脚本
# ========================================
# 功能: 一键构建、打包、部署到 Docker 容器
# 作者: quanleilei
# 日期: 2026-04-20
# ========================================

set -e

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 日志函数
log_info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

log_warn() {
    echo -e "${YELLOW}[WARN]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

log_step() {
    echo -e "${BLUE}[STEP]${NC} $1"
}

# 检查 Docker 环境
check_docker() {
    log_step "检查 Docker 环境..."
    if ! command -v docker &> /dev/null; then
        log_error "Docker 未安装，请先安装 Docker"
        exit 1
    fi

    if ! command -v docker-compose &> /dev/null; then
        log_error "Docker Compose 未安装，请先安装 Docker Compose"
        exit 1
    fi

    log_info "Docker 环境检查通过"
}

# 停止并删除现有容器
stop_containers() {
    log_step "停止现有容器..."
    docker-compose down || true
    log_info "现有容器已停止"
}

# 清理 Docker 镜像
clean_images() {
    log_step "清理旧镜像..."
    docker images | grep harness | awk '{print $3}' | xargs -r docker rmi -f || true
    log_info "旧镜像已清理"
}

# 构建后端项目
build_backend() {
    log_step "构建后端项目..."
    cd harness-project-service

    # 检查 Maven 环境
    if ! command -v mvn &> /dev/null; then
        log_warn "Maven 未安装，使用 Docker 容器构建"
        docker run --rm \
            -v "$(pwd)":/app \
            -w /app \
            maven:3.8-openjdk-8 \
            mvn clean package -DskipTests
    else
        mvn clean package -DskipTests
    fi

    cd ..
    log_info "后端项目构建完成"
}

# 构建前端项目
build_frontend() {
    log_step "构建前端项目..."
    cd harness-project-web

    # 检查 Node.js 环境
    if ! command -v node &> /dev/null; then
        log_warn "Node.js 未安装，使用 Docker 容器构建"
        docker run --rm \
            -v "$(pwd)":/app \
            -w /app \
            node:16-alpine \
            sh -c "npm install && npm run build"
    else
        npm install
        npm run build
    fi

    cd ..
    log_info "前端项目构建完成"
}

# 构建 Docker 镜像
build_docker_images() {
    log_step "构建 Docker 镜像..."
    docker-compose build --no-cache
    log_info "Docker 镜像构建完成"
}

# 启动容器
start_containers() {
    log_step "启动 Docker 容器..."
    docker-compose up -d

    # 等待服务启动
    log_info "等待服务启动..."
    sleep 30

    # 检查容器状态
    docker-compose ps

    log_info "Docker 容器启动完成"
}

# 运行健康检查
health_check() {
    log_step "运行健康检查..."

    # 检查 MySQL
    if docker exec harness-mysql mysqladmin ping -h localhost -u root -p12345678 &> /dev/null; then
        log_info "✓ MySQL 服务正常"
    else
        log_error "✗ MySQL 服务异常"
        return 1
    fi

    # 检查后端服务
    if curl -f http://localhost:8080/api/users &> /dev/null; then
        log_info "✓ 后端服务正常"
    else
        log_error "✗ 后端服务异常"
        return 1
    fi

    # 检查前端服务
    if curl -f http://localhost/ &> /dev/null; then
        log_info "✓ 前端服务正常"
    else
        log_error "✗ 前端服务异常"
        return 1
    fi

    log_info "所有服务健康检查通过"
}

# 显示服务信息
show_service_info() {
    log_step "服务访问信息:"
    echo ""
    echo "=========================================="
    echo "🎉 Harness 工程管理系统部署成功！"
    echo "=========================================="
    echo ""
    echo "📱 前端访问地址: http://localhost"
    echo "🔧 后端API地址: http://localhost:8080/api"
    echo "🗄️  数据库地址: localhost:3306"
    echo ""
    echo "👤 默认登录账号:"
    echo "   用户名: admin"
    echo "   密码: admin123"
    echo ""
    echo "📝 作者: quanleilei"
    echo "📅 日期: 2026-04-20"
    echo "=========================================="
    echo ""
    echo "💡 提示:"
    echo "   - 查看日志: docker-compose logs -f"
    echo "   - 停止服务: docker-compose down"
    echo "   - 重启服务: docker-compose restart"
    echo ""
}

# 主函数
main() {
    echo ""
    echo "=========================================="
    echo "🚀 Harness 工程管理系统 - 自动化部署"
    echo "=========================================="
    echo ""

    # 执行部署步骤
    check_docker
    stop_containers
    clean_images
    build_backend
    build_frontend
    build_docker_images
    start_containers
    health_check
    show_service_info

    echo ""
    log_info "🎉 部署完成！"
    echo ""
}

# 捕获错误
trap 'log_error "部署失败！"; exit 1' ERR

# 执行主函数
main