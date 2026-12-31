<template>
  <div class="constraint-management">
    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="约束名称/编码" clearable />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.constraintType" placeholder="请选择类型" clearable>
              <el-option label="全部" value="" />
              <el-option label="频率约束" value="FREQUENCY" />
              <el-option label="权限约束" value="PERMISSION" />
              <el-option label="时段约束" value="TIME" />
              <el-option label="数据约束" value="DATA" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="actions">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增约束
          </el-button>
          <el-button type="warning" @click="getAlertConstraints">
            <el-icon><Warning /></el-icon>
            告警约束
          </el-button>
        </div>
      </div>

      <el-table :data="constraintList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="constraintName" label="约束名称" width="180" />
        <el-table-column prop="constraintCode" label="约束编码" width="150" />
        <el-table-column prop="constraintType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.constraintType === 'FREQUENCY'" type="primary">频率约束</el-tag>
            <el-tag v-else-if="row.constraintType === 'PERMISSION'" type="success">权限约束</el-tag>
            <el-tag v-else-if="row.constraintType === 'TIME'" type="warning">时段约束</el-tag>
            <el-tag v-else-if="row.constraintType === 'DATA'" type="info">数据约束</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetModule" label="目标模块" width="120" />
        <el-table-column prop="alertThreshold" label="告警阈值" width="100" />
        <el-table-column prop="violationCount" label="违规次数" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.violationCount > 0" type="danger">{{ row.violationCount }}</el-tag>
            <el-tag v-else type="success">{{ row.violationCount }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">启用</el-tag>
            <el-tag v-else type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleEnable(row)" v-if="row.status !== 1">启用</el-button>
            <el-button type="warning" size="small" @click="handleDisable(row)" v-if="row.status === 1">停用</el-button>
            <el-button type="info" size="small" @click="handleResetViolations(row)">重置违规</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="getConstraintList"
          @current-change="getConstraintList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const constraintList = ref([])

const searchForm = reactive({
  keyword: '',
  constraintType: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getConstraintList = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })

    const response = await fetch(`/api/constraints?${params}`)
    const result = await response.json()

    if (result.success) {
      constraintList.value = result.data
      pagination.total = result.total
    }
  } catch (error) {
    ElMessage.error('获取约束列表失败')
  } finally {
    loading.value = false
  }
}

const getAlertConstraints = async () => {
  try {
    const response = await fetch('/api/constraints/alert')
    const result = await response.json()
    if (result.success) {
      constraintList.value = result.data
      pagination.total = result.data.length
      ElMessage.success(`找到 ${result.data.length} 个告警约束`)
    }
  } catch (error) {
    ElMessage.error('获取告警约束失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  getConstraintList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', constraintType: '', status: '' })
  handleSearch()
}

const handleAdd = () => { ElMessage.info('新增功能开发中') }
const handleEdit = (row) => { ElMessage.info('编辑功能开发中') }

const handleEnable = async (row) => {
  try {
    const response = await fetch(`/api/constraints/${row.id}/enable`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('启用成功')
      getConstraintList()
    }
  } catch (error) {
    ElMessage.error('启用失败')
  }
}

const handleDisable = async (row) => {
  try {
    const response = await fetch(`/api/constraints/${row.id}/disable`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('停用成功')
      getConstraintList()
    }
  } catch (error) {
    ElMessage.error('停用失败')
  }
}

const handleResetViolations = async (row) => {
  try {
    const response = await fetch(`/api/constraints/${row.id}/reset-violations`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('重置成功')
      getConstraintList()
    }
  } catch (error) {
    ElMessage.error('重置失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除此约束吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        const response = await fetch(`/api/constraints/${row.id}`, { method: 'DELETE' })
        const result = await response.json()
        if (result.success) {
          ElMessage.success('删除成功')
          getConstraintList()
        }
      } catch (error) {
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

onMounted(() => {
  getConstraintList()
})
</script>

<style scoped>
.constraint-management .toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.constraint-management .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>