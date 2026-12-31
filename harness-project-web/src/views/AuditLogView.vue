<template>
  <div class="audit-log-view">
    <el-card>
      <div class="toolbar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="操作">
            <el-select v-model="searchForm.operation" placeholder="请选择操作" clearable>
              <el-option label="全部" value="" />
              <el-option label="登录" value="LOGIN" />
              <el-option label="创建" value="CREATE" />
              <el-option label="更新" value="UPDATE" />
              <el-option label="删除" value="DELETE" />
              <el-option label="查询" value="QUERY" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
              <el-option label="全部" value="" />
              <el-option label="成功" :value="1" />
              <el-option label="失败" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
        <div class="actions">
          <el-button type="danger" @click="getFailedLogs">
            <el-icon><Warning /></el-icon>
            失败日志
          </el-button>
          <el-button type="warning" @click="getSensitiveLogs">
            <el-icon><Lock /></el-icon>
            敏感操作
          </el-button>
        </div>
      </div>

      <el-table :data="logList" border style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="operation" label="操作" width="100" />
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="requestMethod" label="方法" width="80" />
        <el-table-column prop="requestUrl" label="请求URL" width="200" show-overflow-tooltip />
        <el-table-column prop="ipAddress" label="IP地址" width="120" />
        <el-table-column prop="executionTime" label="耗时(ms)" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">成功</el-tag>
            <el-tag v-else type="danger">失败</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next"
          @size-change="getLogList"
          @current-change="getLogList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const logList = ref([])

const searchForm = reactive({
  operation: '',
  status: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getLogList = async () => {
  loading.value = true
  try {
    const params = new URLSearchParams({
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    })

    const response = await fetch(`/api/audit-logs?${params}`)
    const result = await response.json()

    if (result.success) {
      logList.value = result.data
      pagination.total = result.total
    }
  } catch (error) {
    ElMessage.error('获取日志列表失败')
  } finally {
    loading.value = false
  }
}

const getFailedLogs = async () => {
  try {
    const response = await fetch('/api/audit-logs/failed')
    const result = await response.json()
    if (result.success) {
      logList.value = result.data
      pagination.total = result.data.length
      ElMessage.success(`找到 ${result.data.length} 条失败日志`)
    }
  } catch (error) {
    ElMessage.error('获取失败日志失败')
  }
}

const getSensitiveLogs = async () => {
  try {
    const response = await fetch('/api/audit-logs/sensitive')
    const result = await response.json()
    if (result.success) {
      logList.value = result.data
      pagination.total = result.data.length
      ElMessage.success(`找到 ${result.data.length} 条敏感操作日志`)
    }
  } catch (error) {
    ElMessage.error('获取敏感操作日志失败')
  }
}

const handleSearch = () => {
  pagination.page = 1
  getLogList()
}

const handleReset = () => {
  Object.assign(searchForm, { operation: '', status: '' })
  handleSearch()
}

const handleDetail = (row) => {
  ElMessage.info('详情功能开发中')
}

onMounted(() => {
  getLogList()
})
</script>

<style scoped>
.audit-log-view .toolbar {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
}

.audit-log-view .pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>