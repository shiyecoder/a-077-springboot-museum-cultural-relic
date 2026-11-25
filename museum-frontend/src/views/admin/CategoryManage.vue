<template>
  <div class="category-manage-container">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog = true">添加分类</el-button>
    </div>

    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="关键词">
        <el-input
          v-model="filterForm.keyword"
          placeholder="分类名称"
          clearable
          @keyup.enter.native="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="categoryList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="categoryName" label="分类名称" width="200" />
      <el-table-column prop="parentId" label="父分类ID" width="120">
        <template #default="scope">
          {{ scope.row.parentId || 0 }}
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      v-model:current-page="pagination.current"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      class="pagination"
    />

    <el-dialog v-model="showDialog" :title="dialogTitle" width="500px">
      <el-form :model="categoryForm" label-width="100px">
        <el-form-item label="分类名称">
          <el-input v-model="categoryForm.categoryName" />
        </el-form-item>
        <el-form-item label="父分类">
          <el-select v-model="categoryForm.parentId" placeholder="顶级分类" clearable style="width: 100%">
            <el-option label="顶级分类" :value="0" />
            <el-option
              v-for="category in allCategories"
              :key="category.id"
              :label="category.categoryName"
              :value="category.id"
              :disabled="currentId && category.id === currentId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getCategoryList, getCategoryPage, addCategory, updateCategory, deleteCategory } from '../../api/category'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/format'

const loading = ref(false)
const saveLoading = ref(false)
const showDialog = ref(false)
const categoryList = ref([])
const allCategories = ref([]) // 用于下拉选择
const currentId = ref(null)

const categoryForm = reactive({
  categoryName: '',
  parentId: 0,
  sortOrder: 0
})

const filterForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogTitle = computed(() => currentId.value ? '编辑分类' : '添加分类')

const loadCategories = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size
    }
    if (filterForm.keyword) {
      params.keyword = filterForm.keyword
    }
    const res = await getCategoryPage(params)
    categoryList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载分类列表失败')
  } finally {
    loading.value = false
  }
}

const loadAllCategories = async () => {
  try {
    const res = await getCategoryList()
    allCategories.value = res.data
  } catch (error) {
    console.error('加载所有分类失败', error)
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadCategories()
}

const handleReset = () => {
  filterForm.keyword = ''
  handleSearch()
}

const handleSizeChange = () => {
  loadCategories()
}

const handleCurrentChange = () => {
  loadCategories()
}

const handleEdit = (row) => {
  currentId.value = row.id
  Object.assign(categoryForm, row)
  showDialog.value = true
}

const handleSave = async () => {
  saveLoading.value = true
  try {
    if (currentId.value) {
      await updateCategory(currentId.value, categoryForm)
      ElMessage.success('更新成功')
    } else {
      await addCategory(categoryForm)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    resetForm()
    loadCategories()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该分类吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCategory(id)
    ElMessage.success('删除成功')
    loadCategories()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  currentId.value = null
  Object.assign(categoryForm, {
    categoryName: '',
    parentId: 0,
    sortOrder: 0
  })
}

onMounted(() => {
  loadAllCategories()
  loadCategories()
})
</script>

<style scoped>
.category-manage-container {
  background-color: #ffffff;
  padding: 32px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.toolbar {
  margin-bottom: 32px;
  display: flex;
  justify-content: flex-end;
}

.toolbar :deep(.el-button) {
  padding: 12px 24px;
}

.filter-form {
  margin-bottom: 24px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination {
  margin-top: 24px;
  justify-content: center;
  display: flex;
}
</style>








