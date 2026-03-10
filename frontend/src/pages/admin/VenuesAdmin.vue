<template>
  <div class="page-container">
    <!-- 顶部搜索栏 -->
    <div class="filter-container">
      <div class="filter-item">
        <span class="filter-label">快速搜索:</span>
        <el-input 
          v-model="q" 
          placeholder="请输入场馆名称或类型..." 
          clearable 
          class="filter-input" 
          @keyup.enter="onSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
      </div>
      <div class="filter-actions">
        <el-button type="primary" @click="onSearch" icon="Search">查询</el-button>
        <el-button type="success" @click="openAdd" icon="Plus" plain>新增场馆</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <div class="table-container">
      <el-table 
        :data="venues" 
        stripe 
        style="width: 100%"
        :header-cell-style="{ background: '#f5f7fa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" />
        <el-table-column prop="name" label="场馆名称" min-width="150" show-overflow-tooltip>
          <template #default="{ row }">
            <span style="font-weight: 500; color: #303133">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="120" align="center">
          <template #default="{ row }">
            <el-tag size="small" effect="plain">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="pricePerHour" label="基础价格" width="120" align="right">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.pricePerHour }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="280" fixed="right" align="center">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="primary" @click="openAssoc(row)">关联教练</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrapper">
        <el-pagination 
          background 
          layout="total, sizes, prev, pager, next, jumper" 
          :current-page="page" 
          :page-size="size" 
          :total="total" 
          @current-change="onPage" 
          @size-change="(s) => { size = s; onSearch() }"
        />
      </div>
    </div>

    <!-- 编辑/新增弹窗 -->
    <el-dialog 
      v-model="show" 
      :title="editing ? '编辑场馆' : '新增场馆'" 
      width="500px" 
      destroy-on-close
      class="custom-dialog"
    >
      <el-form :model="form" label-width="80px" class="form-content">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" placeholder="请输入场馆名称" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="篮球" value="篮球" />
            <el-option label="足球" value="足球" />
            <el-option label="羽毛球" value="羽毛球" />
            <el-option label="网球" value="网球" />
            <el-option label="乒乓球" value="乒乓球" />
            <el-option label="健身房" value="健身房" />
          </el-select>
        </el-form-item>
        <el-form-item label="地址" required>
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="价格" required>
          <el-input-number v-model="form.pricePerHour" :min="0" :step="10" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="封面图">
          <el-input v-model="form.cover" placeholder="请输入图片URL" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="show = false">取消</el-button>
          <el-button type="primary" @click="submit" :loading="saving">确认保存</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 关联教练弹窗 -->
    <el-dialog v-model="assocShow" title="关联教练管理" width="800px" destroy-on-close class="custom-dialog">
      <div class="assoc-container">
        <div class="assoc-panel left-panel">
          <div class="panel-header">已关联教练</div>
          <el-table :data="assocList" height="350" style="width: 100%">
            <el-table-column prop="name" label="姓名" />
            <el-table-column prop="rating" label="评分" width="80">
              <template #default="{ row }">
                <span style="color: #e6a23c; font-weight: bold">{{ row.rating }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button link type="danger" @click="unlink(row)">移除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
        
        <div class="divider">
          <el-icon><Switch /></el-icon>
        </div>

        <div class="assoc-panel right-panel">
          <div class="panel-header">
            <span>可添加教练</span>
            <el-input 
              v-model="coachQ" 
              placeholder="搜索..." 
              size="small" 
              style="width: 120px" 
              @keyup.enter="loadAllCoaches"
            >
              <template #suffix><el-icon class="cursor-pointer" @click="loadAllCoaches"><Search /></el-icon></template>
            </el-input>
          </div>
          <el-table :data="allCoaches" height="350" style="width: 100%">
            <el-table-column prop="name" label="姓名" />
            <el-table-column prop="rating" label="评分" width="80">
              <template #default="{ row }">
                <span style="color: #e6a23c; font-weight: bold">{{ row.rating }}</span>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80" align="center">
              <template #default="{ row }">
                <el-button link type="primary" @click="link(row)">添加</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import http from '../../services/http'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Switch } from '@element-plus/icons-vue'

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
  if(!form.value.name) return ElMessage.warning('请输入场馆名称')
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

const remove = (row) => {
  ElMessageBox.confirm('确定要删除该场馆吗？此操作不可恢复', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    await http.delete(`/admin/venues/${row.id}`)
    ElMessage.success('删除成功')
    await load()
  })
}

// 关联教练逻辑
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
  const { data } = await http.get('/coaches', { params: { page:1, size:100, q: coachQ.value || undefined }})
  allCoaches.value = data.records || []
}

const link = async (coach) => {
  await http.post(`/admin/venues/${assocVenue.value.id}/coaches/${coach.id}`)
  ElMessage.success('已添加')
  // 刷新左侧列表
  const { data } = await http.get(`/venues/${assocVenue.value.id}/coaches`)
  assocList.value = data || []
}

const unlink = async (coach) => {
  await http.delete(`/admin/venues/${assocVenue.value.id}/coaches/${coach.id}`)
  ElMessage.success('已移除')
  // 刷新左侧列表
  const { data } = await http.get(`/venues/${assocVenue.value.id}/coaches`)
  assocList.value = data || []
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
  padding: 16px 24px;
  border-radius: 4px;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.filter-item {
  display: flex;
  align-items: center;
}

.filter-label {
  font-size: 14px;
  color: #606266;
  margin-right: 12px;
  font-weight: 500;
}

.filter-input {
  width: 280px;
}

.table-container {
  background: #fff;
  padding: 24px;
  border-radius: 4px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.05);
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 弹窗样式 */
.assoc-container {
  display: flex;
  align-items: center;
  gap: 16px;
  height: 400px;
}

.assoc-panel {
  flex: 1;
  height: 100%;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 12px 16px;
  background-color: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
  font-weight: 600;
  color: #303133;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.divider {
  color: #909399;
  font-size: 20px;
}

.cursor-pointer {
  cursor: pointer;
}
</style>
