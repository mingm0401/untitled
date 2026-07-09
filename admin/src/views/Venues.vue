<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">场地管理</h3>
      <el-button type="primary" @click="open(null)">新增场地</el-button>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="名称" width="140" />
      <el-table-column prop="location" label="位置" width="160" />
      <el-table-column prop="capacity" label="容纳人数" width="90" />
      <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="70">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'可用':'不可用' }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{row}">
          <el-button size="small" link type="primary" @click="open(row)">编辑</el-button>
          <el-button size="small" link type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="show" :title="form.id?'编辑场地':'新增场地'" width="500">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="容纳人数"><el-input v-model.number="form.capacity" type="number" /></el-form-item>
        <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="show=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getVenueList, addVenue, updateVenue, deleteVenue } from '@/api/all'
import { ElMessageBox, ElMessage } from 'element-plus'
const list = ref([]), loading = ref(false), show = ref(false)
const form = reactive({ id:null, name:'', location:'', capacity:0, description:'' })
onMounted(load)
async function load() { loading.value=true; try { list.value=(await getVenueList()).data } finally { loading.value=false } }
function open(row) { if(row) Object.assign(form, row); else Object.assign(form, { id:null, name:'', location:'', capacity:0, description:'' }); show.value=true }
async function save() { if(form.id) await updateVenue(form.id, form); else await addVenue(form); ElMessage.success('ok'); show.value=false; load() }
async function del(id) { await ElMessageBox.confirm('确定删除？','警告',{type:'warning'}); await deleteVenue(id); ElMessage.success('已删除'); load() }
</script>

<style scoped>
.page-card {
  background: rgba(255,255,255,0.08);
  backdrop-filter: blur(16px);
  border-radius: 16px;
  padding: 24px;
  border: 1px solid rgba(255,255,255,0.08);
  box-shadow: 0 4px 24px rgba(0,0,0,0.2);
}
.card-header { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; }
.card-title { margin:0; font-size:18px; font-weight:700; color:#e8e8e8; }
.glass-table { --el-table-bg-color:transparent; --el-table-tr-bg-color:transparent; --el-table-header-bg-color:rgba(255,255,255,0.06); --el-table-border-color:rgba(255,255,255,0.08); --el-table-text-color:#d0d0d0; --el-table-header-text-color:#c0c0c0; --el-table-row-hover-bg-color:rgba(255,255,255,0.05); }
</style>
