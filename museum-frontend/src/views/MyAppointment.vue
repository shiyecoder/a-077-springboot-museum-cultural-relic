<template>
  <div class="appointment-container">
    <h2>我的预约</h2>
    <el-table :data="appointmentList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="预约ID" width="80" />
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
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '待审核' || scope.row.status === '已通过'"
            type="danger"
            size="small"
            @click="handleCancel(scope.row.id)"
          >
            取消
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
      style="margin-top: 20px; justify-content: center; display: flex"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyAppointments, cancelAppointment } from '../api/appointment'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime, formatDateOnly } from '../utils/format'

const loading = ref(false)
const appointmentList = ref([])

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
    const res = await getMyAppointments({
      current: pagination.current,
      size: pagination.size
    })
    appointmentList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAppointment(id)
    ElMessage.success('取消成功')
    loadAppointments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const handleSizeChange = () => {
  loadAppointments()
}

const handleCurrentChange = () => {
  loadAppointments()
}

onMounted(() => {
  loadAppointments()
})
</script>

<style scoped>
.appointment-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 24px 40px;
}

.appointment-container h2 {
  margin-bottom: 20px;
  color: #27314a;
}
</style>











