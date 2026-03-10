<template>
  <div class="page-container">
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">搜索课程:</span>
        <el-input 
          v-model="q" 
          placeholder="请输入课程标题或教练..." 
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
        <el-button type="default" icon="Plus" @click="openAdd">新增课程</el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table 
        v-if="!loading"
        :data="courses" 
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
        
        <el-table-column label="封面" width="100" align="center">
          <template #default="{ row }">
            <el-image 
              style="width: 80px; height: 45px; border-radius: 4px" 
              :src="row.cover" 
              fit="cover" 
              :preview-src-list="[row.cover]"
              preview-teleported
            />
          </template>
        </el-table-column>

        <el-table-column prop="title" label="课程标题" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="font-weight: 700; color: #303133">{{ row.title }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="coachName" label="授课教练" width="120" show-overflow-tooltip>
          <template #default="{ row }">
            <el-tag size="small" type="info">{{ row.coachName }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="price" label="价格" width="100" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.price }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="unlockCount" label="解锁人数" width="100" align="center">
          <template #default="{ row }">
            <span style="color: #67c23a; font-weight: bold">{{ row.unlockCount }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" icon="Edit" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" icon="Delete" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div v-else class="loading-placeholder">
        <el-skeleton :rows="5" animated />
      </div>

      <div class="pagination-wrapper" v-if="!loading">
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

    <el-dialog v-model="show" :title="editing?'编辑课程':'新增课程'" width="600px" destroy-on-close class="custom-dialog">
      <el-form :model="form" label-width="80px" class="form-content">
        <el-form-item label="标题" required><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="教练"><el-input v-model="form.coachName" /></el-form-item>
        <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" :step="1" controls-position="right" /></el-form-item>
        <el-form-item label="封面"><el-input v-model="form.cover" placeholder="图片URL" /></el-form-item>
        <el-form-item label="解锁数"><el-input-number v-model="form.unlockCount" :min="0" :step="1" controls-position="right" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.desc" type="textarea" :rows="4" /></el-form-item>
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
  if(!form.value.title) return ElMessage.warning('请输入标题')
  saving.value=true
  try {
    if (editing.value) await http.put(`/admin/courses/${form.value.id}`, form.value)
    else await http.post('/admin/courses', form.value)
    show.value=false
    ElMessage.success('保存成功')
    await load()
  } catch (e) {
    ElMessage.error('保存失败')
  } finally { saving.value=false }
}

const remove = (row) => {
  ElMessageBox.confirm('确定要删除该课程吗？', '提示', { type: 'warning' }).then(async () => {
    await http.delete(`/admin/courses/${row.id}`)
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
.loading-placeholder { padding: 20px; }
</style>
