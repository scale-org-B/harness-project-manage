<template>
  <div class="risk-management">
    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="风险名称/编号" clearable />
          </el-form-item>
          <el-form-item label="等级">
            <el-select v-model="searchForm.riskLevel" placeholder="请选择等级" clearable>
              <el-option label="全部" value="" />
              <el-option label="严重" value="CRITICAL" />
              <el-option label="高" value="HIGH" />
              <el-option label="中" value="MEDIUM" />
              <el-option label="低" value="LOW" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="未处理" value="OPEN" />
              <el-option label="评估中" value="ASSESSING" />
              <el-option label="处理中" value="MITIGATING" />
              <el-option label="已关闭" value="CLOSED" />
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
            新增风险
          </el-button>
          <el-button type="warning" @click="getUrgentRisks">
            <el-icon><Warning /></el-icon>
            紧急风险
          </el-button>
        </div>
      </div>

      <el-table :data="riskList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="riskName" label="风险名称" width="180" />
        <el-table-column prop="riskCode" label="风险编号" width="150" />
        <el-table-column prop="riskLevel" label="等级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.riskLevel === 'CRITICAL'" type="danger">严重</el-tag>
            <el-tag v-else-if="row.riskLevel === 'HIGH'" type="warning">高</el-tag>
            <el-tag v-else-if="row.riskLevel === 'MEDIUM'" type="info">中</el-tag>
            <el-tag v-else-if="row.riskLevel === 'LOW'" type="success">低</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="riskCategory" label="类别" width="100" />
        <el-table-column prop="riskScore" label="评分" width="80" />
        <el-table-column prop="ownerId" label="责任人" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 'OPEN'" type="danger">未处理</el-tag>
            <el-tag v-else-if="row.status === 'ASSESSING'" type="warning">评估中</el-tag>
            <el-tag v-else-if="row.status === 'MITIGATING'" type="info">处理中</el-tag>
            <el-tag v-else-if="row.status === 'CLOSED'" type="success">已关闭</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="targetCloseDate" label="目标关闭日期" width="120" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handleStart(row)" v-if="row.status === 'OPEN'">开始处理</el-button>
            <el-button type="info" size="small" @click="handleClose(row)" v-if="row.status !== 'CLOSED'">关闭</el-button>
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
          @size-change="getRiskList"
          @current-change="getRiskList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const riskList = ref([])

const searchForm = reactive({
  keyword: '',
  riskLevel: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getRiskList = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })

    const response = await fetch(`/api/risks?${params}`)
    const result = await response.json()

    if (result.success) {
      riskList.value = result.data
      pagination.total = result.total
    }
  } catch (error) {
    ElMessage.error('获取风险列表失败')
  } finally {
    loading.value = false
  }
}

const getUrgentRisks = async () => {
  try {
    const response = await fetch('/api/risks/urgent')
    const result = await response.json()
    if (result.success) {
      riskList.value = result.data
      pagination.total = result.data.length
      ElMessage.success(`找到 ${result.data.length} 个紧急风险`)
    }
  } catch (error) {
    ElMessage.error('获取紧急风险失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  getRiskList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', riskLevel: '', status: '' })
  handleSearch()
}

const handleAdd = () => { ElMessage.info('新增功能开发中') }
const handleEdit = (row) => { ElMessage.info('编辑功能开发中') }

const handleStart = async (row) => {
  try {
    const response = await fetch(`/api/risks/${row.id}/start`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('开始处理成功')
      getRiskList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleClose = async (row) => {
  try {
    const response = await fetch(`/api/risks/${row.id}/close`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('关闭成功')
      getRiskList()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除此风险吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        const response = await fetch(`/api/risks/${row.id}`, { method: 'DELETE' })
        const result = await response.json()
        if (result.success) {
          ElMessage.success('删除成功')
          getRiskList()
        }
      } catch (error) {
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

onMounted(() => {
  getRiskList()
})
</script>

<style scoped>
.risk-management .toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.risk-management .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>