<template>
  <div class="home-container">
    <el-carousel height="400px" :interval="5000">
      <el-carousel-item v-for="item in banners" :key="item.id">
        <div class="banner-item" :style="{ backgroundImage: `url(${getBannerImageUrl(item.imageUrl)})` }">
          <div class="banner-content">
            <h1>{{ item.title }}</h1>
            <p>{{ item.description }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="content-section">
      <div class="section-header">
        <h2>精品文物</h2>
        <div class="section-divider"></div>
      </div>
      <el-row :gutter="30" v-loading="loading">
        <el-col :span="6" v-for="artifact in hotArtifacts" :key="artifact.id">
          <div class="artifact-card" @click="goToDetail(artifact.id)">
            <div class="artifact-image-wrapper">
              <img :src="getImageUrl(artifact.imageUrl)" class="artifact-image" />
            </div>
            <div class="artifact-info">
              <h3>{{ artifact.name }}</h3>
              <p>{{ artifact.dynasty }} / {{ artifact.material }}</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div v-if="!userStore.isLogin" class="home-cta">
      <div class="home-cta-content">
        <h3>开启您的文化探索之旅</h3>
        <p>立即登录，体验预约参观、在线咨询、珍品收藏等个性化服务</p>
        <div class="home-cta-actions">
          <el-button type="primary" @click="goLogin">账号登录</el-button>
          <el-button type="primary" plain @click="goRegister">加入我们</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { getArtifactList } from '../api/artifact'
import { getBannerList } from '../api/banner'
import { getImageUrl } from '../utils/format'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const hotArtifacts = ref([])

const defaultBanners = [
  { id: 1, title: '探索千年文明', description: '感受历史的厚重与文化的传承', imageUrl: '/banner1.jpg' },
  { id: 2, title: '文物精品展示', description: '领略古代工艺的精湛技艺', imageUrl: '/banner2.jpg' },
  { id: 3, title: '预约参观', description: '近距离欣赏珍贵文物', imageUrl: '/banner3.jpg' }
]

const banners = ref(defaultBanners)

const getBannerImageUrl = (url) => {
  if (!url) return '/placeholder.jpg'
  if (url.startsWith('http://') || url.startsWith('https://') || url.startsWith('/banner')) {
    return url
  }
  if (url.startsWith('/api/uploads/')) {
    return `http://localhost:8080${url}`
  }
  if (url.startsWith('/uploads/')) {
    return `http://localhost:8080/api${url}`
  }
  return url
}

const loadBanners = async () => {
  try {
    const res = await getBannerList()
    if (res.data && res.data.length > 0) {
      banners.value = res.data
    }
  } catch (error) {
    console.error('加载轮播图失败，使用默认轮播图', error)
  }
}

// getImageUrl 已从 format.js 导入

const goToDetail = (id) => {
  router.push(`/artifact/${id}`)
}

const goLogin = () => {
  router.push('/login')
}

const goRegister = () => {
  router.push('/register')
}

const loadHotArtifacts = async () => {
  loading.value = true
  try {
    const res = await getArtifactList({ current: 1, size: 8, status: '在展' })
    hotArtifacts.value = res.data.records
  } catch (error) {
    console.error('加载热门文物失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  // 如果已登录但用户信息为空，先获取用户信息
  if (userStore.isLogin && !userStore.userInfo) {
    await userStore.fetchUserInfo()
  }
  loadBanners()
  loadHotArtifacts()
})
</script>

<style scoped>
.home-container {
  padding-bottom: 80px;
}

.banner-item {
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
}

.banner-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: #ffffff;
  max-width: 800px;
}

.banner-content h1 {
  font-size: 56px;
  margin-bottom: 24px;
  font-weight: 800;
  letter-spacing: 4px;
  text-transform: uppercase;
}

.banner-content p {
  font-size: 20px;
  font-weight: 300;
  letter-spacing: 2px;
  opacity: 0.9;
}

.content-section {
  max-width: 1200px;
  margin: 64px auto 0;
  padding: 0 24px;
}

.section-header {
  text-align: center;
  margin-bottom: 48px;
}

.section-header h2 {
  font-size: 32px;
  color: var(--museum-primary);
  font-weight: 700;
  margin-bottom: 12px;
  letter-spacing: 2px;
}

.section-divider {
  width: 60px;
  height: 3px;
  background: var(--museum-accent);
  margin: 0 auto;
}

.artifact-card {
  border: none !important;
  background: transparent !important;
  box-shadow: none !important;
  margin-bottom: 40px;
}

.artifact-image-wrapper {
  position: relative;
  width: 100%;
  height: 280px;
  border-radius: var(--museum-border-radius-md);
  overflow: hidden;
  margin-bottom: 16px;
}

.artifact-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.6s cubic-bezier(0.165, 0.84, 0.44, 1);
}

.artifact-card:hover .artifact-image {
  transform: scale(1.1);
}

.artifact-info {
  text-align: center;
  padding: 0;
}

.artifact-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: var(--museum-text-primary);
  font-weight: 700;
}

.artifact-info p {
  margin: 0;
  font-size: 14px;
  color: var(--museum-text-light);
  font-weight: 500;
}

.home-cta {
  margin-top: 80px;
  background-color: var(--museum-primary);
  padding: 80px 0;
  color: #ffffff;
}

.home-cta-content {
  max-width: 800px;
  margin: 0 auto;
  text-align: center;
}

.home-cta h3 {
  font-size: 32px;
  margin-bottom: 16px;
  color: var(--museum-accent);
}

.home-cta p {
  font-size: 18px;
  opacity: 0.8;
  margin-bottom: 40px;
}

.home-cta-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.home-cta-actions :deep(.el-button) {
  padding: 12px 32px;
  font-size: 16px;
}
</style>

