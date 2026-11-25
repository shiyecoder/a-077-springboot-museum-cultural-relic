<template>
  <div class="user-manage-container">
    <div class="toolbar">
      <el-button type="primary" @click="handleAdd">添加用户</el-button>
    </div>

    <el-form :inline="true" :model="filterForm" class="filter-form">
      <el-form-item label="关键词">
        <el-input
          v-model="filterForm.keyword"
          placeholder="用户名/姓名/手机号/邮箱"
          clearable
          @keyup.enter.native="handleSearch"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table :data="userList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="realName" label="真实姓名" width="120" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="email" label="邮箱" width="200" />
      <el-table-column prop="roleId" label="角色ID" width="100" />
      <el-table-column label="角色" width="120">
        <template #default="scope">
          <el-tag :type="scope.row.roleCode === 'ROLE_ADMIN' ? 'danger' : 'info'">
            {{ scope.row.roleCode === 'ROLE_ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <el-button 
            type="primary" 
            size="small" 
            @click="handleEdit(scope.row)"
            :disabled="isSuperAdmin(scope.row)"
          >
            编辑
          </el-button>
          <el-button 
            type="info" 
            size="small" 
            @click="handleResetPassword(scope.row)"
            :disabled="isSuperAdmin(scope.row)"
          >
            重置密码
          </el-button>
          <el-button
            :type="scope.row.status === 1 ? 'warning' : 'success'"
            size="small"
            @click="handleToggleStatus(scope.row)"
            :disabled="isSuperAdmin(scope.row)"
          >
            {{ scope.row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button 
            type="danger" 
            size="small" 
            @click="handleDelete(scope.row.id)"
            :disabled="isSuperAdmin(scope.row)"
          >
            删除
          </el-button>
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
      <el-alert
        v-if="currentId && isSuperAdmin(userForm)"
        title="超级管理员账户"
        type="warning"
        :closable="false"
        class="admin-alert"
      >
        <template #default>
          <div>超级管理员账户不允许被编辑、删除或禁用。如需修改，请联系系统管理员。</div>
        </template>
      </el-alert>
      <el-form :model="userForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" :disabled="!!currentId || (currentId && isSuperAdmin(userForm))" />
        </el-form-item>
        <el-form-item label="密码" v-if="!currentId">
          <el-input v-model="userForm.password" type="password" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="userForm.realName" :disabled="currentId && isSuperAdmin(userForm)" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" :disabled="currentId && isSuperAdmin(userForm)" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" :disabled="currentId && isSuperAdmin(userForm)" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select 
            v-model="userForm.roleId" 
            placeholder="请选择角色"
            style="width: 100%"
            :disabled="currentId && isSuperAdmin(userForm)"
          >
            <el-option
              v-for="role in roleList"
              :key="role.id"
              :label="role.roleName"
              :value="role.id"
            />
          </el-select>
          <div v-if="currentId && isSuperAdmin(userForm)" style="color: #f56c6c; font-size: 12px; margin-top: 5px;">
            超级管理员不允许修改角色
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="userForm.status" style="width: 100%" :disabled="currentId && isSuperAdmin(userForm)">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleSave" 
          :loading="saveLoading"
          :disabled="currentId && isSuperAdmin(userForm)"
        >
          保存
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showResetPasswordDialog" title="重置密码" width="400px">
      <el-form :model="resetPasswordForm" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="resetPasswordForm.username" disabled />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="resetPasswordForm.newPassword" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showResetPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitResetPassword" :loading="resetPasswordLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { getUserList, addUser, updateUser, deleteUser, resetPassword, getRoleList } from '../../api/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { formatDateTime } from '../../utils/format'
import { ROLE_CODE } from '../../utils/constants'

const loading = ref(false)
const saveLoading = ref(false)
const resetPasswordLoading = ref(false)
const showDialog = ref(false)
const showResetPasswordDialog = ref(false)
const userList = ref([])
const roleList = ref([])
const currentId = ref(null)
const resetPasswordForm = reactive({
  userId: null,
  username: '',
  newPassword: ''
})

const userForm = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleId: 1,
  status: 1
})

const filterForm = reactive({
  keyword: ''
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const dialogTitle = computed(() => currentId.value ? '编辑用户' : '添加用户')

// 判断是否为超级管理员
const isSuperAdmin = (user) => {
  return user.roleCode === ROLE_CODE.ADMIN || user.username === 'admin'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size
    }
    if (filterForm.keyword) {
      params.keyword = filterForm.keyword
    }
    const res = await getUserList(params)
    userList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.current = 1
  loadUsers()
}

const handleReset = () => {
  filterForm.keyword = ''
  handleSearch()
}

const loadRoles = async () => {
  try {
    const res = await getRoleList()
    roleList.value = res.data || []
  } catch (error) {
    console.error('加载角色列表失败', error)
  }
}

const handleAdd = () => {
  resetForm()
  showDialog.value = true
}

// 当对话框打开时加载角色列表
watch(showDialog, (newVal) => {
  if (newVal) {
    loadRoles()
  }
})

const handleEdit = (row) => {
  if (isSuperAdmin(row)) {
    ElMessage.warning('超级管理员不允许被编辑')
    return
  }
  currentId.value = row.id
  Object.assign(userForm, {
    ...row,
    password: ''
  })
  showDialog.value = true
}

const handleSave = async () => {
  saveLoading.value = true
  try {
    const data = { ...userForm }
    if (currentId.value) {
      if (!data.password) {
        delete data.password
      }
      await updateUser(currentId.value, data)
      ElMessage.success('更新成功')
    } else {
      if (!data.password) {
        ElMessage.warning('请设置密码')
        saveLoading.value = false
        return
      }
      await addUser(data)
      ElMessage.success('添加成功')
    }
    showDialog.value = false
    resetForm()
    loadUsers()
  } catch (error) {
    ElMessage.error('保存失败')
  } finally {
    saveLoading.value = false
  }
}

const handleToggleStatus = async (row) => {
  if (isSuperAdmin(row)) {
    ElMessage.warning('超级管理员不允许被禁用')
    return
  }
  try {
    const newStatus = row.status === 1 ? 0 : 1
    await updateUser(row.id, { status: newStatus })
    ElMessage.success('操作成功')
    loadUsers()
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '操作失败')
  }
}

const handleDelete = async (id) => {
  const user = userList.value.find(u => u.id === id)
  if (user && isSuperAdmin(user)) {
    ElMessage.warning('超级管理员不允许被删除')
    return
  }
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteUser(id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

const handleResetPassword = (row) => {
  if (isSuperAdmin(row)) {
    ElMessage.warning('超级管理员密码不允许被重置')
    return
  }
  resetPasswordForm.userId = row.id
  resetPasswordForm.username = row.username
  resetPasswordForm.newPassword = ''
  showResetPasswordDialog.value = true
}

const handleSubmitResetPassword = async () => {
  if (!resetPasswordForm.newPassword || resetPasswordForm.newPassword.length < 6) {
    ElMessage.warning('密码长度不能少于6位')
    return
  }
  resetPasswordLoading.value = true
  try {
    await resetPassword(resetPasswordForm.userId, resetPasswordForm.newPassword)
    ElMessage.success('密码重置成功')
    showResetPasswordDialog.value = false
    resetPasswordForm.newPassword = ''
  } catch (error) {
    ElMessage.error('密码重置失败')
  } finally {
    resetPasswordLoading.value = false
  }
}

const resetForm = () => {
  currentId.value = null
  Object.assign(userForm, {
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    roleId: 1,
    status: 1
  })
}

const handleSizeChange = () => {
  loadUsers()
}

const handleCurrentChange = () => {
  loadUsers()
}

onMounted(() => {
  loadUsers()
  loadRoles()
})
</script>

<style scoped>
.user-manage-container {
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

.admin-alert {
  margin-bottom: 20px;
}
</style>

