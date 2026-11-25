<template>
  <div class="workbench-container">
    <h2>预约记录</h2>
    <el-tabs v-model="activeTab" class="workbench-tabs">
      <!-- 个人预约参观 -->
      <el-tab-pane label="个人预约参观" name="visit">
        <el-button type="primary" @click="showVisitDialog = true" style="margin-bottom: 20px">新建预约参观</el-button>

        <el-table :data="visitList" v-loading="visitLoading" style="width: 100%">
          <el-table-column prop="id" label="预约ID" width="80" />
          <el-table-column prop="appointmentDate" label="预约日期" width="120">
            <template #default="scope">
              {{ formatDateOnly(scope.row.appointmentDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="appointmentTime" label="时间段" width="100" />
          <el-table-column prop="visitorCount" label="人数" width="70" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="status" label="审核状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === '待审核' || scope.row.status === '已通过'"
                type="danger"
                size="small"
                @click="handleCancel(scope.row.id, 'visit')"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="visitPagination.current"
          v-model:page-size="visitPagination.size"
          :total="visitPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadVisitAppointments"
          @current-change="loadVisitAppointments"
          style="margin-top: 20px; justify-content: center; display: flex"
        />
      </el-tab-pane>

      <!-- 场馆预约借出 -->
      <el-tab-pane label="场馆预约借出" name="borrow">
        <el-table :data="borrowList" v-loading="borrowLoading" style="width: 100%">
          <el-table-column prop="id" label="预约ID" width="80" />
          <el-table-column label="文物名称" width="180">
            <template #default="scope">
              {{ scope.row.artifact?.name || '未知' }}
            </template>
          </el-table-column>
          <el-table-column label="借出博物馆" width="160">
            <template #default="scope">
              {{ scope.row.borrowMuseum || '-' }}
            </template>
          </el-table-column>
          <el-table-column label="文物状态" width="120">
            <template #default="scope">
              <div v-if="scope.row.artifact?.borrowedStatus === '已借出'">
                <el-tag type="warning" size="small">已借出</el-tag>
                <div style="font-size: 11px; color: #909399; margin-top: 2px;">
                  {{ scope.row.artifact?.borrowedMuseum }}
                </div>
              </div>
              <el-tag v-else :type="getArtifactStatusType(scope.row.artifact?.status)" size="small">
                {{ scope.row.artifact?.status || '未知' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="appointmentDate" label="预约日期" width="120">
            <template #default="scope">
              {{ formatDateOnly(scope.row.appointmentDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="appointmentTime" label="时间段" width="100" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="status" label="审核状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === '待审核' || scope.row.status === '已通过'"
                type="danger"
                size="small"
                @click="handleCancel(scope.row.id, 'borrow')"
              >
                取消
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="borrowPagination.current"
          v-model:page-size="borrowPagination.size"
          :total="borrowPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadBorrowAppointments"
          @current-change="loadBorrowAppointments"
          style="margin-top: 20px; justify-content: center; display: flex"
        />
      </el-tab-pane>
    </el-tabs>

    <!-- 新建预约参观对话框 -->
    <el-dialog v-model="showVisitDialog" title="新建预约参观" width="500px">
      <el-form :model="visitForm" :rules="visitRules" ref="visitFormRef" label-width="100px">
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
            v-model="visitForm.appointmentDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="appointmentTime">
          <el-select v-model="visitForm.appointmentTime" placeholder="请选择时间段" style="width: 100%">
            <el-option label="上午 (9:00-12:00)" value="上午" />
            <el-option label="下午 (14:00-17:00)" value="下午" />
          </el-select>
        </el-form-item>
        <el-form-item label="参观人数" prop="visitorCount">
          <el-input-number v-model="visitForm.visitorCount" :min="1" :max="10" style="width: 100%" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="visitForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="visitForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showVisitDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitVisit" :loading="visitSubmitLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyAppointments, cancelAppointment, createAppointment } from '../api/appointment'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime, formatDateOnly } from '../utils/format'

const activeTab = ref('visit')
const visitLoading = ref(false)
const borrowLoading = ref(false)
const visitList = ref([])
const borrowList = ref([])
const showVisitDialog = ref(false)
const visitSubmitLoading = ref(false)
const visitFormRef = ref(null)

const visitPagination = reactive({ current: 1, size: 10, total: 0 })
const borrowPagination = reactive({ current: 1, size: 10, total: 0 })

const visitForm = reactive({
  appointmentDate: '',
  appointmentTime: '',
  visitorCount: 1,
  contactPhone: '',
  remark: ''
})

const visitRules = {
  appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  appointmentTime: [{ required: true, message: '请选择时间段', trigger: 'change' }],
  visitorCount: [{ required: true, message: '请输入参观人数', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 || time.getTime() > Date.now() + 30 * 8.64e7
}

const getStatusType = (status) => {
  const map = { '待审核': 'warning', '已通过': 'success', '已拒绝': 'danger', '已取消': 'info' }
  return map[status] || 'info'
}

const getArtifactStatusType = (status) => {
  const map = { '在展': 'success', '维护中': 'warning', '库房': 'info', '已借出': 'warning' }
  return map[status] || 'info'
}

const loadVisitAppointments = async () => {
  visitLoading.value = true
  try {
    const res = await getMyAppointments({
      current: visitPagination.current,
      size: visitPagination.size
    })
    // 筛选出没有借出博物馆的记录（个人预约参观）
    const allRecords = res.data.records || []
    visitList.value = allRecords.filter(r => !r.borrowMuseum)
    visitPagination.total = visitList.value.length
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    visitLoading.value = false
  }
}

const loadBorrowAppointments = async () => {
  borrowLoading.value = true
  try {
    const res = await getMyAppointments({
      current: borrowPagination.current,
      size: borrowPagination.size
    })
    // 筛选出有借出博物馆的记录（场馆预约借出）
    const allRecords = res.data.records || []
    borrowList.value = allRecords.filter(r => r.borrowMuseum)
    borrowPagination.total = borrowList.value.length
  } catch (error) {
    ElMessage.error('加载借出列表失败')
  } finally {
    borrowLoading.value = false
  }
}

const handleCancel = async (id, type) => {
  try {
    await ElMessageBox.confirm('确定要取消该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cancelAppointment(id)
    ElMessage.success('取消成功')
    if (type === 'visit') {
      loadVisitAppointments()
    } else {
      loadBorrowAppointments()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消失败')
    }
  }
}

const handleSubmitVisit = async () => {
  await visitFormRef.value.validate(async (valid) => {
    if (valid) {
      visitSubmitLoading.value = true
      try {
        const date = new Date(visitForm.appointmentDate)
        const dateStr = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
        await createAppointment({
          appointmentDate: dateStr,
          appointmentTime: visitForm.appointmentTime,
          visitorCount: visitForm.visitorCount,
          contactPhone: visitForm.contactPhone,
          remark: visitForm.remark
        })
        ElMessage.success('预约参观申请已提交，等待审核')
        showVisitDialog.value = false
        visitForm.appointmentDate = ''
        visitForm.appointmentTime = ''
        visitForm.visitorCount = 1
        visitForm.contactPhone = ''
        visitForm.remark = ''
        loadVisitAppointments()
      } catch (error) {
        ElMessage.error(error.message || '预约失败')
      } finally {
        visitSubmitLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadVisitAppointments()
  loadBorrowAppointments()
})
</script>

<style scoped>
.workbench-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 24px 40px;
}

.workbench-container h2 {
  margin-bottom: 20px;
  color: #27314a;
}

.workbench-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 600;
}
</style>
