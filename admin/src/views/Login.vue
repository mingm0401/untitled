<template>
  <div class="login-page">
    <!-- 背景层：全屏图片 + 遮罩 -->
    <div class="bg-image"></div>
    <div class="mask"></div>

    <!-- 文字层：绝对定位，居中，不参与 flex 布局 -->
    <div class="text-box">
      <h1>校园社团管理平台</h1>
    </div>

    <!-- 卡片层 -->
    <div class="center-layout">
      <div class="form-card">
        <div class="tabs">
          <span class="tab" :class="{ on: mode === 'login' }" @click="mode = 'login'">登 录</span>
          <span class="divider">|</span>
          <span class="tab" :class="{ on: mode === 'register' }" @click="mode = 'register'">注 册</span>
        </div>

        <el-form v-if="mode === 'login'" ref="loginF" :model="loginForm" :rules="loginRules" size="large">
          <el-form-item prop="username">
            <el-input v-model="loginForm.username" placeholder="用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="loginForm.password" type="password" placeholder="密码"
              :prefix-icon="Lock" show-password @keyup.enter="doLogin" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="loginLoading" class="btn" @click="doLogin">登 录</el-button>
          </el-form-item>
        </el-form>

        <el-form v-if="mode === 'register'" ref="regF" :model="regForm" :rules="regRules" size="large">
          <el-form-item prop="username">
            <el-input v-model="regForm.username" placeholder="用户名" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="nickname">
            <el-input v-model="regForm.nickname" placeholder="昵称" :prefix-icon="Edit" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="regForm.password" type="password" placeholder="密码"
              :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item prop="rePassword">
            <el-input v-model="regForm.rePassword" type="password" placeholder="确认密码"
              :prefix-icon="Lock" show-password />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="regLoading" class="btn" @click="doRegister">注 册</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Edit } from '@element-plus/icons-vue'
import { login as loginApi } from '@/api/all'
import api from '@/api/index'

const router = useRouter()
const mode = ref('login')

const loginF = ref(null)
const loginLoading = ref(false)
const loginForm = reactive({ username: '', password: '' })
const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function doLogin() {
  const v = await loginF.value.validate().catch(() => false)
  if (!v) return
  loginLoading.value = true
  try {
    const res = await loginApi(loginForm.username, loginForm.password)
    const { user, token } = res.data
    localStorage.setItem('token', token)
    localStorage.setItem('adminUser', JSON.stringify(user))
    ElMessage.success('登录成功')
    router.push('/')
  } catch (e) {} finally { loginLoading.value = false }
}

const regF = ref(null)
const regLoading = ref(false)
const regForm = reactive({ username: '', nickname: '', password: '', rePassword: '' })
const validateRePass = (rule, value, callback) => {
  if (value !== regForm.password) callback(new Error('两次密码不一致'))
  else callback()
}
const regRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  rePassword: [{ required: true, message: '请确认密码', trigger: 'blur' }, { validator: validateRePass, trigger: 'blur' }],
}

async function doRegister() {
  const v = await regF.value.validate().catch(() => false)
  if (!v) return
  regLoading.value = true
  try {
    const res = await api.post('/user/register', {
      username: regForm.username,
      nickname: regForm.nickname,
      password: regForm.password,
    })
    const { user, token } = res.data
    localStorage.setItem('token', token)
    localStorage.setItem('adminUser', JSON.stringify(user))
    ElMessage.success('注册成功')
    router.push('/')
  } catch (e) {} finally { regLoading.value = false }
}
</script>

<style scoped>
* { margin: 0; padding: 0; box-sizing: border-box; }

.login-page {
  height: 100vh;
  background: #000;
  position: relative;
  overflow: hidden;
}

/* ===== 背景层 ===== */
.bg-image {
  position: absolute;
  inset: 0;
  background: url('/bg.jpg') no-repeat center/cover;
  z-index: 0;
}
.mask {
  position: absolute;
  inset: 0;
  background: #000;
  z-index: 1;
  animation: fadeIn 3s forwards;
}
@keyframes fadeIn {
  from { opacity: 0; }
  to   { opacity: 1; }
}

/* ===== 文字框：绝对定位，固定在上半区 ===== */
.text-box {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 50vh;               /* 固定占上半屏 */
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 2;
}

/* ===== 卡片层 ===== */
.center-layout {
  position: absolute;
  inset: 0;
  z-index: 3;
  display: flex;
  justify-content: center;
  align-items: center;
  pointer-events: none;
}
.text-box h1 {
  margin: 0;
  font-weight: 900;
  white-space: nowrap;
  background: url('/bg.jpg') no-repeat center/cover fixed;
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  animation: shrink 3s forwards;
}

@keyframes shrink {
  from { font-size: 300vw; color: transparent; }
  to   { font-size: 6vw;   color: transparent; }
}

/* ===== 登录卡片 ===== */
.form-card {
  width: 420px;
  background: rgba(20, 20, 30, 0.75);
  border-radius: 16px;
  padding: 32px 36px 24px;
  border: 1px solid rgba(255, 255, 255, 0.12);
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.5);
  animation: showCard 3s forwards;
  pointer-events: auto;       /* 卡片内部可交互 */
}

@keyframes showCard {
  0%, 65% { opacity: 0; }
  100%    { opacity: 1; }
}

.tabs {
  text-align: center;
  margin-bottom: 22px;
  font-size: 18px;
  color: rgba(255,255,255,0.45);
}
.tab { cursor: pointer; transition: color 0.3s; padding: 0 14px; }
.tab.on { color: #409EFF; font-weight: bold; }
.divider { color: rgba(255,255,255,0.15); }

.form-card :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.07);
  box-shadow: none;
  border: 1px solid rgba(255, 255, 255, 0.12);
}
.form-card :deep(.el-input__inner) { color: #fff; }
.form-card :deep(.el-input__inner::placeholder) { color: rgba(255,255,255,0.3); }
.form-card :deep(.el-form-item__error) { color: #F56C6C; }
.btn { width: 100%; }
</style>
