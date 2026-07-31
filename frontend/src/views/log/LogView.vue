<template>
  <div class="log-view">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="操作类型">
          <el-select
            v-model="queryParams.operationType"
            placeholder="全部类型"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="item in operationTypes"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作人">
          <el-input
            v-model="queryParams.operator"
            placeholder="操作人"
            clearable
            style="width: 160px"
          />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="queryParams.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 260px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
          <el-button type="success" :icon="Download" @click="handleExport">
            导出
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 列表 -->
    <el-card shadow="never" class="table-card">
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="realName" label="操作人" width="120" />
        <el-table-column
          prop="operationType"
          label="操作类型"
          width="100"
          align="center"
        >
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.operationType)">
              {{ getTypeLabel(row.operationType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="targetType"
          label="操作对象"
          width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="operationContent"
          label="操作内容"
          min-width="200"
          show-overflow-tooltip
        />
        <el-table-column
          prop="createdAt"
          label="操作时间"
          width="170"
          align="center"
        />
        <el-table-column label="操作" width="100" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :icon="View"
              @click="handleDetail(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无数据" />
        </template>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="操作详情" width="760px">
      <el-descriptions v-if="detailData" :column="2" border>
        <el-descriptions-item label="操作人">
          {{ detailData.realName }}
        </el-descriptions-item>
        <el-descriptions-item label="操作类型">
          {{ getTypeLabel(detailData.operationType) }}
        </el-descriptions-item>
        <el-descriptions-item label="操作对象">
          {{ detailData.targetType }}
        </el-descriptions-item>
        <el-descriptions-item label="操作时间">
          {{ detailData.createdAt }}
        </el-descriptions-item>
        <el-descriptions-item label="操作内容" :span="2">
          {{ detailData.operationContent }}
        </el-descriptions-item>
      </el-descriptions>
      <el-row v-if="detailData" :gutter="16" style="margin-top: 16px">
        <el-col :span="12">
          <div class="json-title">修改前数据</div>
          <pre class="json-box">{{ formatJson(detailData.oldValue) }}</pre>
        </el-col>
        <el-col :span="12">
          <div class="json-title">修改后数据</div>
          <pre class="json-box">{{ formatJson(detailData.newValue) }}</pre>
        </el-col>
      </el-row>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh, Download, View } from '@element-plus/icons-vue'
import { getLogPage, exportLogs } from '../../api/log'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const operationTypes = [
  { value: 'CREATE', label: '新增' },
  { value: 'UPDATE', label: '修改' },
  { value: 'DELETE', label: '删除' },
  { value: 'IMPORT', label: '导入' },
  { value: 'EXPORT', label: '导出' },
  { value: 'LOGIN', label: '登录' },
  { value: 'LOGOUT', label: '登出' }
]

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  operationType: '',
  operator: '',
  dateRange: []
})

const getList = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: queryParams.pageNum,
      pageSize: queryParams.pageSize,
      operationType: queryParams.operationType,
      operator: queryParams.operator,
      startTime: queryParams.dateRange?.[0] || '',
      endTime: queryParams.dateRange?.[1] || ''
    }
    const res = await getLogPage(params)
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || []
    total.value = data.total || 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  getList()
}

const handleReset = () => {
  queryParams.operationType = ''
  queryParams.operator = ''
  queryParams.dateRange = []
  queryParams.pageNum = 1
  getList()
}

const getTypeLabel = (type) =>
  operationTypes.find((t) => t.value === type)?.label || type || '-'

const getTypeTag = (type) => {
  const map = {
    CREATE: 'success',
    UPDATE: 'warning',
    DELETE: 'danger',
    IMPORT: 'info',
    EXPORT: 'info',
    LOGIN: '',
    LOGOUT: 'info'
  }
  return map[type] || ''
}

// 详情弹窗
const detailVisible = ref(false)
const detailData = ref(null)
const handleDetail = (row) => {
  detailData.value = row
  detailVisible.value = true
}

// JSON 格式化
const formatJson = (data) => {
  if (!data) return '-'
  try {
    const obj = typeof data === 'string' ? JSON.parse(data) : data
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return String(data)
  }
}

// 导出
const handleExport = async () => {
  try {
    const params = {
      operationType: queryParams.operationType,
      operator: queryParams.operator,
      startTime: queryParams.dateRange?.[0] || '',
      endTime: queryParams.dateRange?.[1] || ''
    }
    const res = await exportLogs(params)
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `操作日志_${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (e) {
    // 错误由拦截器处理
  }
}

onMounted(() => {
  getList()
})
</script>

<style scoped>
.search-card {
  margin-bottom: 16px;
}
.table-card {
  margin-bottom: 16px;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.json-title {
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}
.json-box {
  background: #f5f7fa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 12px;
  max-height: 320px;
  overflow: auto;
  font-size: 12px;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
