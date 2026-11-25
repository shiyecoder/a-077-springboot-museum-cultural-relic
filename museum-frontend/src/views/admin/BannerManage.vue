<template>
  <div class="banner-manage-container">
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">添加轮播图</el-button>
    </div>

    <el-table :data="bannerList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图片" width="200">
        <template #default="scope">
          <img :src="formatImageUrl(scope.row.imageUrl)" style="width: 160px; height: 80px; object-fit: cover; border-radius: 4px;" />
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="200" />
      <el-table-column prop="description" label="描述" />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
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

    <el-dialog v-model="showDialog" :title="dialogTitle" width="600px">
      <el-form :model="bannerForm" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="bannerForm.title" placeholder="轮播图标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="bannerForm.description" placeholder="轮播图描述" />
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            :action="uploadAction"
            :headers="uploadHeaders"
            list-type="picture-card"
            :file-list="imageList"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :on-remove="handleRemoveImage"
            :before-upload="beforeUpload"
            :limit="1"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="bannerForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="bannerForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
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
import { getBannerPage, addBanner, updateBanner, deleteBanner } from '../../api/banner'
import { useUserStore } from '../../store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { formatDateTime } from '../../utils/format'

const userStore = useUserStore()
const loading = ref(false)
const saveLoading = ref(false)
const showDialog = ref(false)
const bannerList = ref([])
const currentId = ref(null)
const imageList = ref([])

const uploadAction = '/api/file/upload'
const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

const bannerForm = reactive({
  title: '',
  description: '',
  imageUrl: '',
  sortOrder: 0,
  status: 1
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogTitle = computed(() => currentId.value ? '编辑轮播图' : '添加轮播图')

const formatImageUrl = (url) => {
  if (!url) return '/placeholder.jpg'
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  url = url.replace(/^\/api\/api\//, '/api/')
  if (url.startsWith('/api/uploads/')) return `http://localhost:8080${url}`
  if (url.startsWith('/uploads/')) return `http://localhost:8080/api${url}`
  if (url.startsWith('/api/')) return `http://localhost:8080${url}`
  if (url.startsWith('/')) return `http://localhost:8080${url}`
  return `http://localhost:8080/api/uploads/${url}`
}

const loadBannerList = async () => {
  loading.value = true
  try {
    const res = await getBannerPage({ current: pagination.current, size: pagination.size })
    bannerList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载轮播图列表失败')
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  currentId.value = null
  bannerForm.title = ''
  bannerForm.description = ''
  bannerForm.imageUrl = ''
  bannerForm.sortOrder = 0
  bannerForm.status = 1
  imageList.value = []
  showDialog.value = true
}

const handleEdit = (row) => {
  currentId.value = row.id
  bannerForm.title = row.title
  bannerForm.description = row.description
  bannerForm.imageUrl = row.imageUrl
  bannerForm.sortOrder = row.sortOrder
  bannerForm.status = row.status
  imageList.value = row.imageUrl ? [{
    uid: 0,
    name: 'banner.jpg',
    url: formatImageUrl(row.imageUrl)
  }] : []
  showDialog.value = true
}

const handleSave = async () => {
  if (!bannerForm.title) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!bannerForm.imageUrl) {
    ElMessage.warning('请上传图片')
    return
  }
  saveLoading.value = true
  try {
    if (currentId.value) {
      await updateBanner(currentId.value, { ...bannerForm })
      ElMessage.success('更新成功')
    } else {
      await addBanner({ ...bannerForm })
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    loadBannerList()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该轮播图吗？', '提示', { type: 'warning' })
    await deleteBanner(id)
    ElMessage.success('删除成功')
    loadBannerList()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleUploadSuccess = (response) => {
  if (response.code === 200 && response.data) {
    const urls = response.data
    if (urls.length > 0) {
      bannerForm.imageUrl = urls[0]
      imageList.value = [{
        uid: Date.now(),
        name: 'banner.jpg',
        url: formatImageUrl(urls[0])
      }]
    }
  } else {
    ElMessage.error('上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const handleRemoveImage = () => {
  bannerForm.imageUrl = ''
  imageList.value = []
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB！')
    return false
  }
  return true
}

const handleSizeChange = (val) => {
  pagination.size = val
  pagination.current = 1
  loadBannerList()
}

const handleCurrentChange = (val) => {
  pagination.current = val
  loadBannerList()
}

onMounted(() => {
  loadBannerList()
})
</script>

<style scoped>
.banner-manage-container {
  padding: 20px;
}

.toolbar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
