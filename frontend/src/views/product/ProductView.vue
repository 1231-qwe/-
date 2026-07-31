<template>
  <div class="product-view">
    <!-- 搜索栏 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="queryParams" inline>
        <el-form-item label="关键词">
          <el-input
            v-model="queryParams.keyword"
            placeholder="产品名称/型号"
            clearable
            style="width: 220px"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="分类">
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
        <el-form-item>
          <el-button type="primary" :icon="Search" @click="handleSearch">
            查询
          </el-button>
          <el-button :icon="Refresh" @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card shadow="never" class="table-card">
      <div class="toolbar">
        <el-button type="primary" :icon="Plus" @click="handleAdd">
          新增产品
        </el-button>
        <el-button type="warning" :icon="Setting" @click="openCategoryPanel">
          分类管理
        </el-button>
      </div>
      <el-table v-loading="loading" :data="tableData" border stripe>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column
          prop="productName"
          label="产品名称"
          min-width="160"
          show-overflow-tooltip
        />
        <el-table-column
          prop="productModel"
          label="型号"
          width="160"
          show-overflow-tooltip
        />
        <el-table-column prop="categoryName" label="分类" width="140" />
        <el-table-column
          prop="createdAt"
          label="创建时间"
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
          :page-sizes="[10, 20, 50]"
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
      :title="form.productId ? '编辑产品' : '新增产品'"
      width="480px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="产品名称" prop="productName">
          <el-input v-model="form.productName" placeholder="请输入产品名称" />
        </el-form-item>
        <el-form-item label="型号" prop="productModel">
          <el-input v-model="form.productModel" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <div style="display: flex; gap: 8px; width: 100%">
            <el-select
              v-model="form.categoryId"
              placeholder="请选择分类"
              style="flex: 1"
            >
              <el-option
                v-for="item in categoryList"
                :key="item.categoryId"
                :label="item.categoryName"
                :value="item.categoryId"
              />
            </el-select>
            <el-button :icon="Plus" @click="quickAddCategory" title="快速新增分类" />
          </div>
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

    <!-- 分类管理抽屉 -->
    <el-drawer
      v-model="categoryDrawerVisible"
      title="产品分类管理"
      size="620px"
      :close-on-click-modal="false"
    >
      <div style="margin-bottom: 16px">
        <el-button type="primary" :icon="Plus" @click="openCategoryDialog(null)">
          新增分类
        </el-button>
      </div>
      <el-table
        v-loading="categoryLoading"
        :data="categoryTableData"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="categoryName" label="分类名称" min-width="180" />
        <el-table-column prop="sortOrder" label="排序号" width="80" align="center" />
        <el-table-column prop="status" label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" align="center" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link :icon="Edit" @click="openCategoryDialog(row)">
              编辑
            </el-button>
            <el-button type="danger" link :icon="Delete" @click="handleDeleteCategory(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
        <template #empty>
          <el-empty description="暂无分类数据" />
        </template>
      </el-table>
    </el-drawer>

    <!-- 分类新增/编辑弹窗（独立于抽屉，确保从产品表单也能快速新增） -->
    <el-dialog
      v-model="categoryDialogVisible"
      :title="categoryEditMode ? '编辑分类' : '新增分类'"
      width="460px"
      append-to-body
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="categoryName">
          <el-input
            v-model="categoryForm.categoryName"
            placeholder="请输入分类名称"
            clearable
            maxlength="50"
          />
        </el-form-item>
        <el-form-item label="排序号" prop="sortOrder">
          <el-input-number
            v-model="categoryForm.sortOrder"
            :min="0"
            :max="9999"
            controls-position="right"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="categoryForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryDialogVisible = false">取消</el-button>
        <el-button
          type="primary"
          :loading="categorySubmitLoading"
          @click="submitCategoryForm"
        >
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Edit, Delete, Setting } from '@element-plus/icons-vue'
import {
  getProductList,
  createProduct,
  updateProduct,
  deleteProduct
} from '../../api/product'
import {
  getCategoryList,
  createCategory,
  updateCategory,
  deleteCategory
} from '../../api/system'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const categoryList = ref([])

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  categoryId: ''
})

const getList = async () => {
  loading.value = true
  try {
    const res = await getProductList(queryParams)
    const data = res.data || res
    tableData.value = data.records || data.list || data.rows || data || []
    total.value = data.total || tableData.value.length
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
  queryParams.pageNum = 1
  getList()
}

const getCategoryListData = async () => {
  try {
    const res = await getCategoryList()
    const data = res.data || res
    categoryList.value = data.records || data.list || data || []
  } catch (e) {
    categoryList.value = []
  }
}

/* ============ 表单 ============ */
const formVisible = ref(false)
const formRef = ref()
const submitLoading = ref(false)

const defaultForm = () => ({ productId: null, productName: '', productModel: '', categoryId: '' })
const form = reactive(defaultForm())

const rules = {
  productName: [{ required: true, message: '请输入产品名称', trigger: 'blur' }],
  productModel: [{ required: true, message: '请输入型号', trigger: 'blur' }],
  categoryId: [
    { required: true, message: '请选择分类', trigger: 'change' }
  ]
}

const handleAdd = () => {
  Object.assign(form, defaultForm())
  formVisible.value = true
  formRef.value?.resetFields()
}

const handleEdit = (row) => {
  Object.assign(form, defaultForm(), row)
  formVisible.value = true
}

const submitForm = async () => {
  await formRef.value.validate()
  submitLoading.value = true
  try {
    if (form.productId) {
      await updateProduct({ ...form })
      ElMessage.success('修改成功')
    } else {
      await createProduct(form)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    getList()
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('确定要删除该产品吗？', '提示', {
    type: 'warning',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  })
  await deleteProduct(row.productId)
  ElMessage.success('删除成功')
  getList()
}

/* ============ 分类管理 ============ */
const categoryDrawerVisible = ref(false)
const categoryLoading = ref(false)
const categoryTableData = ref([])

const categoryDialogVisible = ref(false)
const categorySubmitLoading = ref(false)
const categoryEditMode = ref(false)
const categoryFormRef = ref()

const defaultCategoryForm = () => ({
  categoryId: null,
  categoryName: '',
  sortOrder: 0,
  status: 1
})
const categoryForm = reactive(defaultCategoryForm())

const categoryRules = {
  categoryName: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, message: '分类名称至少2个字符', trigger: 'blur' }
  ]
}

// 打开分类管理抽屉
const openCategoryPanel = async () => {
  categoryDrawerVisible.value = true
  await loadCategoryTable()
}

// 加载分类表格数据
const loadCategoryTable = async () => {
  categoryLoading.value = true
  try {
    const res = await getCategoryList()
    const data = res.data || res
    categoryTableData.value = data.records || data.list || data || []
  } catch (e) {
    categoryTableData.value = []
  } finally {
    categoryLoading.value = false
  }
}

// 快速新增分类（从产品表单中触发）
const quickAddCategory = () => {
  categoryEditMode.value = false
  Object.assign(categoryForm, defaultCategoryForm())
  categoryDialogVisible.value = true
  categoryFormRef.value?.resetFields()
}

// 打开分类新增/编辑弹窗
const openCategoryDialog = (row) => {
  if (row) {
    categoryEditMode.value = true
    Object.assign(categoryForm, defaultCategoryForm(), {
      categoryId: row.categoryId,
      categoryName: row.categoryName,
      sortOrder: row.sortOrder,
      status: row.status
    })
  } else {
    categoryEditMode.value = false
    Object.assign(categoryForm, defaultCategoryForm())
  }
  categoryDialogVisible.value = true
  categoryFormRef.value?.resetFields()
}

// 提交分类表单
const submitCategoryForm = async () => {
  await categoryFormRef.value.validate()
  categorySubmitLoading.value = true
  try {
    const data = {
      categoryId: categoryForm.categoryId,
      categoryName: categoryForm.categoryName,
      sortOrder: categoryForm.sortOrder,
      status: categoryForm.status
    }
    if (categoryEditMode.value) {
      await updateCategory(data)
      ElMessage.success('修改成功')
    } else {
      await createCategory(data)
      ElMessage.success('新增成功')
    }
    categoryDialogVisible.value = false
    // 刷新分类管理表格
    await loadCategoryTable()
    // 同步刷新产品表单中的分类下拉
    await getCategoryListData()
  } catch (e) {
    // 错误由拦截器处理
  } finally {
    categorySubmitLoading.value = false
  }
}

// 删除分类
const handleDeleteCategory = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类「${row.categoryName}」吗？`,
      '提示',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
    await deleteCategory(row.categoryId)
    ElMessage.success('删除成功')
    await loadCategoryTable()
    await getCategoryListData()
  } catch (e) {
    // 用户取消或错误由拦截器处理
  }
}

onMounted(() => {
  getCategoryListData()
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
}
.pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
