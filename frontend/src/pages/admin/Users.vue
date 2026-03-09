<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>用户管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-input v-model="q" placeholder="搜索用户名/手机号" clearable style="width:240px" @keyup.enter.native="onSearch" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
    </div>
    <div style="display:flex; justify-content:flex-end; margin-bottom:8px">
      <el-button type="primary" @click="openAdd" round>新增用户</el-button>
    </div>
    <el-table :data="users" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" width="140" />
      <el-table-column prop="createdAt" label="注册时间" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" round>编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)" round>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
    <el-dialog v-model="show" :title="editing?'编辑用户':'新增用户'" width="520px" :append-to-body="true">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="角色"><el-select v-model="form.role" style="width:200px"><el-option label="用户" value="ROLE_USER" /><el-option label="管理员" value="ROLE_ADMIN" /></el-select></el-form-item>
        <el-form-item v-if="!editing" label="密码"><el-input v-model="form.passwordHash" type="password" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="show=false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
  </div>
  </template>
<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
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
const form = ref({ username:'', email:'', phone:'', role:'ROLE_USER', passwordHash:'' })
const saving = ref(false)
const openAdd = () => { editing.value=false; form.value={ username:'', email:'', phone:'', role:'ROLE_USER', passwordHash:'' }; show.value=true }
const openEdit = (row) => { editing.value=true; form.value={ id:row.id, username:row.username, email:row.email, phone:row.phone, role:row.role } ; show.value=true }
const submit = async () => {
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
const remove = async (row) => { await http.delete(`/admin/users/${row.id}`); await load() }
</script>
