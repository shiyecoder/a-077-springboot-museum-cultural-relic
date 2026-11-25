<template>
  <div class="consultation-container">
    <h2>我的咨询</h2>
    <el-button type="primary" @click="showDialog = true" style="margin-bottom: 20px">提交咨询</el-button>

    <el-table :data="consultationList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="咨询ID" width="80" />
      <el-table-column prop="question" label="咨询问题" min-width="300" />
      <el-table-column prop="answer" label="回复内容" min-width="300">
        <template #default="scope">
          {{ scope.row.answer || '暂无回复' }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === '已回复' ? 'success' : 'warning'">
            {{ scope.row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="replyTime" label="回复时间" width="180">
        <template #default="scope">
          {{ scope.row.replyTime ? formatDateTime(scope.row.replyTime) : '-' }}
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

    <el-dialog v-model="showDialog" title="提交咨询" width="600px">
      <el-form :model="consultationForm" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="咨询问题" prop="question">
          <el-input
            v-model="consultationForm.question"
            type="textarea"
            :rows="5"
            placeholder="请输入您的问题"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getMyConsultations, createConsultation } from '../api/consultation'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '../utils/format'

const loading = ref(false)
const submitLoading = ref(false)
const showDialog = ref(false)
const consultationList = ref([])
const formRef = ref(null)

const consultationForm = reactive({
  question: ''
})

const rules = {
  question: [{ required: true, message: '请输入咨询问题', trigger: 'blur' }]
}

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadConsultations = async () => {
  loading.value = true
  try {
    const res = await getMyConsultations({
      current: pagination.current,
      size: pagination.size
    })
    consultationList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载咨询列表失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true
      try {
        await createConsultation(consultationForm)
        ElMessage.success('提交成功')
        showDialog.value = false
        consultationForm.question = ''
        loadConsultations()
      } catch (error) {
        ElMessage.error('提交失败')
      } finally {
        submitLoading.value = false
      }
    }
  })
}

const handleSizeChange = () => {
  loadConsultations()
}

const handleCurrentChange = () => {
  loadConsultations()
}

onMounted(() => {
  loadConsultations()
})
</script>

<style scoped>
.consultation-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px 24px 40px;
}

.consultation-container h2 {
  margin-bottom: 20px;
  color: #27314a;
}
</style>











