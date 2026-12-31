# ========================================
# Harness 工程管理系统 - 后端 Dockerfile
# ========================================
# 多阶段构建 - 避免文件锁定问题
# ========================================

# 第一阶段：构建
FROM maven:3.8-openjdk-8 AS builder

WORKDIR /app

# 复制pom.xml并下载依赖（利用Docker层缓存）
COPY pom.xml .
RUN mvn dependency:go-offline

# 复制源代码
COPY src ./src

# 构建应用（跳过测试以加快速度）
RUN mvn clean package -DskipTests -B

# 第二阶段：运行时环境
FROM eclipse-temurin:8-jre-alpine

WORKDIR /app

# 从构建阶段复制jar文件
COPY --from=builder /app/target/harness-project-service.jar app.jar

# 暴露端口
EXPOSE 8080

# 设置时区
ENV TZ=Asia/Shanghai
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/${TZ} /etc/localtime && \
    echo ${TZ} > /etc/timezone && \
    apk del tzdata

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8080/api/users || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "app.jar"]