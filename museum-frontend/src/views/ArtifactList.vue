<template>
  <div class="artifact-list-container">
    <div class="filter-section">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="关键词">
          <el-input v-model="filterForm.keyword" placeholder="搜索文物名称" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="filterForm.categoryId" placeholder="请选择分类" clearable style="width: 140px">
            <el-option
              v-for="category in categories"
              :key="category.id"
              :label="category.categoryName"
              :value="category.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="朝代">
          <el-select v-model="filterForm.dynasty" placeholder="请选择朝代" clearable style="width: 120px">
            <el-option label="商代" value="商" />
            <el-option label="西周" value="周" />
            <el-option label="秦代" value="秦" />
            <el-option label="汉代" value="汉" />
            <el-option label="唐代" value="唐" />
            <el-option label="宋代" value="宋" />
            <el-option label="元代" value="元" />
            <el-option label="明代" value="明" />
            <el-option label="清代" value="清" />
            <el-option label="东晋" value="东晋" />
            <el-option label="新石器时代" value="新石器时代" />
          </el-select>
        </el-form-item>
        <el-form-item label="材质">
          <el-select v-model="filterForm.material" placeholder="请选择材质" clearable style="width: 120px">
            <el-option label="青铜" value="青铜" />
            <el-option label="陶瓷" value="陶瓷" />
            <el-option label="玉器" value="玉器" />
            <el-option label="金银" value="金银" />
            <el-option label="书画" value="书画" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="30" v-loading="loading">
      <el-col :span="6" v-for="artifact in artifactList" :key="artifact.id">
        <div class="artifact-card" @click="goToDetail(artifact.id)">
          <div class="artifact-image-wrapper">
            <el-tag :type="getStatusType(artifact.status)" class="artifact-status-tag" effect="dark">
              {{ artifact.status }}
            </el-tag>
            <img :src="getImageUrl(artifact.imageUrl)" class="artifact-image" />
          </div>
          <div class="artifact-info">
            <h3>{{ artifact.name }}</h3>
            <p>{{ artifact.dynasty }} / {{ artifact.material }}</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-pagination
      v-model:current-page="pagination.current"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[12, 24, 48]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
      style="margin-top: 20px; justify-content: center; display: flex"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getArtifactList } from '../api/artifact'
import { getCategoryList } from '../api/category'
import { getImageUrl } from '../utils/format'

const router = useRouter()
const loading = ref(false)
const artifactList = ref([])
const categories = ref([])

const filterForm = reactive({
  keyword: '',
  categoryId: null,
  dynasty: '',
  material: '',
  status: '' // 不默认设置状态，允许搜索所有状态的文物
})

const pagination = reactive({
  current: 1,
  size: 12,
  total: 0
})

// getImageUrl 已从 format.js 导入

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

const goToDetail = (id) => {
  router.push(`/artifact/${id}`)
}

const loadCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败', error)
  }
}

const loadArtifacts = async () => {
  loading.value = true
  try {
    // 过滤空值，只传递有效的搜索条件
    const params = {
      current: pagination.current,
      size: pagination.size
    }
    // 只传递非空的搜索条件
    if (filterForm.keyword && filterForm.keyword.trim()) {
      params.keyword = filterForm.keyword.trim()
    }
    if (filterForm.categoryId) {
      params.categoryId = filterForm.categoryId
    }
    if (filterForm.dynasty && filterForm.dynasty.trim()) {
      params.dynasty = filterForm.dynasty.trim()
    }
    if (filterForm.material && filterForm.material.trim()) {
      params.material = filterForm.material.trim()
    }
    // 默认只显示在展状态的文物，但允许搜索时去掉这个限制
    if (filterForm.status && filterForm.status.trim()) {
      params.status = filterForm.status.trim()
    }
    const res = await getArtifactList(params)
    artifactList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error('加载文物列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadArtifacts()
}

const handleReset = () => {
  filterForm.keyword = ''
  filterForm.categoryId = null
  filterForm.dynasty = ''
  filterForm.material = ''
  filterForm.status = ''
  handleSearch()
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
.artifact-list-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 24px;
}

.filter-section {
  background: var(--museum-bg-light);
  padding: 32px;
  border-radius: var(--museum-border-radius-md);
  margin-bottom: 48px;
  border: 1px solid var(--museum-border-light);
  box-shadow: var(--museum-shadow-sm);
}

.filter-form :deep(.el-form-item__label) {
  font-weight: 600;
  text-transform: uppercase;
  font-size: 13px;
  letter-spacing: 1px;
}

.filter-section :deep(.el-select) {
  min-width: 120px;
}

.filter-section :deep(.el-select-dropdown__item) {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  padding: 0 20px;
}

.artifact-card {
  border: none !important;
  background: transparent !important;
  box-shadow: none !important;
  margin-bottom: 48px;
  cursor: pointer;
}

.artifact-image-wrapper {
  position: relative;
  width: 100%;
  height: 300px;
  border-radius: var(--museum-border-radius-sm);
  overflow: hidden;
  margin-bottom: 20px;
  border: 1px solid var(--museum-border-light);
}

.artifact-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.8s cubic-bezier(0.165, 0.84, 0.44, 1);
}

.artifact-card:hover .artifact-image {
  transform: scale(1.08);
}

.artifact-status-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  z-index: 1;
}

.artifact-info {
  text-align: left;
}

.artifact-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: var(--museum-text-primary);
  font-weight: 700;
  letter-spacing: 0.5px;
}

.artifact-info p {
  margin: 0;
  font-size: 13px;
  color: var(--museum-text-light);
  text-transform: uppercase;
  letter-spacing: 1px;
}
</style>

