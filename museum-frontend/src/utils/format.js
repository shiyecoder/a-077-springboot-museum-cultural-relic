// 格式化工具函数

// 格式化日期
export const formatDate = (date, format = 'YYYY-MM-DD') => {
  if (!date) return ''
  const d = new Date(date)
  if (isNaN(d.getTime())) return ''
  
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hour = String(d.getHours()).padStart(2, '0')
  const minute = String(d.getMinutes()).padStart(2, '0')
  const second = String(d.getSeconds()).padStart(2, '0')
  
  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hour)
    .replace('mm', minute)
    .replace('ss', second)
}

// 格式化日期时间（默认格式：YYYY-MM-DD HH:mm:ss）
export const formatDateTime = (date) => {
  return formatDate(date, 'YYYY-MM-DD HH:mm:ss')
}

// 格式化日期（默认格式：YYYY-MM-DD）
export const formatDateOnly = (date) => {
  return formatDate(date, 'YYYY-MM-DD')
}

// 格式化文件大小
export const formatFileSize = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return Math.round(bytes / Math.pow(k, i) * 100) / 100 + ' ' + sizes[i]
}

// 获取图片URL
export const getImageUrl = (imageUrl) => {
  if (!imageUrl) return '/placeholder.jpg'
  try {
    const images = JSON.parse(imageUrl)
    if (Array.isArray(images) && images.length > 0) {
      const url = images[0]
      return formatImageUrl(url)
    }
    return '/placeholder.jpg'
  } catch {
    if (imageUrl && imageUrl.trim()) {
      return formatImageUrl(imageUrl)
    }
    return '/placeholder.jpg'
  }
}

// 格式化图片URL，确保路径正确
// 统一返回相对路径，交给 vite 代理 / nginx 处理。
// 原来这里把 http://localhost:8080 写死，换端口（或部署到线上）图片全挂。
function formatImageUrl(url) {
  if (!url) return '/placeholder.jpg'

  // 如果已经是完整的HTTP URL，直接返回
  if (url.startsWith('http://') || url.startsWith('https://')) {
    return url
  }

  // 移除可能存在的重复前缀
  url = url.replace(/^\/api\/api\//, '/api/')

  // 后端上传目录的接口是 /api/uploads/**，补上 /api 前缀
  if (url.startsWith('/uploads/')) {
    return `/api${url}`
  }

  // /api/** 与 /images/**、/banner*.jpg 等静态资源都按相对路径直接引用
  if (url.startsWith('/')) {
    return url
  }

  // 没有前导斜杠的（如 uploads/xxx.jpg），按上传接口处理
  return `/api/${url}`
}

// 获取所有图片URL
export const getAllImageUrls = (imageUrl) => {
  if (!imageUrl) return ['/placeholder.jpg']
  try {
    const images = JSON.parse(imageUrl)
    if (Array.isArray(images) && images.length > 0) {
      return images.map(url => formatImageUrl(url))
    }
    return ['/placeholder.jpg']
  } catch {
    if (imageUrl && imageUrl.trim()) {
      return [formatImageUrl(imageUrl)]
    }
    return ['/placeholder.jpg']
  }
}






