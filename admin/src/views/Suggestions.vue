<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">建议管理</h3>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="userName" label="发起人" width="100" />
      <el-table-column prop="content" label="建议内容" min-width="200" show-overflow-tooltip />
      <el-table-column prop="reply" label="回复" min-width="200" show-overflow-tooltip>
        <template #default="{row}"><span v-if="row.reply">{{ row.reply }}</span><el-tag v-else size="small" type="info">未回复</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="100">
        <template #default="{row}">
          <el-button size="small" link type="primary" @click="reply(row)">回复</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-dialog v-model="show" title="回复建议" width="500">
      <div style="margin-bottom:12px;color:#999">{{ cur.content }}</div>
      <el-input v-model="replyText" type="textarea" :rows="3" placeholder="输入回复内容" />
      <template #footer><el-button @click="show=false">取消</el-button><el-button type="primary" @click="doReply">回复</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getSuggestionList, replySuggestion } from '@/api/all'
import { ElMessage } from 'element-plus'
const list = ref([]), loading = ref(false), show = ref(false), cur = ref({}), replyText = ref('')
onMounted(load)
async function load() { loading.value=true; try { list.value=(await getSuggestionList()).data } finally { loading.value=false } }
function reply(row) { cur.value=row; replyText.value=row.reply||''; show.value=true }
async function doReply() { await replySuggestion(cur.value.id, replyText.value); ElMessage.success('已回复'); show.value=false; load() }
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
