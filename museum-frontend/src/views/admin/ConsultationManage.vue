<template>
  <div class="consultation-manage-container">
    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="状态">
        <el-select v-model="filterForm.status" placeholder="全部" clearable style="width: 150px">
          <el-option label="待回复" value="待回复" />
          <el-option label="已回复" value="已回复" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="consultationList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="userId" label="用户ID" width="100" />
      <el-table-column prop="question" label="咨询问题" min-width="300" show-overflow-tooltip />
      <el-table-column prop="answer" label="回复内容" min-width="300" show-overflow-tooltip>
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
      <el-table-column prop="replyTime" label="回复时间" width="200" show-overflow-tooltip>
        <template #default="scope">
          {{ scope.row.replyTime ? formatDateTime(scope.row.replyTime) : '-' }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '待回复'"
            type="primary"
            size="small"
            @click="handleReply(scope.row)"
          >
            回复
          </el-button>
          <span v-else style="color: #909399;">-</span>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAllConsultations, replyConsultation } from '../../api/consultation'
import { ElMessage } from 'element-plus'
import { formatDateTime } from '../../utils/format'

const loading = ref(false)
const replyLoading = ref(false)
const showReplyDialog = ref(false)
const consultationList = ref([])
const currentId = ref(null)
const currentQuestion = ref('')

const filterForm = reactive({
  status: ''
})

const replyForm = reactive({
  answer: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const loadConsultations = async () => {
  loading.value = true
  try {
    const res = await getAllConsultations({
      current: pagination.current,
      size: pagination.size,
      status: filterForm.status || undefined
    })
    consultationList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载咨询列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadConsultations()
}

const handleReset = () => {
  filterForm.status = ''
  handleSearch()
}

const handleReply = (row) => {
  currentId.value = row.id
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
    await replyConsultation(currentId.value, replyForm.answer)
    ElMessage.success('回复成功')
    showReplyDialog.value = false
    replyForm.answer = ''
    loadConsultations()
  } catch (error) {
    ElMessage.error('回复失败')
  } finally {
    replyLoading.value = false
  }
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
.consultation-manage-container {
  background-color: #ffffff;
  padding: 32px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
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








