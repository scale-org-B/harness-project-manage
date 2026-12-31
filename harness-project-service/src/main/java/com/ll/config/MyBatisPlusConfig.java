package com.ll.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 配置类
 *
 * 功能说明:
 * - 配置 MyBatis-Plus 分页插件
 * - 支持多种数据库的分页查询
 * - 优化分页性能
 *
 * 配置特性:
 * - 自动识别数据库类型
 * - 支持 MySQL、PostgreSQL、Oracle 等多种数据库
 * - 提供高效的分页查询实现
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 配置 MyBatis-Plus 拦截器
     *
     * @return MyBatis-Plus 拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();

        // 添加分页插件
        // MySQL 数据库使用 DbType.MYSQL
        // 如需支持其他数据库，请修改对应的 DbType
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);

        // 设置请求的页面大于最大页后的操作
        // true: 回到首页
        // false: 继续请求 (默认 false)
        paginationInterceptor.setOverflow(false);

        // 设置单页分页条数限制 (默认无限制)
        // 设置为 500 表示单页最多返回 500 条记录
        paginationInterceptor.setMaxLimit(500L);

        // 添加分页拦截器到拦截器链
        interceptor.addInnerInterceptor(paginationInterceptor);

        return interceptor;
    }
}