<template>
  <div class="artifact-manage-container">
    <div class="toolbar">
      <el-button type="primary" @click="showDialog = true">添加文物</el-button>
    </div>

    <el-table :data="artifactList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="图片" width="100">
        <template #default="scope">
          <el-image
            :src="getImageUrl(scope.row.imageUrl)"
            :preview-src-list="getAllImageUrls(scope.row.imageUrl)"
            fit="cover"
            style="width: 60px; height: 60px; border-radius: 4px; cursor: pointer;"
            :preview-teleported="true"
          >
            <template #error>
              <div class="image-slot" style="width: 60px; height: 60px; display: flex; align-items: center; justify-content: center; background-color: #f5f7fa; color: #909399;">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="文物名称" width="200" />
      <el-table-column prop="dynasty" label="朝代" width="100" />
      <el-table-column prop="material" label="材质" width="100" />
      <el-table-column prop="status" label="状态" width="120">
        <template #default="scope">
          <div v-if="scope.row.borrowedStatus === '已借出'">
            <el-tag type="warning" size="small">已借出</el-tag>
            <div style="font-size: 12px; color: #909399; margin-top: 2px;">
              借至：{{ scope.row.borrowedMuseum }}
            </div>
            <div v-if="scope.row.borrowedTime" style="font-size: 12px; color: #909399;">
              借出时间：{{ formatDateTime(scope.row.borrowedTime) }}
            </div>
          </div>
          <el-tag v-else :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览次数" width="100" />
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button 
            v-if="scope.row.borrowedStatus !== '已借出'" 
            type="warning" 
            size="small" 
            @click="handleBorrow(scope.row)"
          >
            借出
          </el-button>
          <el-button 
            v-if="scope.row.borrowedStatus === '已借出'" 
            type="success" 
            size="small" 
            @click="handleReturn(scope.row.id)"
          >
            归还
          </el-button>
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

    <el-dialog v-model="showDialog" :title="dialogTitle" width="800px">
      <el-form :model="artifactForm" label-width="100px">
        <el-form-item label="文物名称">
          <el-input v-model="artifactForm.name" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="artifactForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.categoryName"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="朝代">
          <el-input v-model="artifactForm.dynasty" />
        </el-form-item>
        <el-form-item label="材质">
          <el-input v-model="artifactForm.material" />
        </el-form-item>
        <el-form-item label="尺寸">
          <el-input v-model="artifactForm.size" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="artifactForm.status" style="width: 100%">
            <el-option label="在展" value="在展" />
            <el-option label="维护中" value="维护中" />
            <el-option label="库房" value="库房" />
            <el-option label="已借出" value="已借出" />
          </el-select>
        </el-form-item>
        <el-form-item label="存放位置">
          <el-input v-model="artifactForm.location" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="artifactForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="历史背景">
          <el-input v-model="artifactForm.history" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="文物图片">
          <el-upload
            :action="uploadAction"
            :headers="uploadHeaders"
            list-type="picture-card"
            :file-list="imageList"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            :on-remove="handleRemoveImage"
            :before-upload="beforeUpload"
            multiple
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSave" :loading="saveLoading">保存</el-button>
      </template>
    </el-dialog>

    <!-- 借出对话框 -->
    <el-dialog v-model="showBorrowDialog" title="借出文物" width="500px">
      <el-form :model="borrowForm" label-width="120px">
        <el-form-item label="文物名称">
          <el-input v-model="borrowForm.artifactName" disabled />
        </el-form-item>
        <el-form-item label="借出博物馆" required>
          <el-input 
            v-model="borrowForm.museumName" 
            placeholder="请输入借出博物馆名称"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBorrowDialog = false">取消</el-button>
        <el-button type="primary" @click="handleBorrowConfirm" :loading="borrowLoading">确认借出</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { getArtifactList, addArtifact, updateArtifact, deleteArtifact, borrowArtifact, returnArtifact } from '../../api/artifact'
import { getCategoryList } from '../../api/category'
import { uploadFiles } from '../../api/file'
import { useUserStore } from '../../store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
import { getImageUrl, getAllImageUrls, formatDateTime } from '../../utils/format'

const userStore = useUserStore()
const loading = ref(false)
const saveLoading = ref(false)
const showDialog = ref(false)
const showBorrowDialog = ref(false)
const borrowLoading = ref(false)
const artifactList = ref([])
const categories = ref([])
const currentId = ref(null)
const imageList = ref([])
const borrowForm = reactive({
  artifactId: null,
  artifactName: '',
  museumName: ''
})

const uploadAction = '/api/file/upload'
const uploadHeaders = computed(() => {
  return {
    Authorization: `Bearer ${userStore.token}`
  }
})

const artifactForm = reactive({
  name: '',
  categoryId: null,
  dynasty: '',
  material: '',
  size: '',
  status: '在展',
  location: '',
  description: '',
  history: '',
  imageUrl: '[]'
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogTitle = computed(() => currentId.value ? '编辑文物' : '添加文物')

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

const loadArtifacts = async () => {
  loading.value = true
  try {
    const res = await getArtifactList({
      current: pagination.current,
      size: pagination.size
    })
    artifactList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载文物列表失败')
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const handleEdit = (row) => {
  currentId.value = row.id
  Object.assign(artifactForm, row)

  // 解析图片URL
  imageList.value = []
  if (row.imageUrl) {
    try {
      const images = JSON.parse(row.imageUrl)
      if (Array.isArray(images) && images.length > 0) {
        imageList.value = images.map((url, index) => ({
          uid: index,
          name: `image${index}.jpg`,
          url: formatImageUrl(url)
        }))
      }
    } catch (e) {
      // 如果不是JSON格式，当作单个URL处理
      if (row.imageUrl && row.imageUrl.trim()) {
        imageList.value = [{
          uid: 0,
          name: 'image.jpg',
          url: formatImageUrl(row.imageUrl)
        }]
      }
    }
  }

  showDialog.value = true
}

const handleUploadSuccess = (response, file) => {
  if (response.code === 200 && response.data) {
    const urls = response.data
    urls.forEach(url => {
      let imageUrl = formatImageUrl(url)
      imageList.value.push({
        uid: Date.now() + Math.random(),
        name: file.name,
        url: imageUrl
      })
    })
    updateImageUrl()
  } else {
    ElMessage.error('上传失败')
  }
}

// 格式化图片URL，确保路径正确
const formatImageUrl = (url) => {
  if (!url) return '/placeholder.jpg'
  
  // 如果已经是完整的HTTP URL，直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }
  
  // 移除可能存在的重复前缀
  url = url.replace(/^\/api\/api\//, '/api/')
  
  // 如果以 /api/uploads/ 开头，直接拼接完整URL
  if (url.startsWith('/api/uploads/')) {
    return `http://localhost:8080${url}`
  }
  
  // 如果以 /uploads/ 开头，加上 /api 前缀
  if (url.startsWith('/uploads/')) {
    return `http://localhost:8080/api${url}`
  }
  
  // 如果以 /api/ 开头，直接拼接完整URL
  if (url.startsWith('/api/')) {
    return `http://localhost:8080${url}`
  }
  
  // 如果以 / 开头，直接拼接完整URL
  if (url.startsWith('/')) {
    return `http://localhost:8080${url}`
  }
  
  // 其他情况，加上 /api/ 前缀
  return `http://localhost:8080/api/${url}`
}

const handleRemoveImage = (file) => {
  const index = imageList.value.findIndex(item => item.uid === file.uid)
  if (index > -1) {
    imageList.value.splice(index, 1)
    updateImageUrl()
  }
}

const updateImageUrl = () => {
  const urls = imageList.value.map(item => {
    // 提取相对路径
    if (item.url.includes('/uploads/')) {
      // 如果包含 /api/uploads/，提取 /uploads/ 部分
      if (item.url.includes('/api/uploads/')) {
        return item.url.substring(item.url.indexOf('/api/uploads/') + 5) // 跳过 '/api'，保留 '/uploads/...'
      }
      return item.url.substring(item.url.indexOf('/uploads/'))
    }
    return item.url
  })
  artifactForm.imageUrl = JSON.stringify(urls)
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过10MB!')
    return false
  }
  return true
}

const handleUploadError = () => {
  ElMessage.error('上传失败，请重试')
}

const handleSave = async () => {
  saveLoading.value = true
  try {
    if (currentId.value) {
      await updateArtifact(currentId.value, artifactForm)
      ElMessage.success('更新成功')
    } else {
      await addArtifact(artifactForm)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    resetForm()
    loadArtifacts()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该文物吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteArtifact(id)
    ElMessage.success('删除成功')
    loadArtifacts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleBorrow = (row) => {
  borrowForm.artifactId = row.id
  borrowForm.artifactName = row.name
  borrowForm.museumName = ''
  showBorrowDialog.value = true
}

const handleBorrowConfirm = async () => {
  if (!borrowForm.museumName || !borrowForm.museumName.trim()) {
    ElMessage.warning('请输入借出博物馆名称')
    return
  }
  borrowLoading.value = true
  try {
    await borrowArtifact(borrowForm.artifactId, borrowForm.museumName.trim())
    ElMessage.success('借出成功')
    showBorrowDialog.value = false
    loadArtifacts()
  } catch (error) {
    ElMessage.error(error.message || '借出失败')
  } finally {
    borrowLoading.value = false
  }
}

const handleReturn = async (id) => {
  try {
    await ElMessageBox.confirm('确定要归还该文物吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await returnArtifact(id)
    ElMessage.success('归还成功')
    loadArtifacts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '归还失败')
    }
  }
}

const resetForm = () => {
  currentId.value = null
  imageList.value = []
  Object.assign(artifactForm, {
    name: '',
    categoryId: null,
    dynasty: '',
    material: '',
    size: '',
    status: '在展',
    location: '',
    description: '',
    history: '',
    imageUrl: '[]'
  })
}

const handleSizeChange = () => {
  loadArtifacts()
}

const handleCurrentChange = () => {
  loadArtifacts()
}

onMounted(() => {
  loadCategories()
  loadArtifacts()
})
</script>

<style scoped>
.artifact-manage-container {
  max-width: 1200px;
  margin: 0 auto;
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

