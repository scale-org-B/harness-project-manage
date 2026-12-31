package com.ll.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域配置类
 *
 * 功能说明:
 * - 配置前后端分离的跨域请求支持
 * - 允许前端应用访问后端API
 * - 支持多种HTTP方法和请求头
 * - 配置凭证传递支持
 *
 * 配置说明:
 * - 允许所有域名访问 (开发环境)
 * - 允许所有HTTP方法 (GET, POST, PUT, DELETE等)
 * - 允许携带认证信息 (Cookie、Authorization等)
 * - 预检请求缓存时间: 3600秒
 *
 * 生产环境建议:
 * - 限制允许的域名
 * - 限制允许的HTTP方法
 * - 限制允许的请求头
 *
 * 作者: quanleilei
 * 创建日期: 2026-04-20
 */
@Configuration
public class CorsConfig {

    /**
     * 配置 CORS 过滤器
     *
     * @return CORS 过滤器 Bean
     */
    @Bean
    public CorsFilter corsFilter() {
        // 创建 CORS 配置源
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

        // 创建 CORS 配置
        CorsConfiguration config = new CorsConfiguration();

        // 允许凭证传递 (Cookie、Authorization 等)
        config.setAllowCredentials(true);

        // 允许所有域名访问 (开发环境配置)
        // 生产环境建议指定具体域名，如: addAllowedOrigin("http://example.com")
        config.addAllowedOriginPattern("*");

        // 允许所有请求头
        config.addAllowedHeader("*");

        // 允许所有 HTTP 方法
        config.addAllowedMethod("*");

        // 预检请求缓存时间 (秒)
        config.setMaxAge(3600L);

        // 注册 CORS 配置到所有路径
        source.registerCorsConfiguration("/**", config);

        // 返回 CORS 过滤器
        return new CorsFilter(source);
    }
}