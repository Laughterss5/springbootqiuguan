<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>教练管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-input v-model="q" placeholder="搜索教练姓名/等级" clearable style="width:240px" @keyup.enter.native="onSearch" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="openAdd" round>新增教练</el-button>
    </div>
    <el-table :data="coaches" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="rating" label="评分" width="120" />
      <el-table-column prop="bio" label="简介" />
      <el-table-column prop="createdAt" label="入驻时间" />
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" round>编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)" round>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
    <el-dialog v-model="show" :title="editing?'编辑教练':'新增教练'" width="560px" :append-to-body="true">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="评分"><el-input-number v-model="form.rating" :min="0" :step="1" /></el-form-item>
        <el-form-item label="头像"><el-input v-model="form.avatar" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.bio" type="textarea" /></el-form-item>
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
const coaches = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const q = ref('')
const load = async () => {
  const { data } = await http.get('/admin/coaches', { params: { page: page.value, size: size.value, q: q.value || undefined } })
  coaches.value = data.records || data
  total.value = data.total ?? coaches.value.length
}
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }
const show = ref(false)
const editing = ref(false)
const form = ref({ name:'', rating:0, avatar:'', bio:'' })
const saving = ref(false)
const openAdd = () => { editing.value=false; form.value={ name:'', rating:0, avatar:'', bio:'' }; show.value=true }
const openEdit = (row) => { editing.value=true; form.value={ id:row.id, name:row.name, rating:row.rating, avatar:row.avatar, bio:row.bio }; show.value=true }
const submit = async () => {
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/coaches/${form.value.id}`, form.value)
    else await http.post('/admin/coaches', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || '保存失败'
    ElMessage.error(msg)
  } finally { saving.value=false }
}
const remove = async (row) => { await http.delete(`/admin/coaches/${row.id}`); await load() }
</script>
