<template>
  <div class="page-card">
    <div class="card-header">
      <h3 class="card-title">用户管理</h3>
      <el-button type="primary" @click="open(null)">新增用户</el-button>
    </div>
    <el-table :data="list" v-loading="loading" class="glass-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="账号" width="120" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="nickname" label="昵称" width="100" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="role" label="角色" width="130">
        <template #default="{row}"><el-tag size="small">{{ roleMap[row.role] }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="wxOpenid" label="微信绑定" width="100">
        <template #default="{row}"><el-tag :type="row.wxOpenid?'success':'info'" size="small">{{ row.wxOpenid?'已绑定':'未绑定' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="70">
        <template #default="{row}"><el-tag :type="row.status===1?'success':'danger'" size="small">{{ row.status===1?'启用':'禁用' }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="170" />
      <el-table-column label="操作" width="140">
        <template #default="{row}">
          <el-button size="small" link type="primary" @click="open(row)">编辑</el-button>
          <el-button size="small" link type="danger" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="show" :title="form.id?'编辑用户':'新增用户'" width="520">
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" :placeholder="form.id?'留空不修改':'请输入密码'" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.name" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="显示昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="手机号码" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width:100%">
            <el-option v-for="(label,val) in roleMap" :key="val" :label="label" :value="val" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="show=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserList, addUser, updateUser, deleteUser } from '@/api/all'
import { ElMessageBox, ElMessage } from 'element-plus'
const roleMap = { user:'普通用户', club_leader:'社团负责人', venue_admin:'场地管理员', club_admin:'社团管理员', user_admin:'用户管理员', super_admin:'超级管理员' }
const list = ref([]), loading = ref(false), show = ref(false)
const emptyForm = { id:null, username:'', password:'', name:'', nickname:'', phone:'', role:'user', status:1 }
const form = reactive({ ...emptyForm })

onMounted(load)
async function load() { loading.value=true; try { list.value=(await getUserList()).data } finally { loading.value=false } }

function open(row) {
  if (row) {
    Object.assign(form, { ...row, password: '' })
  } else {
    Object.assign(form, { ...emptyForm })
  }
  show.value = true
}

async function save() {
  if (!form.username) { ElMessage.warning('请输入用户名'); return }
  if (!form.id && !form.password) { ElMessage.warning('请输入密码'); return }
  if (form.id) {
    const data = { ...form }
    if (!data.password) delete data.password // 没填密码就不传
    await updateUser(form.id, data)
    ElMessage.success('修改成功')
  } else {
    await addUser(form)
    ElMessage.success('创建成功')
  }
  show.value = false
  load()
}

async function del(id) {
  await ElMessageBox.confirm('确定删除该用户？','警告',{type:'warning'})
  await deleteUser(id); ElMessage.success('已删除'); load()
}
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
