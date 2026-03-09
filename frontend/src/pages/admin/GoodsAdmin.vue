<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>商品管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-input v-model="q" placeholder="搜索商品" clearable style="width:240px" @keyup.enter.native="onSearch" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
      <div style="flex:1"></div>
      <el-button type="primary" @click="openAdd" round>新增商品</el-button>
    </div>
    <el-table :data="list" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="price" label="价格" width="120" />
      <el-table-column prop="stock" label="库存" width="120" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)" round>编辑</el-button>
          <el-button size="small" type="danger" @click="remove(row)" round>删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
    <el-dialog v-model="show" :title="editing?'编辑商品':'新增商品'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :step="1" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="form.stock" :min="0" :step="1" /></el-form-item>
        <el-form-item label="封面"><el-input v-model="form.cover" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" /></el-form-item>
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
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const q = ref('')
const load = async () => {
  const { data } = await http.get('/admin/goods', { params: { page: page.value, size: size.value, q: q.value || undefined } })
  list.value = data.records || data
  total.value = data.total ?? (list.value?.length||0)
}
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }
const show = ref(false)
const editing = ref(false)
const form = ref({ name:'', price:0, stock:0, cover:'', description:'' })
const saving = ref(false)
const openAdd = () => { editing.value=false; form.value={ name:'', price:0, stock:0, cover:'', description:'' }; show.value=true }
const openEdit = (row) => { editing.value=true; form.value={ id:row.id, name:row.name, price:row.price, stock:row.stock, cover:row.cover, description:row.description }; show.value=true }
const submit = async () => {
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/goods/${form.value.id}`, form.value)
    else await http.post('/admin/goods', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    const msg = e?.response?.data?.message || '保存失败'
    ElMessage.error(msg)
  } finally { saving.value=false }
}
const remove = async (row) => { await http.delete(`/admin/goods/${row.id}`); ElMessage.success('已删除'); await load() }
</script>
