package com.ll;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Harness 工程管理系统 - 后端服务主程序
 *
 * 功能说明:
 * - Spring Boot 应用程序入口
 * - 自动配置组件扫描
 * - 启用 MyBatis Mapper 扫描
 * - 启用事务管理
 * - 支持数据持久化和业务逻辑处理
 *
 * 技术栈:
 * - Spring Boot 2.7.18
 * - MyBatis-Plus 3.5.5
 * - MySQL 5.7
 * - Druid 连接池
 * - JWT 认证
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@SpringBootApplication
@EnableTransactionManagement
@MapperScan("com.ll.repository")
public class HarnessProjectServiceApplication {

    /**
     * 应用程序主入口
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用
        SpringApplication.run(HarnessProjectServiceApplication.class, args);

        System.out.println("========================================");
        System.out.println("Harness 工程管理系统启动成功!");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("作者: quanleilei");
        System.out.println("日期: 2026-04-20");
        System.out.println("========================================");
    }
}