<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff;">
              <el-icon size="24"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.userCount || 0 }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a;">
              <el-icon size="24"><Document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.policyCount || 0 }}</div>
              <div class="stat-label">流程策略</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c;">
              <el-icon size="24"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.riskCount || 0 }}</div>
              <div class="stat-label">风险记录</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="24" :sm="12" :md="8" :lg="6" :xl="4">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c;">
              <el-icon size="24"><DocumentCopy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.logCount || 0 }}</div>
              <div class="stat-label">审计日志</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 系统信息 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>系统信息</span>
            </div>
          </template>

          <el-descriptions :column="1" border>
            <el-descriptions-item label="系统名称">Harness 工程管理系统</el-descriptions-item>
            <el-descriptions-item label="系统版本">v1.0.0</el-descriptions-item>
            <el-descriptions-item label="作者">quanleilei</el-descriptions-item>
            <el-descriptions-item label="创建日期">2026-04-20</el-descriptions-item>
            <el-descriptions-item label="系统架构">前后端分离</el-descriptions-item>
            <el-descriptions-item label="技术栈">Vue 3 + Spring Boot + MySQL</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <!-- 核心功能 -->
      <el-col :xs="24" :sm="24" :md="12" :lg="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>核心功能</span>
            </div>
          </template>

          <div class="feature-list">
            <div class="feature-item">
              <el-icon color="#409eff"><User /></el-icon>
              <div class="feature-content">
                <div class="feature-title">权限管理</div>
                <div class="feature-desc">用户认证、授权、角色管理</div>
              </div>
            </div>

            <div class="feature-item">
              <el-icon color="#67c23a"><Document /></el-icon>
              <div class="feature-content">
                <div class="feature-title">流程规范</div>
                <div class="feature-desc">流程策略定义、版本控制、发布管理</div>
              </div>
            </div>

            <div class="feature-item">
              <el-icon color="#e6a23c"><Warning /></el-icon>
              <div class="feature-content">
                <div class="feature-title">风险应对</div>
                <div class="feature-desc">风险识别、评估、跟踪、状态维护</div>
              </div>
            </div>

            <div class="feature-item">
              <el-icon color="#f56c6c"><DocumentCopy /></el-icon>
              <div class="feature-content">
                <div class="feature-title">审计追踪</div>
                <div class="feature-desc">操作日志记录、查询、统计分析</div>
              </div>
            </div>

            <div class="feature-item">
              <el-icon color="#909399"><Lock /></el-icon>
              <div class="feature-content">
                <div class="feature-title">行为约束</div>
                <div class="feature-desc">约束配置、违规监控、异常提醒</div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷操作 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>快捷操作</span>
            </div>
          </template>

          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/users')">
              <el-icon><User /></el-icon>
              用户管理
            </el-button>

            <el-button type="success" @click="$router.push('/policies')">
              <el-icon><Document /></el-icon>
              流程策略
            </el-button>

            <el-button type="warning" @click="$router.push('/risks')">
              <el-icon><Warning /></el-icon>
              风险管理
            </el-button>

            <el-button type="info" @click="$router.push('/audit-logs')">
              <el-icon><DocumentCopy /></el-icon>
              审计日志
            </el-button>

            <el-button type="default" @click="$router.push('/constraints')">
              <el-icon><Lock /></el-icon>
              行为约束
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'

const statistics = ref({
  userCount: 0,
  policyCount: 0,
  riskCount: 0,
  logCount: 0
})

// 模拟统计数据
onMounted(() => {
  statistics.value = {
    userCount: 3,
    policyCount: 3,
    riskCount: 2,
    logCount: 0
  }
})
</script>

<style scoped>
.dashboard {
  width: 100%;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.feature-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 10px;
  border-radius: 6px;
  background: #f8f9fa;
}

.feature-content {
  flex: 1;
}

.feature-title {
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.feature-desc {
  font-size: 12px;
  color: #666;
}

.quick-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.quick-actions .el-button {
  display: flex;
  align-items: center;
  gap: 5px;
}
</style>