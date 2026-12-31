<template>
  <div class="policy-management">
    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="关键词">
            <el-input v-model="searchForm.keyword" placeholder="策略名称/编码" clearable />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="searchForm.policyType" placeholder="请选择类型" clearable>
              <el-option label="全部" value="" />
              <el-option label="审批流程" value="APPROVAL" />
              <el-option label="评审流程" value="REVIEW" />
              <el-option label="检查流程" value="CHECK" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="已发布" :value="1" />
              <el-option label="草稿" :value="0" />
              <el-option label="停用" :value="-1" />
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
            新增策略
          </el-button>
        </div>
      </div>

      <el-table :data="policyList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="policyName" label="策略名称" width="180" />
        <el-table-column prop="policyCode" label="策略编码" width="150" />
        <el-table-column prop="policyType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.policyType === 'APPROVAL'" type="primary">审批流程</el-tag>
            <el-tag v-else-if="row.policyType === 'REVIEW'" type="success">评审流程</el-tag>
            <el-tag v-else-if="row.policyType === 'CHECK'" type="warning">检查流程</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已发布</el-tag>
            <el-tag v-else-if="row.status === 0" type="info">草稿</el-tag>
            <el-tag v-else-if="row.status === -1" type="danger">停用</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="priority" label="优先级" width="80" />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="280">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" size="small" @click="handlePublish(row)" v-if="row.status !== 1">发布</el-button>
            <el-button type="warning" size="small" @click="handleDisable(row)" v-if="row.status === 1">停用</el-button>
            <el-button type="info" size="small" @click="handleUpgrade(row)">升级版本</el-button>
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
          @size-change="getUserList"
          @current-change="getUserList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const policyList = ref([])

const searchForm = reactive({
  keyword: '',
  policyType: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getUserList = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })

    const response = await fetch(`/api/policies?${params}`)
    const result = await response.json()

    if (result.success) {
      policyList.value = result.data
      pagination.total = result.total
    }
  } catch (error) {
    ElMessage.error('获取策略列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  getUserList()
}

const handleReset = () => {
  Object.assign(searchForm, { keyword: '', policyType: '', status: '' })
  handleSearch()
}

const handleAdd = () => {
  ElMessage.info('新增功能开发中')
}

const handleEdit = (row) => {
  ElMessage.info('编辑功能开发中')
}

const handlePublish = async (row) => {
  try {
    const response = await fetch(`/api/policies/${row.id}/publish`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('发布成功')
      getUserList()
    }
  } catch (error) {
    ElMessage.error('发布失败')
  }
}

const handleDisable = async (row) => {
  try {
    const response = await fetch(`/api/policies/${row.id}/disable`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('停用成功')
      getUserList()
    }
  } catch (error) {
    ElMessage.error('停用失败')
  }
}

const handleUpgrade = async (row) => {
  try {
    const response = await fetch(`/api/policies/${row.id}/upgrade`, { method: 'POST' })
    const result = await response.json()
    if (result.success) {
      ElMessage.success('版本升级成功')
      getUserList()
    }
  } catch (error) {
    ElMessage.error('版本升级失败')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除此策略吗？', '提示', { type: 'warning' })
    .then(async () => {
      try {
        const response = await fetch(`/api/policies/${row.id}`, { method: 'DELETE' })
        const result = await response.json()
        if (result.success) {
          ElMessage.success('删除成功')
          getUserList()
        }
      } catch (error) {
        ElMessage.error('删除失败')
      }
    })
    .catch(() => {})
}

onMounted(() => {
  getUserList()
})
</script>

<style scoped>
.policy-management .toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.policy-management .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>