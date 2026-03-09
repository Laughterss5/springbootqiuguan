<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>场地管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-input v-model="q" placeholder="搜索场馆名称/类型" clearable style="width:240px" @keyup.enter.native="onSearch" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
    </div>
    <div style="display:flex; justify-content:flex-end; margin-bottom:8px">
      <el-button type="primary" @click="openAdd" round>新增场馆</el-button>
    </div>
    <el-table :data="venues" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="name" label="场馆" />
      <el-table-column prop="pricePerHour" label="基础价格" width="120" />
      <el-table-column prop="address" label="地址" />
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" round>编辑</el-button>
          <el-button size="small" @click="openAssoc(row)" round>关联教练</el-button>
          <el-button size="small" type="danger" @click="remove(row)" round>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
    <el-dialog v-model="show" :title="editing?'编辑场馆':'新增场馆'" width="560px" :append-to-body="true">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型"><el-input v-model="form.type" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.pricePerHour" :min="0" :step="1" /></el-form-item>
        <el-form-item label="封面"><el-input v-model="form.cover" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="show=false">取消</el-button>
        <el-button type="primary" @click="submit" :loading="saving">保存</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="assocShow" title="关联教练" width="720px" :append-to-body="true">
      <div style="display:flex; gap:12px; align-items:flex-start">
        <div style="flex:1">
          <div class="card-head" style="margin-bottom:8px"><b>已关联</b></div>
          <el-table :data="assocList" height="280" stripe>
            <el-table-column prop="name" label="教练" />
            <el-table-column prop="rating" label="评分" width="120" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }"><el-button size="small" type="danger" @click="unlink(row)" round>移除</el-button></template>
            </el-table-column>
          </el-table>
        </div>
        <div style="flex:1">
          <div class="card-head" style="margin-bottom:8px"><b>可添加</b></div>
          <el-input v-model="coachQ" placeholder="搜索教练" clearable style="margin-bottom:8px" @keyup.enter.native="loadAllCoaches" />
          <el-table :data="allCoaches" height="280" stripe>
            <el-table-column prop="name" label="教练" />
            <el-table-column prop="rating" label="评分" width="120" />
            <el-table-column label="操作" width="120">
              <template #default="{ row }"><el-button size="small" @click="link(row)" round>添加</el-button></template>
            </el-table-column>
          </el-table>
        </div>
      </div>
      <template #footer><el-button @click="assocShow=false">关闭</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import http from '../../services/http'
import { ElMessage } from 'element-plus'
const venues = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const q = ref('')
const load = async () => {
  const { data } = await http.get('/admin/venues', { params: { page: page.value, size: size.value, q: q.value || undefined } })
  venues.value = data.records || data
  total.value = data.total ?? venues.value.length
}
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }
const show = ref(false)
const editing = ref(false)
const form = ref({ name:'', type:'', address:'', pricePerHour:0, cover:'' })
const saving = ref(false)
const openAdd = () => { editing.value=false; form.value={ name:'', type:'', address:'', pricePerHour:0, cover:'' }; show.value=true }
const openEdit = (row) => { editing.value=true; form.value={ id:row.id, name:row.name, type:row.type, address:row.address, pricePerHour:row.pricePerHour, cover:row.cover }; show.value=true }
const submit = async () => {
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/venues/${form.value.id}`, form.value)
    else await http.post('/admin/venues', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || '保存失败'
    ElMessage.error(msg)
  } finally { saving.value=false }
}
const remove = async (row) => { await http.delete(`/admin/venues/${row.id}`); await load() }

const assocShow = ref(false)
const assocVenue = ref(null)
const assocList = ref([])
const allCoaches = ref([])
const coachQ = ref('')
const openAssoc = async (row) => {
  assocVenue.value = row
  assocShow.value = true
  const { data } = await http.get(`/venues/${row.id}/coaches`)
  assocList.value = data || []
  await loadAllCoaches()
}
const loadAllCoaches = async () => {
  const { data } = await http.get('/coaches', { params: { page:1, size:10, q: coachQ.value || undefined }})
  allCoaches.value = data.records || []
}
const link = async (coach) => {
  await http.post(`/admin/venues/${assocVenue.value.id}/coaches/${coach.id}`)
  ElMessage.success('已添加')
  const { data } = await http.get(`/venues/${assocVenue.value.id}/coaches`)
  assocList.value = data || []
}
const unlink = async (coach) => {
  await http.delete(`/admin/venues/${assocVenue.value.id}/coaches/${coach.id}`)
  ElMessage.success('已移除')
  const { data } = await http.get(`/venues/${assocVenue.value.id}/coaches`)
  assocList.value = data || []
}
</script>
