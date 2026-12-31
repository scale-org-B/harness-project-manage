-- ========================================
-- Harness 工程管理系统 - 数据库初始化脚本
-- ========================================
-- 作者: quanleilei
-- 日期: 2026-04-20
-- 数据库: MySQL 5.7
-- 字符集: utf8mb4 - 支持中文存储
-- ========================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS test
DEFAULT CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE test;

-- ========================================
-- 1. 用户管理表 (sys_user)
-- ========================================
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID - 主键',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名 - 登录账号，唯一',
    password VARCHAR(255) NOT NULL COMMENT '密码 - 加密存储',
    real_name VARCHAR(50) NOT NULL COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱地址',
    phone VARCHAR(20) COMMENT '联系电话',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色 - ADMIN管理员, USER普通用户, AUDITOR审计员',
    department VARCHAR(100) COMMENT '所属部门',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 - 1启用, 0禁用',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志 - 1删除, 0正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(500) COMMENT '备注说明',
    INDEX idx_username (username),
    INDEX idx_status (status),
    INDEX idx_department (department)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户管理表';

-- ========================================
-- 2. 流程策略表 (workflow_policy)
-- ========================================
DROP TABLE IF EXISTS workflow_policy;

CREATE TABLE workflow_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '策略ID - 主键',
    policy_name VARCHAR(100) NOT NULL COMMENT '策略名称',
    policy_code VARCHAR(50) NOT NULL UNIQUE COMMENT '策略编码 - 唯一标识',
    policy_type VARCHAR(50) NOT NULL COMMENT '策略类型 - APPROVAL审批, REVIEW评审, CHECK检查',
    policy_content TEXT NOT NULL COMMENT '策略内容 - JSON格式详细配置',
    version VARCHAR(20) NOT NULL DEFAULT '1.0' COMMENT '版本号',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态 - 1发布, 0草稿, -1停用',
    priority INT NOT NULL DEFAULT 0 COMMENT '优先级 - 数值越大优先级越高',
    effective_time DATETIME COMMENT '生效时间',
    expiry_time DATETIME COMMENT '失效时间',
    creator_id BIGINT COMMENT '创建人ID',
    updater_id BIGINT COMMENT '更新人ID',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(1000) COMMENT '备注说明',
    INDEX idx_policy_code (policy_code),
    INDEX idx_status (status),
    INDEX idx_type (policy_type),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id),
    FOREIGN KEY (updater_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='流程策略表';

-- ========================================
-- 3. 风险记录表 (risk_record)
-- ========================================
DROP TABLE IF EXISTS risk_record;

CREATE TABLE risk_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '风险ID - 主键',
    risk_name VARCHAR(200) NOT NULL COMMENT '风险名称',
    risk_code VARCHAR(50) NOT NULL UNIQUE COMMENT '风险编号 - 唯一标识',
    risk_level VARCHAR(20) NOT NULL COMMENT '风险等级 - LOW低, MEDIUM中, HIGH高, CRITICAL严重',
    risk_category VARCHAR(50) COMMENT '风险类别 - TECH技术, BUSINESS业务, SECURITY安全, COMPLIANCE合规',
    risk_description TEXT COMMENT '风险描述',
    impact_analysis TEXT COMMENT '影响分析',
    probability TINYINT COMMENT '发生概率 - 1-5级',
    impact_degree TINYINT COMMENT '影响程度 - 1-5级',
    risk_score DECIMAL(5,2) COMMENT '风险评分 - 概率×影响程度',
    mitigation_plan TEXT COMMENT '应对措施计划',
    owner_id BIGINT COMMENT '责任人ID',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' COMMENT '状态 - OPEN未处理, ASSESSING评估中, MITIGATING处理中, CLOSED已关闭, MONITORING监控中',
    identified_date DATE COMMENT '识别日期',
    target_close_date DATE COMMENT '目标关闭日期',
    actual_close_date DATE COMMENT '实际关闭日期',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    created_by VARCHAR(50) COMMENT '创建人',
    updated_by VARCHAR(50) COMMENT '更新人',
    remark VARCHAR(1000) COMMENT '备注说明',
    INDEX idx_risk_code (risk_code),
    INDEX idx_level (risk_level),
    INDEX idx_status (status),
    INDEX idx_owner (owner_id),
    FOREIGN KEY (owner_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='风险记录表';

-- ========================================
-- 4. 审计日志表 (audit_log)
-- ========================================
DROP TABLE IF EXISTS audit_log;

CREATE TABLE audit_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID - 主键',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation VARCHAR(100) NOT NULL COMMENT '操作类型 - LOGIN登录, CREATE创建, UPDATE更新, DELETE删除, QUERY查询',
    module VARCHAR(50) COMMENT '操作模块 - USER用户, POLICY策略, RISK风险, SYSTEM系统',
    function_name VARCHAR(100) COMMENT '功能名称',
    business_data VARCHAR(100) COMMENT '业务数据ID',
    request_method VARCHAR(10) COMMENT '请求方法 - GET, POST, PUT, DELETE',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    execution_time INT COMMENT '执行时长(毫秒)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 - 1成功, 0失败',
    error_message TEXT COMMENT '错误信息',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    INDEX idx_user_id (user_id),
    INDEX idx_operation (operation),
    INDEX idx_module (module),
    INDEX idx_create_time (create_time),
    INDEX idx_status (status),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='审计日志表';

-- ========================================
-- 5. 行为约束表 (behavior_constraint)
-- ========================================
DROP TABLE IF EXISTS behavior_constraint;

CREATE TABLE behavior_constraint (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '约束ID - 主键',
    constraint_name VARCHAR(100) NOT NULL COMMENT '约束名称',
    constraint_code VARCHAR(50) NOT NULL UNIQUE COMMENT '约束编码 - 唯一标识',
    constraint_type VARCHAR(50) NOT NULL COMMENT '约束类型 - FREQUENCY频率, PERMISSION权限, TIME时段, DATA数据',
    target_module VARCHAR(50) COMMENT '目标模块',
    target_role VARCHAR(50) COMMENT '目标角色',
    rule_config TEXT NOT NULL COMMENT '规则配置 - JSON格式',
    alert_threshold INT COMMENT '告警阈值',
    alert_action VARCHAR(100) COMMENT '告警动作 - EMAIL邮件, SMS短信, BLOCK阻止, LOG记录',
    alert_recipients VARCHAR(500) COMMENT '告警接收人',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 - 1启用, 0停用',
    violation_count INT NOT NULL DEFAULT 0 COMMENT '违规次数',
    last_violation_time DATETIME COMMENT '最后违规时间',
    creator_id BIGINT COMMENT '创建人ID',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    remark VARCHAR(1000) COMMENT '备注说明',
    INDEX idx_constraint_code (constraint_code),
    INDEX idx_type (constraint_type),
    INDEX idx_status (status),
    INDEX idx_target_module (target_module),
    FOREIGN KEY (creator_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行为约束表';

-- ========================================
-- 6. 行为违规记录表 (behavior_violation)
-- ========================================
DROP TABLE IF EXISTS behavior_violation;

CREATE TABLE behavior_violation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '违规ID - 主键',
    constraint_id BIGINT NOT NULL COMMENT '约束ID',
    user_id BIGINT NOT NULL COMMENT '违规用户ID',
    username VARCHAR(50) COMMENT '违规用户名',
    violation_type VARCHAR(50) COMMENT '违规类型',
    violation_description TEXT COMMENT '违规描述',
    violation_data TEXT COMMENT '违规数据',
    action_taken VARCHAR(50) COMMENT '采取动作',
    handled TINYINT NOT NULL DEFAULT 0 COMMENT '处理状态 - 1已处理, 0未处理',
    handler_id BIGINT COMMENT '处理人ID',
    handle_time DATETIME COMMENT '处理时间',
    handle_result VARCHAR(500) COMMENT '处理结果',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标志',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '违规时间',
    remark VARCHAR(1000) COMMENT '备注说明',
    INDEX idx_constraint_id (constraint_id),
    INDEX idx_user_id (user_id),
    INDEX idx_create_time (create_time),
    INDEX idx_handled (handled),
    FOREIGN KEY (constraint_id) REFERENCES behavior_constraint(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (handler_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行为违规记录表';

-- ========================================
-- 初始化数据
-- ========================================

-- 插入默认管理员用户 (密码: admin123)
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, status, created_by)
VALUES ('admin', 'admin123', '系统管理员', 'admin@harness.com', '13800138000', 'ADMIN', '技术部', 1, 'system');

-- 插入测试用户
INSERT INTO sys_user (username, password, real_name, email, phone, role, department, status, created_by)
VALUES
('testuser', 'admin123', '测试用户', 'test@harness.com', '13800138001', 'USER', '业务部', 1, 'admin'),
('auditor', 'admin123', '审计员', 'auditor@harness.com', '13800138002', 'AUDITOR', '审计部', 1, 'admin');

-- 插入示例流程策略
INSERT INTO workflow_policy (policy_name, policy_code, policy_type, policy_content, version, status, priority, creator_id, remark)
VALUES
('项目审批流程', 'WF_PROJECT_APPROVAL', 'APPROVAL', '{"steps":[{"name":"部门审批","approvers":["manager"]},{"name":"技术审批","approvers":["tech_lead"]}]}', '1.0', 1, 100, 1, '项目立项审批流程'),
('代码评审流程', 'WF_CODE_REVIEW', 'REVIEW', '{"min_reviewers":2,"required_roles":["senior_dev"]}', '1.0', 1, 90, 1, '代码合并前必须评审'),
('安全检查流程', 'WF_SECURITY_CHECK', 'CHECK', '{"check_items":["sql注入","xss攻击","权限验证"]}', '1.0', 1, 95, 1, '上线前安全检查');

-- 插入示例风险记录
INSERT INTO risk_record (risk_name, risk_code, risk_level, risk_category, risk_description, probability, impact_degree, risk_score, owner_id, status, identified_date)
VALUES
('数据库性能风险', 'RISK_DB_001', 'HIGH', 'TECH', '数据库查询性能可能影响系统响应', 4, 4, 16.00, 2, 'ASSESSING', '2026-04-20'),
('权限泄露风险', 'RISK_SEC_001', 'CRITICAL', 'SECURITY', '用户权限管理存在泄露隐患', 3, 5, 15.00, 2, 'OPEN', '2026-04-20');

-- 插入示例行为约束
INSERT INTO behavior_constraint (constraint_name, constraint_code, constraint_type, target_module, rule_config, alert_threshold, alert_action, creator_id)
VALUES
('登录频率限制', 'CONST_LOGIN_FREQ', 'FREQUENCY', 'LOGIN', '{"max_attempts":5,"time_window":300}', 5, 'BLOCK', 1),
('数据导出限制', 'CONST_DATA_EXPORT', 'PERMISSION', 'DATA', '{"max_records":10000,"require_approval":true}', 1, 'LOG', 1);

-- ========================================
-- 索引优化建议
-- ========================================
-- 对于大数据量场景，建议添加以下复合索引：
-- CREATE INDEX idx_audit_log_user_time ON audit_log(user_id, create_time);
-- CREATE INDEX idx_risk_owner_status ON risk_record(owner_id, status);
-- CREATE INDEX idx_constraint_type_status ON behavior_constraint(constraint_type, status);

-- ========================================
-- 数据库性能优化参数建议
-- ========================================
-- innodb_buffer_pool_size = 2G
-- innodb_log_file_size = 256M
-- max_connections = 200
-- query_cache_size = 128M