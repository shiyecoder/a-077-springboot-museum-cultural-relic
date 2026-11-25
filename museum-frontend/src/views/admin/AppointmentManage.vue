<template>
  <div class="appointment-manage-container">
    <el-card class="statistics-card">
      <h3>预约统计</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
            <div class="stat-label">总预约数</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.pendingCount || 0 }}</div>
            <div class="stat-label">待审核</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.approvedCount || 0 }}</div>
            <div class="stat-label">已通过</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-value">{{ statistics.todayCount || 0 }}</div>
            <div class="stat-label">今日预约</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="状态">
        <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 150px">
          <el-option label="待审核" value="待审核" />
          <el-option label="已通过" value="已通过" />
          <el-option label="已拒绝" value="已拒绝" />
          <el-option label="已取消" value="已取消" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="appointmentList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="预约ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column label="文物名称" width="200">
        <template #default="scope">
          {{ scope.row.artifact?.name || '未知' }}
        </template>
      </el-table-column>
      <el-table-column prop="appointmentDate" label="预约日期" width="120">
        <template #default="scope">
          {{ formatDateOnly(scope.row.appointmentDate) }}
        </template>
      </el-table-column>
      <el-table-column prop="appointmentTime" label="时间段" width="120" />
      <el-table-column prop="visitorCount" label="参观人数" width="100" />
      <el-table-column prop="contactPhone" label="联系电话" width="130" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '待审核'"
            type="success"
            size="small"
            @click="handleAudit(scope.row.id, '已通过')"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.status === '待审核'"
            type="danger"
            size="small"
            @click="handleAudit(scope.row.id, '已拒绝')"
          >
            拒绝
          </el-button>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllAppointments, auditAppointment, getAppointmentStatistics } from '../../api/appointment'
import { ElMessage } from 'element-plus'
import { formatDateTime, formatDateOnly } from '../../utils/format'

const loading = ref(false)
const appointmentList = ref([])
const statistics = ref({
  totalCount: 0,
  pendingCount: 0,
  approvedCount: 0,
  rejectedCount: 0,
  cancelledCount: 0,
  todayCount: 0,
  weekCount: 0,
  monthCount: 0
})

const filterForm = reactive({
  status: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const getStatusType = (status) => {
  const statusMap = {
    '待审核': 'warning',
    '已通过': 'success',
    '已拒绝': 'danger',
    '已取消': 'info'
  }
  return statusMap[status] || 'info'
}

const loadAppointments = async () => {
  loading.value = true
  try {
    const res = await getAllAppointments({
      current: pagination.current,
      size: pagination.size,
      status: filterForm.status || undefined
    })
    appointmentList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadAppointments()
}

const handleReset = () => {
  filterForm.status = ''
  handleSearch()
}

const handleAudit = async (id, status) => {
  try {
    await auditAppointment(id, status)
    ElMessage.success('审核成功')
    loadAppointments()
    loadStatistics() // 刷新统计
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

const handleSizeChange = () => {
  loadAppointments()
}

const handleCurrentChange = () => {
  loadAppointments()
}

const loadStatistics = async () => {
  try {
    const res = await getAppointmentStatistics()
    statistics.value = res.data
  } catch (error) {
    console.error('加载预约统计失败', error)
  }
}

onMounted(() => {
  loadAppointments()
  loadStatistics()
})
</script>

<style scoped>
.appointment-manage-container {
  background-color: #ffffff;
  padding: 32px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

h3 {
  margin-bottom: 15px;
  color: #333;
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

.statistics-card {
  margin-bottom: 24px;
}
</style>

