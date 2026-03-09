<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>课程管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-input v-model="q" placeholder="搜索课程标题/教练" clearable style="width:240px" @keyup.enter.native="onSearch" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="openAdd" round>新增课程</el-button>
    </div>
    <template v-if="loading">
      <div class="row">
        <div class="col-24" style="margin-bottom:8px"><div class="skeleton-line"></div></div>
        <div class="col-24" style="margin-bottom:8px"><div class="skeleton-line"></div></div>
        <div class="col-24" style="margin-bottom:8px"><div class="skeleton-line"></div></div>
      </div>
    </template>
    <el-table v-else :data="courses" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="title" label="课程" />
      <el-table-column prop="coachName" label="教练" width="160" />
      <el-table-column prop="price" label="价格" width="120" />
      <el-table-column prop="unlockCount" label="解锁人数" width="120" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" round>编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)" round>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && (courses?.length||0)===0" description="暂无课程数据" />
    <el-pagination v-if="!loading" background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
    <el-dialog v-model="show" :title="editing?'编辑课程':'新增课程'" width="560px" :append-to-body="true">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="教练"><el-input v-model="form.coachName" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :step="1" /></el-form-item>
        <el-form-item label="封面"><el-input v-model="form.cover" /></el-form-item>
        <el-form-item label="解锁数"><el-input-number v-model="form.unlockCount" :min="0" :step="1" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.desc" type="textarea" /></el-form-item>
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
const courses = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const q = ref('')
const loading = ref(false)
const load = async () => {
  loading.value = true
  try {
    const { data } = await http.get('/admin/courses', { params: { page: page.value, size: size.value, q: q.value || undefined } })
    courses.value = data.records || data
    total.value = data.total ?? (courses.value?.length || 0)
  } catch (e) {
    courses.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }
const show = ref(false)
const editing = ref(false)
const form = ref({ title:'', coachName:'', price:0, cover:'', unlockCount:0, desc:'' })
const saving = ref(false)
const openAdd = () => { editing.value=false; form.value={ title:'', coachName:'', price:0, cover:'', unlockCount:0, desc:'' }; show.value=true }
const openEdit = (row) => { editing.value=true; form.value={ id:row.id, title:row.title, coachName:row.coachName, price:row.price, cover:row.cover, unlockCount:row.unlockCount, desc:row.desc }; show.value=true }
const submit = async () => {
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/courses/${form.value.id}`, form.value)
    else await http.post('/admin/courses', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || '保存失败'
    ElMessage.error(msg)
  } finally { saving.value=false }
}
const remove = async (row) => { await http.delete(`/admin/courses/${row.id}`); await load() }
</script>
