<template>
  <div class="page">
    <h2>修改个人信息</h2>
    <el-card style="max-width:600px">
      <!-- 头像 -->
      <div class="avatar-section">
        <el-avatar :size="100" :src="avatarUrl">
          <el-icon :size="40"><UserFilled /></el-icon>
        </el-avatar>
        <div class="avatar-actions">
          <el-button size="small" @click="uploadRef.click()">选择图片</el-button>
          <input ref="uploadRef" type="file" accept="image/*" hidden @change="handleUpload" />
          <span class="tip" v-if="form.avatar">已上传</span>
        </div>
      </div>

      <el-form :model="form" label-width="80px" style="margin-top:20px">
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="saveInfo">保存信息</el-button>
        </el-form-item>
      </el-form>

      <el-divider />
      <h4>修改密码</h4>
      <el-form :model="pwdForm" label-width="80px" style="margin-top:16px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPwd" type="password" placeholder="原密码" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPwd" type="password" placeholder="新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="warning" :loading="changing" @click="changePwd">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { UserFilled } from '@element-plus/icons-vue'
import { updateUser } from '@/api/all'
import api from '@/api/index'

const user = ref(JSON.parse(localStorage.getItem('adminUser') || 'null'))
const uploadRef = ref(null)
const saving = ref(false)
const changing = ref(false)

const form = reactive({
  nickname: user.value?.nickname || '',
  phone: user.value?.phone || '',
  avatar: user.value?.avatar || '',
})

const pwdForm = reactive({ oldPwd: '', newPwd: '' })

const avatarUrl = computed(() => {
  return form.avatar ? form.avatar : ''
})

async function handleUpload(e) {
  const file = e.target.files[0]
  if (!file) return
  const fd = new FormData()
  fd.append('file', file)
  try {
    const res = await api.post('/upload/image', fd, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    form.avatar = res.data.url
    ElMessage.success('头像上传成功')
  } catch (e) {}
}

async function saveInfo() {
  if (!user.value) return
  saving.value = true
  try {
    await updateUser(user.value.id, { nickname: form.nickname, phone: form.phone, avatar: form.avatar })
    // 更新本地存储
    const u = { ...user.value, nickname: form.nickname, phone: form.phone, avatar: form.avatar }
    localStorage.setItem('adminUser', JSON.stringify(u))
    user.value = u
    ElMessage.success('保存成功')
  } catch (e) {} finally { saving.value = false }
}

async function changePwd() {
  if (!pwdForm.oldPwd || !pwdForm.newPwd) {
    ElMessage.warning('请填写密码')
    return
  }
  changing.value = true
  try {
    await api.put(`/user/${user.value.id}/password`, {
      oldPassword: pwdForm.oldPwd,
      newPassword: pwdForm.newPwd
    })
    ElMessage.success('密码修改成功')
    pwdForm.oldPwd = ''
    pwdForm.newPwd = ''
  } catch (e) {} finally { changing.value = false }
}
</script>

<style scoped>
.page { max-width: 700px; }
h2 { margin-bottom: 20px; }
.avatar-section { display: flex; align-items: center; gap: 20px; margin-bottom: 10px; }
.avatar-actions { display: flex; flex-direction: column; gap: 8px; }
.tip { font-size: 12px; color: #67C23A; }
</style>
