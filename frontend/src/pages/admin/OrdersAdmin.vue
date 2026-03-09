<template>
  <div class="card" style="padding:16px">
    <div class="card-head" style="margin-bottom:12px"><b>订单发货管理</b></div>
    <div style="display:flex; gap:8px; align-items:center; margin-bottom:12px">
      <el-select v-model="status" placeholder="状态" clearable style="width:160px">
        <el-option label="全部" value="" />
        <el-option label="已创建" value="CREATED" />
        <el-option label="已支付" value="PAID" />
        <el-option label="已发货" value="SHIPPED" />
      </el-select>
      <el-input v-model.number="userId" placeholder="用户ID" style="width:160px" />
      <el-button type="primary" @click="onSearch" round>搜索</el-button>
    </div>
    <el-table :data="list" stripe>
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="userId" label="用户" width="120" />
      <el-table-column prop="amount" label="金额" width="120" />
      <el-table-column prop="status" label="状态" width="120" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" type="success" :disabled="row.status!=='PAID'" @click="ship(row)" round>发货</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination background layout="prev, pager, next" :current-page="page" :page-size="size" :total="total" @current-change="onPage" style="margin-top:12px" />
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import http from '../../services/http'
import { ElMessage } from 'element-plus'
const list = ref([])
const page = ref(1)
const size = ref(10)
const total = ref(0)
const status = ref('')
const userId = ref()
const load = async () => {
  const { data } = await http.get('/admin/orders', { params: { page: page.value, size: size.value, status: status.value || undefined, userId: userId.value || undefined } })
  list.value = data.records || data
  total.value = data.total ?? (list.value?.length||0)
}
onMounted(load)
const onPage = (p) => { page.value = p; load() }
const onSearch = () => { page.value = 1; load() }
const ship = async (row) => { await http.post(`/admin/orders/${row.id}/ship`); ElMessage.success('已发货'); await load() }
</script>
