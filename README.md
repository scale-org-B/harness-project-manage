# 🏗️ Harness 工程管理系统

<div align="center">

![Harness](https://img.shields.io/badge/Harness-工程管理系统-blue)
![Version](https://img.shields.io/badge/version-1.0.0-green)
![Author](https://img.shields.io/badge/author-quanleilei-orange)
![Date](https://img.shields.io/badge/date-2026--04--20-yellow)

基于 Harness 核心理念的工程管理系统 - 行为约束、权限管理、流程规范、风险应对、审计追踪

[![Vue](https://img.shields.io/badge/Vue-3.x-brightgreen)](https://vuejs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-5.7-blue)](https://www.mysql.com/)
[![Docker](https://img.shields.io/badge/Docker-支持-blue)](https://www.docker.com/)

</div>

---

## 📋 目录

- [项目简介](#项目简介)
- [核心功能](#核心功能)
- [技术架构](#技术架构)
- [快速开始](#快速开始)
- [项目结构](#项目结构)
- [配置说明](#配置说明)
- [功能模块](#功能模块)
- [API文档](#api文档)
- [部署指南](#部署指南)
- [测试说明](#测试说明)
- [开发指南](#开发指南)
- [常见问题](#常见问题)
- [贡献指南](#贡献指南)
- [作者信息](#作者信息)
- [许可证](#许可证)

---

## 🎯 项目简介

**Harness 工程管理系统** 是一个基于 Harness 核心理念设计的工程管理平台，旨在帮助企业建立规范的工程管理流程，提升团队协作效率，降低项目风险。

### Harness 的五大核心作用

1. **🔒 行为约束** - 定义和执行团队行为规范，预防违规操作
2. **👥 权限管理** - 精细化权限控制，确保数据安全
3. **📝 流程规范** - 标准化业务流程，提升工作效率
4. **⚠️ 风险应对** - 系统化风险管理，主动应对潜在威胁
5. **📊 审计追踪** - 全方位操作记录，支持合规审计

---

## 🚀 核心功能

### 1. 用户权限管理
- ✅ 用户CRUD操作
- ✅ 角色权限分配（管理员、普通用户、审计员）
- ✅ 用户认证和授权
- ✅ 密码加密存储
- ✅ 用户状态管理（启用/禁用）

### 2. 流程规范发布配置
- ✅ 流程策略定义和配置
- ✅ 流程版本控制
- ✅ 流程发布和停用管理
- ✅ 流程执行监控
- ✅ 支持多种流程类型（审批、评审、检查）

### 3. 风险记录跟踪状态维护
- ✅ 风险识别和登记
- ✅ 风险等级评估（低、中、高、严重）
- ✅ 应对措施跟踪
- ✅ 状态变更记录
- ✅ 风险评分和优先级管理

### 4. 日志审计追踪
- ✅ 操作日志记录
- ✅ 日志查询和检索
- ✅ 操作统计分析
- ✅ 异常行为监控
- ✅ 敏感操作告警

### 5. 行为约束配置及异常触发提醒
- ✅ 约束规则配置
- ✅ 规则激活/停用
- ✅ 违规次数统计
- ✅ 异常触发监控
- ✅ 告警提醒机制

---

## 🛠️ 技术架构

### 前端技术栈
```yaml
技术:
  框架: Vue 3.x
  构建工具: Vite 4.x
  UI组件库: Element Plus 2.x
  状态管理: Pinia 2.x
  路由管理: Vue Router 4.x
  HTTP客户端: Axios 1.x
  图标库: @element-plus/icons-vue
```

### 后端技术栈
```yaml
技术:
  框架: Spring Boot 2.7.18
  Java版本: JDK 1.8
  构建工具: Maven
  数据库: MySQL 5.7
  ORM框架: MyBatis-Plus 3.x
  连接池: Druid 1.x
  认证: JWT
  工具库: Hutool 5.x
```

### 容器化技术
```yaml
容器:
  容器引擎: Docker
  编排工具: Docker Compose
  Web服务器: Nginx (Alpine)
```

### Maven 坐标
```xml
<groupId>com.qll</groupId>
<artifactId>harness-project-service</artifactId>
<version>1.0.0</version>
```

---

## 🏁 快速开始

### 环境要求
```bash
# 必需环境
Node.js >= 14.x
JDK 1.8
Maven 3.x
Docker & Docker Compose

# 可选环境
Git (用于代码版本管理)
```

### 一键部署（推荐）
```bash
# 1. 克隆项目
git clone https://github.com/quanleilei2026/harness-project-manage.git
cd harness-project-manage

# 2. 执行自动化部署脚本
bash build-and-deploy.sh

# 3. 访问系统
# 前端: http://localhost
# 后端: http://localhost:8080/api
# 默认账号: admin / admin123
```

### 手动部署
```bash
# 1. 启动数据库
docker-compose up -d mysql

# 2. 构建后端
cd harness-project-service
mvn clean package -DskipTests

# 3. 构建前端
cd ../harness-project-web
npm install
npm run build

# 4. 启动服务
cd ..
docker-compose up -d

# 5. 访问系统
open http://localhost
```

---

## 📂 项目结构

```
harness-project-manage/
├── harness-project-web/              # 前端项目
│   ├── src/
│   │   ├── views/                   # 页面组件
│   │   │   ├── Login.vue           # 登录页面
│   │   │   ├── Dashboard.vue       # 控制台
│   │   │   ├── UserManagement.vue  # 用户管理
│   │   │   ├── WorkflowPolicyManagement.vue  # 流程策略
│   │   │   ├── RiskRecordManagement.vue     # 风险管理
│   │   │   ├── AuditLogView.vue    # 审计日志
│   │   │   └── BehaviorConstraintManagement.vue  # 行为约束
│   │   ├── router/                 # 路由配置
│   │   ├── main.js                 # 入口文件
│   │   └── App.vue                 # 根组件
│   ├── package.json                # 前端依赖
│   ├── vite.config.js              # Vite配置
│   ├── Dockerfile                  # 前端镜像
│   └── nginx.conf                  # Nginx配置
│
├── harness-project-service/         # 后端项目
│   ├── src/main/java/com/ll/
│   │   ├── entity/                 # 实体类
│   │   │   ├── SysUser.java        # 用户实体
│   │   │   ├── WorkflowPolicy.java # 流程策略实体
│   │   │   ├── RiskRecord.java     # 风险记录实体
│   │   │   ├── AuditLog.java       # 审计日志实体
│   │   │   └── BehaviorConstraint.java  # 行为约束实体
│   │   ├── repository/             # 数据访问层
│   │   ├── service/               # 业务逻辑层
│   │   ├── controller/            # 控制器层
│   │   ├── config/                # 配置类
│   │   └── HarnessProjectServiceApplication.java  # 主程序
│   ├── src/main/resources/
│   │   ├── application.yml        # 配置文件
│   │   └── db/schema.sql         # 数据库脚本
│   ├── pom.xml                   # Maven配置
│   └── Dockerfile                # 后端镜像
│
├── docker-compose.yml             # Docker编排
├── build-and-deploy.sh           # 自动化部署脚本
├── auto-test.js                  # 自动化测试脚本
└── README.md                     # 项目文档
```

---

## ⚙️ 配置说明

### 数据库配置
```yaml
# 位置: harness-project-service/src/main/resources/application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8mb4
    username: root
    password: 12345678
```

### 应用端口配置
```yaml
# 后端端口
server.port: 8080

# 前端端口 (通过nginx暴露)
ports:
  - "80:80"
```

### 默认用户账号
```bash
管理员: admin / admin123
测试用户: testuser / admin123
审计员: auditor / admin123
```

---

## 📱 功能模块

### 1. 控制台
提供系统整体概览，包括：
- 用户统计
- 策略统计
- 风险统计
- 日志统计
- 系统信息
- 核心功能入口

### 2. 用户管理
- 用户列表展示
- 用户创建和编辑
- 用户删除和状态管理
- 角色权限分配
- 密码重置功能

### 3. 流程策略管理
- 策略列表和查询
- 策略创建和配置
- 策略版本管理
- 策略发布和停用
- 策略执行监控

### 4. 风险管理
- 风险列表和查询
- 风险创建和评估
- 风险处理跟踪
- 紧急风险提醒
- 风险统计报表

### 5. 审计日志
- 日志查询和筛选
- 失败操作日志
- 敏感操作监控
- 日志统计分析
- 操作行为追溯

### 6. 行为约束
- 约束规则配置
- 违规次数统计
- 异常行为告警
- 约束启用/停用
- 约束效果评估

---

## 🔌 API文档

### 用户管理接口

#### 用户登录
```http
POST /api/users/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

#### 获取用户列表
```http
GET /api/users?page=1&size=10&role=USER&status=1
```

#### 创建用户
```http
POST /api/users
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123",
  "realName": "测试用户",
  "email": "test@example.com",
  "role": "USER"
}
```

### 流程策略接口

#### 获取策略列表
```http
GET /api/policies?page=1&size=10&status=1
```

#### 发布策略
```http
POST /api/policies/{id}/publish
```

#### 停用策略
```http
POST /api/policies/{id}/disable
```

### 风险管理接口

#### 获取风险列表
```http
GET /api/risks?page=1&size=10&riskLevel=HIGH
```

#### 关闭风险
```http
POST /api/risks/{id}/close
```

#### 获取紧急风险
```http
GET /api/risks/urgent
```

### 审计日志接口

#### 获取日志列表
```http
GET /api/audit-logs?page=1&size=10&operation=LOGIN
```

#### 获取失败日志
```http
GET /api/audit-logs/failed
```

### 行为约束接口

#### 获取约束列表
```http
GET /api/constraints?page=1&size=10&status=1
```

#### 启用约束
```http
POST /api/constraints/{id}/enable
```

---

## 🐳 部署指南

### Docker 部署
```bash
# 1. 构建镜像
docker-compose build

# 2. 启动服务
docker-compose up -d

# 3. 查看日志
docker-compose logs -f

# 4. 停止服务
docker-compose down

# 5. 重启服务
docker-compose restart
```

### 手动部署

#### 后端部署
```bash
# 1. 编译打包
cd harness-project-service
mvn clean package -DskipTests

# 2. 运行服务
java -jar target/harness-project-service.jar
```

#### 前端部署
```bash
# 1. 安装依赖
cd harness-project-web
npm install

# 2. 开发模式
npm run dev

# 3. 生产构建
npm run build

# 4. 预览构建
npm run preview
```

---

## 🧪 测试说明

### 自动化测试
```bash
# 安装测试依赖
npm install puppeteer chalk --save-dev

# 运行自动化测试
node auto-test.js
```

### 手动测试清单

#### 用户管理
- [ ] 用户登录功能
- [ ] 用户创建功能
- [ ] 用户编辑功能
- [ ] 用户删除功能
- [ ] 角色权限分配
- [ ] 密码修改功能

#### 流程策略
- [ ] 策略创建功能
- [ ] 策略发布功能
- [ ] 策略停用功能
- [ ] 版本升级功能
- [ ] 策略查询功能

#### 风险管理
- [ ] 风险识别功能
- [ ] 风险评估功能
- [ ] 风险处理跟踪
- [ ] 紧急风险提醒
- [ ] 风险统计报表

#### 审计日志
- [ ] 日志记录功能
- [ ] 日志查询功能
- [ ] 失败操作筛选
- [ ] 敏感操作监控
- [ ] 统计分析功能

#### 行为约束
- [ ] 约束配置功能
- [ ] 违规次数统计
- [ ] 异常行为告警
- [ ] 约束启用/停用
- [ ] 约束效果评估

---

## 👨‍💻 开发指南

### 前端开发

#### 添加新页面
```javascript
// 1. 在 src/views/ 创建新组件
// 2. 在 src/router/index.js 添加路由
{
  path: '/new-page',
  name: 'NewPage',
  component: () => import('../views/NewPage.vue'),
  meta: { title: '新页面' }
}
```

#### 调用API
```javascript
// 使用 fetch API
const response = await fetch('/api/users')
const result = await response.json()

// 或使用 axios
import axios from 'axios'
const { data } = await axios.get('/api/users')
```

### 后端开发

#### 添加新接口
```java
@RestController
@RequestMapping("/new-module")
public class NewModuleController {

    @GetMapping
    public ResponseEntity<Map<String, Object>> getList() {
        // 实现逻辑
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", dataList);
        return ResponseEntity.ok(response);
    }
}
```

#### 添加新实体
```java
@Data
@Entity
@Table(name = "new_table")
public class NewEntity {

    @TableId(type = IdType.AUTO)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 其他字段...
}
```

---

## ❓ 常见问题

### Q1: Docker 容器启动失败？
```bash
# 检查端口占用
netstat -an | grep 3306
netstat -an | grep 8080
netstat -an | grep 80

# 清理并重启
docker-compose down
docker-compose up -d
```

### Q2: 数据库连接失败？
```bash
# 检查MySQL容器状态
docker ps | grep mysql

# 查看MySQL日志
docker logs harness-mysql

# 进入MySQL容器
docker exec -it harness-mysql bash
mysql -u root -p12345678
```

### Q3: 前端页面无法访问？
```bash
# 检查nginx容器状态
docker ps | grep harness-web

# 查看nginx日志
docker logs harness-web

# 重启nginx容器
docker restart harness-web
```

### Q4: 后端API调用失败？
```bash
# 检查后端服务状态
docker ps | grep harness-service

# 查看后端日志
docker logs harness-service

# 测试API连接
curl http://localhost:8080/api/users
```

### Q5: 中文显示乱码？
```yaml
# 确保数据库配置正确
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/test?useUnicode=true&characterEncoding=utf8mb4

# 确保前端页面编码
<meta charset="UTF-8">
```

---

## 🤝 贡献指南

欢迎贡献代码！请遵循以下步骤：

1. Fork 项目
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

### 代码规范
- 前端遵循 ESLint 配置
- 后端遵循阿里巴巴Java开发手册
- 提交信息清晰描述更改内容
- 添加必要的注释和文档

---

## 👤 作者信息

**作者:** quanleilei

**邮箱:** quanleilei2026@example.com

**创建日期:** 2026-04-20

**项目地址:** https://github.com/quanleilei2026/harness-project-manage

---

## 📄 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

---

## 🌟 致谢

感谢以下开源项目：

- [Vue.js](https://vuejs.org/)
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Element Plus](https://element-plus.org/)
- [MySQL](https://www.mysql.com/)
- [Docker](https://www.docker.com/)

---

## 📞 联系方式

如有问题或建议，请通过以下方式联系：

- 📧 Email: quanleilei2026@example.com
- 🐙 GitHub: https://github.com/quanleilei2026
- 📝 Issues: https://github.com/quanleilei2026/harness-project-manage/issues

---

<div align="center">

**如果这个项目对您有帮助，请给个 ⭐️ 支持一下！**

Made with ❤️ by quanleilei

</div>