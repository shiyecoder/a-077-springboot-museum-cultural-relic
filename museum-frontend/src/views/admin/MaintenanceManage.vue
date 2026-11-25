<template>
  <div class="maintenance-manage-container">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog = true">添加维护记录</el-button>
      <el-button type="success" @click="handleExport" :loading="exportLoading">导出Excel</el-button>
    </div>

    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="文物ID">
        <el-input v-model="filterForm.artifactId" placeholder="请输入文物ID" clearable />
      </el-form-item>
      <el-form-item label="维护类型">
        <el-select v-model="filterForm.maintenanceType" placeholder="全部" clearable style="width: 150px">
          <el-option label="日常维护" value="日常维护" />
          <el-option label="定期检查" value="定期检查" />
          <el-option label="修复处理" value="修复处理" />
        </el-select>
      </el-form-item>
      <el-form-item label="维护人员">
        <el-input v-model="filterForm.maintenancePerson" placeholder="请输入维护人员姓名" clearable />
      </el-form-item>
      <el-form-item label="开始日期">
        <el-date-picker v-model="filterForm.startDate" type="date" placeholder="选择日期" clearable />
      </el-form-item>
      <el-form-item label="结束日期">
        <el-date-picker v-model="filterForm.endDate" type="date" placeholder="选择日期" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="maintenanceList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="artifactId" label="文物ID" width="100" />
      <el-table-column label="文物名称" width="200">
        <template #default="scope">
          {{ scope.row.artifact?.name || '未知' }}
        </template>
      </el-table-column>
      <el-table-column prop="maintenanceType" label="维护类型" width="120" />
      <el-table-column prop="maintenanceDate" label="维护日期" width="120">
        <template #default="scope">
          {{ formatDateOnly(scope.row.maintenanceDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="maintenancePerson" label="维护人员" width="120" />
      <el-table-column prop="maintenanceContent" label="维护内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="cost" label="费用" width="100">
        <template #default="scope">
          {{ scope.row.cost ? '¥' + scope.row.cost : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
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

    <el-dialog v-model="showDialog" :title="dialogTitle" width="700px">
      <el-form :model="maintenanceForm" label-width="120px">
        <el-form-item label="文物">
          <el-select
            v-model="maintenanceForm.artifactId"
            placeholder="请选择文物"
            filterable
            style="width: 100%"
            clearable
          >
            <el-option
              v-for="artifact in artifactList"
              :key="artifact.id"
              :label="`${artifact.name} (ID: ${artifact.id})`"
              :value="artifact.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="维护类型">
          <el-select v-model="maintenanceForm.maintenanceType" style="width: 100%">
            <el-option label="日常维护" value="日常维护" />
            <el-option label="定期检查" value="定期检查" />
            <el-option label="修复处理" value="修复处理" />
          </el-select>
        </el-form-item>
        <el-form-item label="维护日期">
          <el-date-picker v-model="maintenanceForm.maintenanceDate" type="date" style="width: 100%" />
        </el-form-item>
        <el-form-item label="维护人员">
          <el-input v-model="maintenanceForm.maintenancePerson" />
        </el-form-item>
        <el-form-item label="维护内容">
          <el-input v-model="maintenanceForm.maintenanceContent" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="维护结果">
          <el-input v-model="maintenanceForm.maintenanceResult" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="维护费用">
          <el-input-number v-model="maintenanceForm.cost" :min="0" :precision="2" style="width: 100%" />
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
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { getMaintenanceList, addMaintenance, updateMaintenance, deleteMaintenance, exportMaintenance } from '../../api/maintenance'
import { getArtifactList } from '../../api/artifact'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime, formatDateOnly } from '../../utils/format'

const loading = ref(false)
const saveLoading = ref(false)
const exportLoading = ref(false)
const showDialog = ref(false)
const maintenanceList = ref([])
const artifactList = ref([])
const currentId = ref(null)

const maintenanceForm = reactive({
  artifactId: null,
  maintenanceType: '',
  maintenanceDate: '',
  maintenancePerson: '',
  maintenanceContent: '',
  maintenanceResult: '',
  cost: null
})

const filterForm = reactive({
  artifactId: '',
  maintenanceType: '',
  maintenancePerson: '',
  startDate: '',
  endDate: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogTitle = computed(() => currentId.value ? '编辑维护记录' : '添加维护记录')

const loadMaintenances = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size,
      artifactId: filterForm.artifactId || undefined,
      maintenanceType: filterForm.maintenanceType || undefined,
      maintenancePerson: filterForm.maintenancePerson || undefined,
      startDate: filterForm.startDate ? formatDate(filterForm.startDate) : undefined,
      endDate: filterForm.endDate ? formatDate(filterForm.endDate) : undefined
    }
    const res = await getMaintenanceList(params)
    maintenanceList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载维护记录失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

const handleSearch = () => {
  pagination.current = 1
  loadMaintenances()
}

const handleReset = () => {
  filterForm.artifactId = ''
  filterForm.maintenanceType = ''
  filterForm.maintenancePerson = ''
  filterForm.startDate = ''
  filterForm.endDate = ''
  handleSearch()
}

const handleEdit = (row) => {
  currentId.value = row.id
  Object.assign(maintenanceForm, {
    ...row,
    maintenanceDate: row.maintenanceDate ? new Date(row.maintenanceDate) : ''
  })
  showDialog.value = true
}

const handleSave = async () => {
  saveLoading.value = true
  try {
    const data = {
      ...maintenanceForm,
      maintenanceDate: formatDate(maintenanceForm.maintenanceDate)
    }
    if (currentId.value) {
      await updateMaintenance(currentId.value, data)
      ElMessage.success('更新成功')
    } else {
      await addMaintenance(data)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    resetForm()
    loadMaintenances()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该维护记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMaintenance(id)
    ElMessage.success('删除成功')
    loadMaintenances()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  currentId.value = null
  Object.assign(maintenanceForm, {
    artifactId: null,
    maintenanceType: '',
    maintenanceDate: '',
    maintenancePerson: '',
    maintenanceContent: '',
    maintenanceResult: '',
    cost: null
  })
}

const handleSizeChange = () => {
  loadMaintenances()
}

const handleCurrentChange = () => {
  loadMaintenances()
}

const handleExport = async () => {
  exportLoading.value = true
  try {
    const params = {
      artifactId: filterForm.artifactId || undefined,
      maintenanceType: filterForm.maintenanceType || undefined,
      maintenancePerson: filterForm.maintenancePerson || undefined,
      startDate: filterForm.startDate ? formatDate(filterForm.startDate) : undefined,
      endDate: filterForm.endDate ? formatDate(filterForm.endDate) : undefined
    }
    await exportMaintenance(params)
    ElMessage.success('导出成功')
  } catch (error) {
    ElMessage.error('导出失败')
  } finally {
    exportLoading.value = false
  }
}

const loadArtifacts = async () => {
  try {
    // 加载所有文物，用于下拉选择
    const res = await getArtifactList({
      current: 1,
      size: 1000 // 加载足够多的文物
    })
    artifactList.value = res.data.records || []
  } catch (error) {
    console.error('加载文物列表失败', error)
  }
}

// 当对话框打开时加载文物列表
watch(showDialog, (newVal) => {
  if (newVal) {
    loadArtifacts()
  }
})

onMounted(() => {
  loadMaintenances()
})
</script>

<style scoped>
.maintenance-manage-container {
  background-color: #ffffff;
  padding: 32px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.toolbar {
  margin-bottom: 32px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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

