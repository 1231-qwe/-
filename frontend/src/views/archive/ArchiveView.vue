<template>
  <div class="archive-view">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="产品名称/型号/项目"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="产品分类">
          <el-select
            v-model="queryParams.categoryId"
            placeholder="全部分类"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="item in categoryList"
              :key="item.categoryId"
              :label="item.categoryName"
              :value="item.categoryId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="所属项目">
          <el-select
            v-model="queryParams.projectId"
            placeholder="全部项目"
            clearable
            style="width: 160px"
          >
            <el-option
              v-for="item in projectList"
              :key="item.projectId"
              :label="item.projectName"
              :value="item.projectId"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 操作按钮 + 表格 -->
    <el-card shadow="never" class="table-card">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">
          新增
        </el-button>
        <el-button type="success" :icon="Upload" @click="openImport">
          批量导入
        </el-button>
        <el-button
          type="warning"
          :icon="Download"
          :disabled="!selectedIds.length"
          @click="handleExport"
        >
          批量导出<span v-if="selectedIds.length">（{{ selectedIds.length }}条）</span>
        </el-button>
        <el-button
          type="danger"
          :icon="Delete"
          :disabled="!selectedIds.length"
          @click="handleBatchDelete"
        >
          批量删除
        </el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="tableData"
        border
        stripe
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="50" align="center" />
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column
          prop="productName"
          label="产品名称"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="productModel"
          label="型号"
          width="140"
          show-overflow-tooltip
        />
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column
          prop="standardPrice"
          label="单价(元)"
          width="120"
          align="right"
        >
          <template #default="{ row }">
            {{ formatPrice(row.standardPrice) }}
          </template>
        </el-table-column>
        <el-table-column
          prop="projectName"
          label="所属项目"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column
          prop="updatedAt"
          label="更新时间"
          width="170"
          align="center"
        />
        <el-table-column label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :icon="Edit"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              :icon="Delete"
              @click="handleDelete(row)"
            >
              删除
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
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="getList"
          @current-change="getList"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="formTitle"
      width="760px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="产品名称" prop="productName">
              <el-input v-model="form.productName" placeholder="请输入产品名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="产品型号" prop="productModel">
              <el-input
                v-model="form.productModel"
                placeholder="请输入产品型号"
                @blur="checkDuplicateData"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="产品分类" prop="categoryId">
              <el-select
                v-model="form.categoryId"
                placeholder="请选择分类"
                style="width: 100%"
              >
                <el-option
                  v-for="item in categoryList"
                  :key="item.categoryId"
                  :label="item.categoryName"
                  :value="item.categoryId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="标准单价" prop="standardPrice">
              <el-input-number
                v-model="form.standardPrice"
                :min="0"
                :precision="2"
                style="width: 100%"
                controls-position="right"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="所属项目" prop="projectId">
              <el-select
                v-model="form.projectId"
                placeholder="请选择项目"
                style="width: 100%"
                @change="onProjectChange"
              >
                <el-option
                  v-for="item in projectList"
                  :key="item.projectId"
                  :label="item.projectName"
                  :value="item.projectId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="项目编号">
              <el-input
                v-model="form.projectCode"
                placeholder="选择项目后自动带出"
                disabled
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="项目负责人">
          <el-input
            v-model="form.projectLeader"
            placeholder="选择项目后自动带出"
            disabled
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="form.remarks"
            type="textarea"
            :rows="3"
            placeholder="请输入备注"
          />
        </el-form-item>
        <el-form-item label="附件上传">
          <FileUpload v-model="form.attachments" :auto-upload="true" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="submitLoading"
          @click="submitForm"
        >
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 导入弹窗 -->
    <el-dialog v-model="importVisible" title="批量导入" width="520px">
      <el-alert
        title="请先下载导入模板，按模板格式填写后上传"
        type="info"
        :closable="false"
        show-icon
        style="margin-bottom: 16px"
      />
      <div style="margin-bottom: 16px">
        <el-button
          type="primary"
          link
          :icon="Download"
          @click="handleDownloadTemplate"
        >
          下载导入模板
        </el-button>
      </div>
      <el-upload
        ref="importUploadRef"
        drag
        action="/api/archive/import"
        :headers="uploadHeaders"
        accept=".xlsx,.xls"
        :limit="1"
        :on-success="handleImportSuccess"
        :on-error="handleImportError"
        :on-exceed="handleExceedLimit"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或<em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">仅支持 .xlsx / .xls 格式文件</div>
        </template>
      </el-upload>
      <div v-if="importResult" class="import-result">
        <el-result
          :icon="importResult.success ? 'success' : 'warning'"
          :title="importResult.message"
        >
          <template #sub-title>
            <p v-if="importResult.successCount !== undefined">
              成功：{{ importResult.successCount }} 条，失败：{{
                importResult.failCount
              }}
              条
            </p>
          </template>
        </el-result>
      </div>
      <template #footer>
        <el-button @click="importVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search,
  Refresh,
  Plus,
  Upload,
  Download,
  Delete,
  Edit,
  UploadFilled
} from '@element-plus/icons-vue'
import {
  getArchivePage,
  createArchive,
  updateArchive,
  deleteArchive,
  exportArchives,
  downloadTemplate,
  checkDuplicate
} from '../../api/archive'
import { getCategoryList } from '../../api/system'
import { getProjectList } from '../../api/project'
import { useUserStore } from '../../store/user'
import FileUpload from '../../components/FileUpload.vue'

const userStore = useUserStore()
const formTitle = computed(() => (form.archiveId ? '编辑档案' : '新增档案'))

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])
const projectList = ref([])
const selectedIds = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: '',
  projectId: ''
})

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const res = await getArchivePage(queryParams)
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
  queryParams.keyword = ''
  queryParams.categoryId = ''
  queryParams.projectId = ''
  queryParams.pageNum = 1
  getList()
}

const handleSelectionChange = (rows) => {
  selectedIds.value = rows.map((r) => r.archiveId)
}

// 价格格式化
const formatPrice = (price) => {
  if (price === null || price === undefined || price === '') return '-'
  return Number(price).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

/* ============ 表单 ============ */
const formVisible = ref(false)
const formRef = ref()
const submitLoading = ref(false)

const defaultForm = () => ({
  archiveId: null,
  productName: '',
  productModel: '',
  categoryId: '',
  projectId: '',
  projectName: '',
  projectCode: '',
  projectLeader: '',
  standardPrice: 0,
  remarks: '',
  attachments: []
})
const form = reactive(defaultForm())

const rules = {
  productName: [
    { required: true, message: '请输入产品名称', trigger: 'blur' }
  ],
  productModel: [
    { required: true, message: '请输入产品型号', trigger: 'blur' }
  ],
  categoryId: [
    { required: true, message: '请选择产品分类', trigger: 'change' }
  ],
  projectId: [
    { required: true, message: '请选择所属项目', trigger: 'change' }
  ],
  standardPrice: [
    { required: true, message: '请输入标准单价', trigger: 'blur' }
  ]
}

const resetForm = () => {
  Object.assign(form, defaultForm())
}

const handleAdd = () => {
  resetForm()
  formVisible.value = true
  formRef.value?.resetFields()
}

const handleEdit = (row) => {
  resetForm()
  Object.assign(form, row)
  formVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 选择项目时带出项目编号和负责人
const onProjectChange = (val) => {
  const proj = projectList.value.find((p) => p.projectId === val)
  if (proj) {
    form.projectName = proj.projectName || ''
    form.projectCode = proj.projectCode || ''
    form.projectLeader = proj.projectLeader || ''
  } else {
    form.projectName = ''
    form.projectCode = ''
    form.projectLeader = ''
  }
  // 项目变化后检查重复
  checkDuplicateData()
}

// 重复校验：型号 + 项目
const checkDuplicateData = async () => {
  if (!form.productModel || !form.projectId) return
  try {
    const res = await checkDuplicate({
      productModel: form.productModel,
      projectId: form.projectId,
      archiveId: form.archiveId
    })
    const data = res.data !== undefined ? res.data : res
    if (data === true || data?.duplicate) {
      ElMessage.warning('该型号在所选项目中已存在，请确认')
    }
  } catch (e) {
    // 校验失败不阻断流程
  }
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.archiveId) {
      await updateArchive({ ...form })
      ElMessage.success('修改成功')
    } else {
      await createArchive(form)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该档案吗？', '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  })
  await deleteArchive(row.archiveId)
  ElMessage.success('删除成功')
  getList()
}

const handleBatchDelete = async () => {
  await ElMessageBox.confirm(
    `确定要删除选中的 ${selectedIds.value.length} 条档案吗？`,
    '提示',
    { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
  )
  await Promise.all(selectedIds.value.map((id) => deleteArchive(id)))
  ElMessage.success('批量删除成功')
  getList()
}

// 导出（仅导出勾选的档案）
const handleExport = async () => {
  if (!selectedIds.value.length) {
    ElMessage.warning('请先勾选要导出的档案')
    return
  }
  try {
    const params = {
      keyword: queryParams.keyword,
      categoryId: queryParams.categoryId,
      projectId: queryParams.projectId,
      minPrice: queryParams.minPrice,
      maxPrice: queryParams.maxPrice,
      startDate: queryParams.dateRange?.[0] || '',
      endDate: queryParams.dateRange?.[1] || ''
    }
    const res = await exportArchives(params, selectedIds.value)
    const blob = new Blob([res], {
      type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `档案数据_选中${selectedIds.value.length}条_${Date.now()}.xlsx`
    link.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success(`成功导出 ${selectedIds.value.length} 条档案`)
  } catch (e) {
    // 错误由拦截器处理
  }
}

/* ============ 导入 ============ */
const importVisible = ref(false)
const importUploadRef = ref()
const importResult = ref(null)
const uploadHeaders = computed(() => {
  const token = userStore.token
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const openImport = () => {
  importResult.value = null
  importVisible.value = true
}

const handleDownloadTemplate = async () => {
  try {
    const res = await downloadTemplate()
    const blob = new Blob([res], {
      type: 'application/vnd.ms-excel'
    })
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = '档案导入模板.xlsx'
    link.click()
    window.URL.revokeObjectURL(url)
  } catch (e) {
    // 错误由拦截器处理
  }
}

const handleExceedLimit = () => {
  ElMessage.warning('只能上传一个文件')
}

const handleImportSuccess = (response) => {
  const data = response.data || response
  importResult.value = {
    success: true,
    message: '导入完成',
    successCount: data?.successCount ?? data?.total ?? 0,
    failCount: data?.failCount ?? 0
  }
  ElMessage.success('导入成功')
  getList()
}

const handleImportError = () => {
  importResult.value = {
    success: false,
    message: '导入失败',
    successCount: 0,
    failCount: 0
  }
  ElMessage.error('导入失败')
}

/* ============ 初始化 ============ */
const getCategoryListData = async () => {
  try {
    const res = await getCategoryList()
    const data = res.data || res
    categoryList.value = data.records || data.list || data || []
  } catch (e) {
    categoryList.value = []
  }
}

const getProjectListData = async () => {
  try {
    const res = await getProjectList()
    const data = res.data || res
    projectList.value = data.records || data.list || data || []
  } catch (e) {
    projectList.value = []
  }
}

onMounted(() => {
  getCategoryListData()
  getProjectListData()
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
.toolbar {
  margin-bottom: 16px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
.import-result {
  margin-top: 16px;
}
</style>
