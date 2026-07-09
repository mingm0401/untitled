<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">活动管理</h3>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="clubName" label="社团" width="100" />
      <el-table-column prop="name" label="活动名称" width="140" />
      <el-table-column prop="venueName" label="场地" width="120" />
      <el-table-column prop="startTime" label="开始时间" width="170" />
      <el-table-column prop="endTime" label="结束时间" width="170" />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{row}"><el-tag :type="row.status===1?'success':row.status===2?'danger':'warning'" size="small">{{ ['待审核','已通过','已拒绝'][row.status] }}</el-tag></template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{row}">
          <template v-if="row.status===0">
            <el-button size="small" link type="success" @click="audit(row.id,1)">通过</el-button>
            <el-button size="small" link type="danger" @click="audit(row.id,2)">拒绝</el-button>
          </template>
          <el-button size="small" link type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getActivityList, auditActivity, deleteActivity } from '@/api/all'
import { ElMessageBox, ElMessage } from 'element-plus'
const list = ref([]), loading = ref(false)
onMounted(load)
async function load() { loading.value=true; try { list.value=(await getActivityList()).data } finally { loading.value=false } }
async function audit(id, status) { await auditActivity(id, status); ElMessage.success(status===1?'已通过':'已拒绝'); load() }
async function del(id) { await ElMessageBox.confirm('确定删除？','警告',{type:'warning'}); await deleteActivity(id); ElMessage.success('已删除'); load() }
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
