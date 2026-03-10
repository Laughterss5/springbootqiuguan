<template>
  <div class="page-container">
    <!-- 顶部搜索栏 -->
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">搜索用户:</span>
        <el-input 
          v-model="q" 
          placeholder="请输入用户名或手机号..." 
          clearable 
          class="filter-input" 
          @keyup.enter="onSearch"
        >
          <template #append>
            <el-button type="primary" @click="onSearch" icon="Search">搜索</el-button>
          </template>
        </el-input>
      </div>
      <div class="filter-actions">
        <el-button type="default" icon="Plus" @click="openAdd">新增用户</el-button>
        <el-button type="danger" icon="Delete" plain disabled>批量删除</el-button>
      </div>
    </div>

      <div class="table-container">
        <el-table 
          :data="users" 
          style="width: 100%"
          :header-cell-style="{ background: '#f5f7fa', color: '#333', fontWeight: 'bold' }"
          height="calc(100vh - 220px)"
        >
        <el-table-column type="selection" width="40" align="center" />
        <el-table-column prop="id" label="ID" width="60" align="center" sortable>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #909399">{{ row.id }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="头像" width="70" align="center">
          <template #default="{ row }">
            <el-avatar :size="32" :src="row.avatarBase64 ? 'data:image/png;base64,'+row.avatarBase64 : 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
          </template>
        </el-table-column>

        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="font-weight: 700; color: #303133">{{ row.username }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="role" label="角色" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ROLE_ADMIN' ? 'danger' : 'info'" size="small">
              {{ row.role === 'ROLE_ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="联系电话" width="130" align="center">
          <template #default="{ row }">
            <span style="font-weight: 500; color: #606266">{{ row.phone }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #606266">{{ row.email }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="160" align="center" sortable>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #303133">{{ row.createdAt }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Search" @click="openEdit(row)">详情</el-button>
            <el-button link type="primary" icon="Edit" @click="openEdit(row)">修改</el-button>
            <el-button link type="danger" icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <span class="total-text">共 {{ total }} 条</span>
        <el-pagination 
          background 
          layout="prev, pager, next, jumper" 
          :current-page="page" 
          :page-size="size" 
          :total="total" 
          @current-change="onPage" 
        />
      </div>
    </div>

    <!-- 编辑/新增弹窗 -->
    <el-dialog 
      v-model="show" 
      :title="editing ? '编辑用户' : '新增用户'" 
      width="500px" 
      destroy-on-close
      class="custom-dialog"
    >
      <el-form :model="form" label-width="80px" class="form-content">
        <el-form-item label="头像">
          <div style="display:flex; align-items:center; gap:12px">
            <el-avatar :size="60" :src="form.avatarBase64 ? 'data:image/png;base64,'+form.avatarBase64 : 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
            <el-upload
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarChange"
              accept="image/*"
            >
              <el-button size="small">更换头像</el-button>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option label="普通用户" value="ROLE_USER" />
            <el-option label="管理员" value="ROLE_ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="!editing" label="密码" required>
          <el-input v-model="form.passwordHash" type="password" placeholder="请输入初始密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="show = false">取消</el-button>
          <el-button type="primary" @click="submit" :loading="saving">确认保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Delete, Edit } from '@element-plus/icons-vue'
import http from '../../services/http'

const users = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const q = ref('')

const load = async () => {
  const { data } = await http.get('/admin/users', { params: { page: page.value, size: size.value, q: q.value || undefined } })
  users.value = data.records || data
  total.value = data.total ?? users.value.length
}

onMounted(load)

const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }

const show = ref(false)
const editing = ref(false)
const form = ref({ username:'', email:'', phone:'', role:'ROLE_USER', passwordHash:'', avatarBase64: '' })
const saving = ref(false)

const openAdd = () => { editing.value=false; form.value={ username:'', email:'', phone:'', role:'ROLE_USER', passwordHash:'', avatarBase64: '' }; show.value=true }
const openEdit = (row) => { 
  editing.value=true; 
  form.value={ 
    id:row.id, 
    username:row.username, 
    email:row.email, 
    phone:row.phone, 
    role:row.role,
    avatarBase64: row.avatarBase64 
  } 
  show.value=true 
}

const handleAvatarChange = (file) => {
  const reader = new FileReader()
  reader.readAsDataURL(file.raw)
  reader.onload = () => {
    // remove data:image/png;base64, prefix
    form.value.avatarBase64 = reader.result.split(',')[1]
  }
}

const submit = async () => {
  if(!form.value.username) return ElMessage.warning('请输入用户名')
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/users/${form.value.id}`, form.value)
    else await http.post('/admin/users', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || '保存失败'
    ElMessage.error(msg)
  } finally { saving.value=false }
}

const remove = (row) => {
  ElMessageBox.confirm('确定要删除该用户吗？此操作不可恢复', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await http.delete(`/admin/users/${row.id}`)
    ElMessage.success('删除成功')
    await load()
  })
}
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f0f2f5;
  min-height: calc(100vh - 84px);
}

.filter-container {
  background: #fff;
  padding: 20px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-radius: 2px;
}

.filter-item {
  display: flex;
  align-items: center;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  margin-right: 12px;
}

.filter-input {
  width: 300px;
}

:deep(.filter-input .el-input-group__append) {
  background-color: #333; /* 黑色搜索按钮 */
  border-color: #333;
  color: #fff;
}
:deep(.filter-input .el-input-group__append:hover) {
  background-color: #000;
}

.table-container {
  background: #fff;
  padding: 20px;
  border-radius: 2px;
  height: calc(100vh - 160px); /* 固定容器高度 */
  display: flex;
  flex-direction: column;
}

.pagination-wrapper {
  margin-top: auto; /* 推到底部 */
  padding-top: 20px;
  display: flex;
  justify-content: flex-start;
  align-items: center;
  gap: 16px;
}

.total-text {
  font-size: 14px;
  color: #606266;
}

/* 按钮样式微调，模仿截图 */
.filter-actions .el-button--default {
  border-color: #dcdfe6;
  color: #606266;
}
.filter-actions .el-button--default:hover {
  color: #409eff;
  border-color: #c6e2ff;
  background-color: #ecf5ff;
}

.filter-actions .el-button--danger.is-plain {
  background: #fff;
  border-color: #f56c6c;
  color: #f56c6c;
}
.filter-actions .el-button--danger.is-plain:hover {
  background: #fef0f0;
}
</style>
