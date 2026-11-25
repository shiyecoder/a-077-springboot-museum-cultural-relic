<template>
  <div class="artifact-detail-container" v-loading="loading">
    <el-row :gutter="60" v-if="artifact">
      <el-col :span="12">
        <el-carousel height="600px" effect="fade" indicator-position="none" class="detail-carousel">
          <el-carousel-item v-for="(image, index) in images" :key="index">
            <div class="detail-image-card">
              <img :src="image" class="detail-image" />
            </div>
          </el-carousel-item>
        </el-carousel>
      </el-col>
      <el-col :span="12">
        <div class="detail-info">
          <h1>{{ artifact.name }}</h1>
          <p class="detail-subtitle">{{ artifact.dynasty }} COLLECTION / {{ artifact.material }}</p>

          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">年代 Dynasty</span>
              <span class="info-value">{{ artifact.dynasty || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">材质 Material</span>
              <span class="info-value">{{ artifact.material || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">尺寸 Size</span>
              <span class="info-value">{{ artifact.size || '未知' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">馆藏状态 Status</span>
              <el-tag :type="getStatusType(artifact.status)" size="small" effect="dark">
                {{ artifact.status }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="info-label">展位 Location</span>
              <span class="info-value">{{ artifact.location || '在库' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">浏览热度 Views</span>
              <span class="info-value">{{ artifact.viewCount || 0 }}</span>
            </div>
          </div>

          <div class="content-section">
            <h3>藏品简述 DESCRIPTION</h3>
            <p>{{ artifact.description || '暂无描述' }}</p>
          </div>

          <div class="content-section">
            <h3>历史背景 HISTORY</h3>
            <p>{{ artifact.history || '暂无历史背景' }}</p>
          </div>

          <div class="action-section" v-if="artifact.status === '在展' && userStore.isLogin">
            <el-button type="primary" @click="showAppointmentDialog = true">
              预约借出
            </el-button>
          </div>

          <!-- 借出记录 -->
          <div class="content-section" v-if="artifact.borrowedStatus === '已借出'">
            <h3>借出记录 BORROW RECORD</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">借出博物馆</span>
                <span class="info-value">{{ artifact.borrowedMuseum }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">借出时间</span>
                <span class="info-value">{{ artifact.borrowedTime || '-' }}</span>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="showAppointmentDialog" title="预约借出" width="500px">
      <el-form :model="appointmentForm" :rules="appointmentRules" ref="appointmentFormRef" label-width="100px">
        <el-form-item label="借出博物馆" prop="borrowMuseum">
          <el-input v-model="appointmentForm.borrowMuseum" placeholder="请输入借出博物馆名称" />
        </el-form-item>
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker
            v-model="appointmentForm.appointmentDate"
            type="date"
            placeholder="选择日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="时间段" prop="appointmentTime">
          <el-select v-model="appointmentForm.appointmentTime" placeholder="请选择时间段" style="width: 100%">
            <el-option label="上午 (9:00-12:00)" value="上午" />
            <el-option label="下午 (14:00-17:00)" value="下午" />
          </el-select>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="appointmentForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="appointmentForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAppointmentDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAppointment" :loading="appointmentLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getArtifactDetail } from '../api/artifact'
import { createAppointment } from '../api/appointment'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'
import { getAllImageUrls } from '../utils/format'

const route = useRoute()
const userStore = useUserStore()
const loading = ref(false)
const artifact = ref(null)
const showAppointmentDialog = ref(false)
const appointmentLoading = ref(false)
const appointmentFormRef = ref(null)

const appointmentForm = reactive({
  borrowMuseum: '',
  appointmentDate: '',
  appointmentTime: '',
  contactPhone: '',
  remark: ''
})

const appointmentRules = {
  borrowMuseum: [{ required: true, message: '请输入借出博物馆名称', trigger: 'blur' }],
  appointmentDate: [{ required: true, message: '请选择预约日期', trigger: 'change' }],
  appointmentTime: [{ required: true, message: '请选择时间段', trigger: 'change' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

const images = computed(() => {
  // 使用统一的格式化函数
  return getAllImageUrls(artifact.value?.imageUrl)
})

const getStatusType = (status) => {
  const statusMap = {
    '在展': 'success',
    '维护中': 'warning',
    '修复中': 'warning', // 兼容旧数据，显示为维护中
    '库房': 'info',
    '已借出': 'warning'
  }
  return statusMap[status] || 'info'
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7 || time.getTime() > Date.now() + 7 * 8.64e7
}

const loadArtifactDetail = async () => {
  loading.value = true
  try {
    const res = await getArtifactDetail(route.params.id)
    artifact.value = res.data
  } catch (error) {
    ElMessage.error('加载文物详情失败')
  } finally {
    loading.value = false
  }
}

const handleAppointment = async () => {
  await appointmentFormRef.value.validate(async (valid) => {
    if (valid) {
      appointmentLoading.value = true
      try {
        const date = new Date(appointmentForm.appointmentDate)
        const dateStr = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
        await createAppointment({
          artifactId: artifact.value.id,
          borrowMuseum: appointmentForm.borrowMuseum,
          appointmentDate: dateStr,
          appointmentTime: appointmentForm.appointmentTime,
          contactPhone: appointmentForm.contactPhone,
          remark: appointmentForm.remark
        })
        ElMessage.success('预约借出申请已提交，等待审核')
        showAppointmentDialog.value = false
      } catch (error) {
        ElMessage.error(error.message || '预约失败')
      } finally {
        appointmentLoading.value = false
      }
    }
  })
}

onMounted(() => {
  loadArtifactDetail()
})
</script>

<style scoped>
.artifact-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 64px 24px;
}

.detail-image-card {
  border: none !important;
  box-shadow: none !important;
  background-color: var(--museum-bg-dark) !important;
  border-radius: var(--museum-border-radius-sm) !important;
  height: 600px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.detail-info {
  padding-left: 40px;
}

.detail-info h1 {
  font-size: 36px;
  color: var(--museum-primary);
  font-weight: 800;
  margin-bottom: 8px;
  letter-spacing: 1px;
}

.detail-subtitle {
  font-size: 14px;
  color: var(--museum-accent);
  text-transform: uppercase;
  letter-spacing: 2px;
  font-weight: 600;
  margin-bottom: 32px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 40px;
  padding: 24px;
  background-color: var(--museum-bg-light);
  border: 1px solid var(--museum-border-light);
  border-radius: var(--museum-border-radius-sm);
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--museum-text-light);
  text-transform: uppercase;
  letter-spacing: 1px;
  font-weight: 600;
}

.info-value {
  font-size: 16px;
  color: var(--museum-text-primary);
  font-weight: 600;
}

.content-section {
  margin-bottom: 40px;
}

.content-section h3 {
  font-size: 18px;
  color: var(--museum-primary);
  font-weight: 700;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.content-section h3::after {
  content: '';
  flex: 1;
  height: 1px;
  background-color: var(--museum-border-light);
}

.content-section p {
  line-height: 2;
  color: var(--museum-text-secondary);
  font-size: 15px;
  text-align: justify;
}

.action-section {
  margin-top: 48px;
  padding-top: 32px;
  border-top: 1px solid var(--museum-border-light);
}

.action-section :deep(.el-button) {
  height: 54px;
  padding: 0 48px;
  font-size: 16px;
  letter-spacing: 2px;
}
</style>

