<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h2>控制面板</h2>
      <p>Museum Management System / Dashboard</p>
    </div>

    <!-- 基础统计卡片 -->
    <el-row :gutter="24">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon users">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">用户总数</div>
              <div class="stat-value">{{ statistics.userCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon artifacts">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">文物总数</div>
              <div class="stat-value">{{ statistics.artifactCount || 0 }}</div>
              <div class="stat-detail">在展: {{ statistics.onDisplayCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon appointments">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">待审核预约</div>
              <div class="stat-value">{{ statistics.pendingAppointmentCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon consultations">
              <el-icon><ChatLineRound /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-label">待处理咨询</div>
              <div class="stat-value">{{ statistics.pendingConsultationCount || 0 }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 三大模块 Tabs -->
    <el-tabs v-model="activeTab" class="dashboard-tabs">
      <!-- 预约借出 -->
      <el-tab-pane label="预约借出" name="appointment">
        <el-form :inline="true" :model="appointmentFilter" class="filter-form">
          <el-form-item label="状态">
            <el-select v-model="appointmentFilter.status" placeholder="全部" clearable style="width: 150px">
              <el-option label="待审核" value="待审核" />
              <el-option label="已通过" value="已通过" />
              <el-option label="已拒绝" value="已拒绝" />
              <el-option label="已取消" value="已取消" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchAppointments">搜索</el-button>
            <el-button @click="resetAppointmentFilter">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="appointmentList" v-loading="appointmentLoading" style="width: 100%">
          <el-table-column prop="id" label="预约ID" width="80" />
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column label="文物名称" width="160">
            <template #default="scope">
              {{ scope.row.artifact?.name || '未知' }}
            </template>
          </el-table-column>
          <el-table-column label="借出信息" width="160">
            <template #default="scope">
              <div v-if="scope.row.borrowMuseum">
                <span>{{ scope.row.borrowMuseum }}</span>
              </div>
              <div v-else-if="scope.row.artifact?.borrowedStatus === '已借出'">
                <el-tag type="warning" size="small">已借出</el-tag>
                <div style="font-size: 11px; color: #909399; margin-top: 2px;">
                  {{ scope.row.artifact?.borrowedMuseum }}
                </div>
              </div>
              <el-tag v-else :type="getArtifactStatusType(scope.row.artifact?.status)" size="small">
                {{ scope.row.artifact?.status || '-' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="appointmentDate" label="预约日期" width="110">
            <template #default="scope">
              {{ formatDateOnly(scope.row.appointmentDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="appointmentTime" label="时间段" width="90" />
          <el-table-column prop="contactPhone" label="联系电话" width="130" />
          <el-table-column prop="status" label="审核状态" width="100">
            <template #default="scope">
              <el-tag :type="getAppointmentStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160">
            <template #default="scope">
              <el-button v-if="scope.row.status === '待审核'" type="success" size="small" @click="handleAudit(scope.row.id, '已通过')">通过</el-button>
              <el-button v-if="scope.row.status === '待审核'" type="danger" size="small" @click="handleAudit(scope.row.id, '已拒绝')">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="appointmentPagination.current"
          v-model:page-size="appointmentPagination.size"
          :total="appointmentPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadAppointments"
          @current-change="loadAppointments"
          class="pagination"
        />
      </el-tab-pane>

      <!-- 咨询维护记录 -->
      <el-tab-pane label="咨询维护记录" name="consultation">
        <el-form :inline="true" :model="consultationFilter" class="filter-form">
          <el-form-item label="状态">
            <el-select v-model="consultationFilter.status" placeholder="全部" clearable style="width: 150px">
              <el-option label="待回复" value="待回复" />
              <el-option label="已回复" value="已回复" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchConsultations">搜索</el-button>
            <el-button @click="resetConsultationFilter">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="consultationList" v-loading="consultationLoading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="userId" label="用户ID" width="80" />
          <el-table-column prop="question" label="咨询问题" min-width="250" show-overflow-tooltip />
          <el-table-column prop="answer" label="回复内容" min-width="250" show-overflow-tooltip>
            <template #default="scope">
              {{ scope.row.answer || '暂无回复' }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="scope.row.status === '已回复' ? 'success' : 'warning'">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160">
            <template #default="scope">
              {{ formatDateTime(scope.row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100">
            <template #default="scope">
              <el-button v-if="scope.row.status === '待回复'" type="primary" size="small" @click="handleReply(scope.row)">回复</el-button>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="consultationPagination.current"
          v-model:page-size="consultationPagination.size"
          :total="consultationPagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadConsultations"
          @current-change="loadConsultations"
          class="pagination"
        />

        <!-- 回复对话框 -->
        <el-dialog v-model="showReplyDialog" title="回复咨询" width="600px">
          <el-form :model="replyForm" label-width="100px">
            <el-form-item label="咨询问题">
              <el-input v-model="currentQuestion" type="textarea" :rows="3" disabled />
            </el-form-item>
            <el-form-item label="回复内容">
              <el-input v-model="replyForm.answer" type="textarea" :rows="5" placeholder="请输入回复内容" />
            </el-form-item>
          </el-form>
          <template #footer>
            <el-button @click="showReplyDialog = false">取消</el-button>
            <el-button type="primary" @click="handleSubmitReply" :loading="replyLoading">提交</el-button>
          </template>
        </el-dialog>
      </el-tab-pane>

      <!-- 修复进度 -->
      <el-tab-pane label="修复进度" name="maintenance">
        <el-form :inline="true" :model="maintenanceFilter" class="filter-form">
          <el-form-item label="维护类型">
            <el-select v-model="maintenanceFilter.maintenanceType" placeholder="全部" clearable style="width: 150px">
              <el-option label="日常维护" value="日常维护" />
              <el-option label="定期检查" value="定期检查" />
              <el-option label="修复处理" value="修复处理" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="searchMaintenance">搜索</el-button>
            <el-button @click="resetMaintenanceFilter">重置</el-button>
          </el-form-item>
        </el-form>

        <el-table :data="maintenanceList" v-loading="maintenanceLoading" style="width: 100%">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="文物名称" width="160">
            <template #default="scope">
              {{ scope.row.artifact?.name || '未知' }}
            </template>
          </el-table-column>
          <el-table-column prop="maintenanceType" label="维护类型" width="120">
            <template #default="scope">
              <el-tag :type="getMaintenanceTypeTag(scope.row.maintenanceType)">{{ scope.row.maintenanceType }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="maintenanceDate" label="维护日期" width="120">
            <template #default="scope">
              {{ formatDateOnly(scope.row.maintenanceDate) }}
            </template>
          </el-table-column>
          <el-table-column prop="maintenancePerson" label="维护人员" width="120" />
          <el-table-column prop="maintenanceContent" label="维护内容" min-width="200" show-overflow-tooltip />
          <el-table-column prop="maintenanceResult" label="维护结果" min-width="150" show-overflow-tooltip />
          <el-table-column prop="cost" label="费用" width="100">
            <template #default="scope">
              {{ scope.row.cost ? '¥' + scope.row.cost : '-' }}
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          v-model:current-page="maintenancePagination.current"
          v-model:page-size="maintenancePagination.size"
          :total="maintenancePagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadMaintenance"
          @current-change="loadMaintenance"
          class="pagination"
        />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getStatistics } from '../../api/admin'
import { getAllAppointments, auditAppointment } from '../../api/appointment'
import { getAllConsultations, replyConsultation } from '../../api/consultation'
import { getMaintenanceList } from '../../api/maintenance'
import { User, Box, Calendar, ChatLineRound } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { formatDateTime, formatDateOnly } from '../../utils/format'

const activeTab = ref('appointment')
const statistics = ref({})

// 预约借出
const appointmentLoading = ref(false)
const appointmentList = ref([])
const appointmentFilter = reactive({ status: '' })
const appointmentPagination = reactive({ current: 1, size: 10, total: 0 })

// 咨询维护
const consultationLoading = ref(false)
const consultationList = ref([])
const consultationFilter = reactive({ status: '' })
const consultationPagination = reactive({ current: 1, size: 10, total: 0 })
const showReplyDialog = ref(false)
const replyLoading = ref(false)
const currentQuestion = ref('')
const currentConsultationId = ref(null)
const replyForm = reactive({ answer: '' })

// 修复进度
const maintenanceLoading = ref(false)
const maintenanceList = ref([])
const maintenanceFilter = reactive({ maintenanceType: '' })
const maintenancePagination = reactive({ current: 1, size: 10, total: 0 })

const getAppointmentStatusType = (status) => {
  const map = { '待审核': 'warning', '已通过': 'success', '已拒绝': 'danger', '已取消': 'info' }
  return map[status] || 'info'
}

const getArtifactStatusType = (status) => {
  const map = { '在展': 'success', '维护中': 'warning', '库房': 'info', '已借出': 'warning' }
  return map[status] || 'info'
}

const getMaintenanceTypeTag = (type) => {
  const map = { '日常维护': '', '定期检查': 'success', '修复处理': 'warning' }
  return map[type] || 'info'
}

const loadStatistics = async () => {
  try {
    const res = await getStatistics()
    statistics.value = res.data
  } catch (error) {
    console.error('加载统计数据失败', error)
  }
}

// 预约
const loadAppointments = async () => {
  appointmentLoading.value = true
  try {
    const res = await getAllAppointments({
      current: appointmentPagination.current,
      size: appointmentPagination.size,
      status: appointmentFilter.status || undefined
    })
    appointmentList.value = res.data.records
    appointmentPagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    appointmentLoading.value = false
  }
}

const searchAppointments = () => { appointmentPagination.current = 1; loadAppointments() }
const resetAppointmentFilter = () => { appointmentFilter.status = ''; searchAppointments() }

const handleAudit = async (id, status) => {
  try {
    await auditAppointment(id, status)
    ElMessage.success('审核成功')
    loadAppointments()
    loadStatistics()
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

// 咨询
const loadConsultations = async () => {
  consultationLoading.value = true
  try {
    const res = await getAllConsultations({
      current: consultationPagination.current,
      size: consultationPagination.size,
      status: consultationFilter.status || undefined
    })
    consultationList.value = res.data.records
    consultationPagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载咨询列表失败')
  } finally {
    consultationLoading.value = false
  }
}

const searchConsultations = () => { consultationPagination.current = 1; loadConsultations() }
const resetConsultationFilter = () => { consultationFilter.status = ''; searchConsultations() }

const handleReply = (row) => {
  currentConsultationId.value = row.id
  currentQuestion.value = row.question
  replyForm.answer = ''
  showReplyDialog.value = true
}

const handleSubmitReply = async () => {
  if (!replyForm.answer.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  replyLoading.value = true
  try {
    await replyConsultation(currentConsultationId.value, replyForm.answer)
    ElMessage.success('回复成功')
    showReplyDialog.value = false
    loadConsultations()
  } catch (error) {
    ElMessage.error('回复失败')
  } finally {
    replyLoading.value = false
  }
}

// 维护
const loadMaintenance = async () => {
  maintenanceLoading.value = true
  try {
    const res = await getMaintenanceList({
      current: maintenancePagination.current,
      size: maintenancePagination.size,
      maintenanceType: maintenanceFilter.maintenanceType || undefined
    })
    maintenanceList.value = res.data.records
    maintenancePagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载维护记录失败')
  } finally {
    maintenanceLoading.value = false
  }
}

const searchMaintenance = () => { maintenancePagination.current = 1; loadMaintenance() }
const resetMaintenanceFilter = () => { maintenanceFilter.maintenanceType = ''; searchMaintenance() }

onMounted(() => {
  loadStatistics()
  loadAppointments()
  loadConsultations()
  loadMaintenance()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.dashboard-header {
  margin-bottom: 32px;
}

.dashboard-header h2 {
  font-size: 24px;
  font-weight: 800;
  color: var(--museum-primary);
  margin-bottom: 8px;
}

.dashboard-header p {
  font-size: 14px;
  color: var(--museum-text-light);
}

.stat-card {
  border: none !important;
  transition: all 0.3s;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.stat-icon.users { background-color: #f0f4ff; color: #409eff; }
.stat-icon.artifacts { background-color: #fff7e6; color: #ffa940; }
.stat-icon.appointments { background-color: #f6ffed; color: #52c41a; }
.stat-icon.consultations { background-color: #fff1f0; color: #ff4d4f; }

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--museum-text-light);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 800;
  color: var(--museum-primary);
  line-height: 1;
  margin-bottom: 8px;
}

.stat-detail {
  font-size: 12px;
  color: var(--museum-text-secondary);
}

.dashboard-tabs {
  margin-top: 32px;
}

.dashboard-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 600;
}

.filter-form {
  margin-bottom: 20px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.pagination {
  margin-top: 20px;
  justify-content: center;
  display: flex;
}
</style>
