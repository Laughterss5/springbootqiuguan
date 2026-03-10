<template>
  <div class="page-container">
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">搜索教练:</span>
        <el-input 
          v-model="q" 
          placeholder="请输入教练姓名或等级..." 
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
        <el-button type="default" icon="Plus" @click="openAdd">新增教练</el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table 
        :data="coaches" 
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
            <el-avatar :size="32" :src="row.avatar" />
          </template>
        </el-table-column>

        <el-table-column prop="name" label="姓名" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="font-weight: 700; color: #303133">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="rating" label="评分" width="100" align="center">
          <template #default="{ row }">
            <span style="color: #ff9900; font-weight: bold">★ {{ row.rating }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="bio" label="简介" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="color: #606266">{{ row.bio }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="createdAt" label="入驻时间" width="160" align="center" sortable>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #303133">{{ row.createdAt?.substring(0, 10) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Edit" @click="openEdit(row)">编辑</el-button>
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

    <el-dialog v-model="show" :title="editing?'编辑教练':'新增教练'" width="500px" destroy-on-close class="custom-dialog">
      <el-form :model="form" label-width="80px" class="form-content">
        <el-form-item label="姓名" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="评分"><el-input-number v-model="form.rating" :min="0" :max="5" :step="0.1" controls-position="right" /></el-form-item>
        <el-form-item label="头像"><el-input v-model="form.avatar" placeholder="图片URL" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.bio" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="show=false">取消</el-button>
          <el-button type="primary" @click="submit" :loading="saving">保存</el-button>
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
  if(!form.value.name) return ElMessage.warning('请输入姓名')
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/coaches/${form.value.id}`, form.value)
    else await http.post('/admin/coaches', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally { saving.value=false }
}

const remove = (row) => {
  ElMessageBox.confirm('确定要删除该教练吗？', '提示', { type: 'warning' }).then(async () => {
    await http.delete(`/admin/coaches/${row.id}`)
    ElMessage.success('删除成功')
    await load()
  })
}
</script>

<style scoped>
.page-container { padding: 24px; background-color: #f0f2f5; min-height: calc(100vh - 84px); }
.filter-container { background: #fff; padding: 20px; margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center; border-radius: 2px; }
.filter-item { display: flex; align-items: center; }
.filter-label { font-size: 14px; color: #606266; margin-right: 12px; }
.filter-input { width: 300px; }
:deep(.filter-input .el-input-group__append) { background-color: #333; border-color: #333; color: #fff; }
:deep(.filter-input .el-input-group__append:hover) { background-color: #000; }
.table-container { background: #fff; padding: 20px; border-radius: 2px; height: calc(100vh - 160px); display: flex; flex-direction: column; }
.pagination-wrapper { margin-top: auto; padding-top: 20px; display: flex; justify-content: flex-start; align-items: center; gap: 16px; }
.total-text { font-size: 14px; color: #606266; }
.filter-actions .el-button--default { border-color: #dcdfe6; color: #606266; }
.filter-actions .el-button--default:hover { color: #409eff; border-color: #c6e2ff; background-color: #ecf5ff; }
</style>
