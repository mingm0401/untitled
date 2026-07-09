<template>
  <view class="page">
    <!-- 头部 -->
    <view class="header">
      <view class="logo-area">
        <text class="logo-icon">🎓</text>
        <text class="title">社团管理系统</text>
      </view>
      <text class="subtitle">请选择身份登录</text>
      <view class="wave"></view>
    </view>

    <!-- 角色选择 -->
    <view class="role-box">
      <view class="role-item" :class="{on:role==='user'}" @click="role='user'">
        <text class="role-icon">👤</text>
        <text class="role-text">普通用户</text>
      </view>
      <view class="role-item" :class="{on:role==='club_leader'}" @click="role='club_leader'">
        <text class="role-icon">👑</text>
        <text class="role-text">社团负责人</text>
      </view>
    </view>

    <!-- 密码登录 -->
    <view class="form">
      <view class="input-group">
        <text class="input-icon">👤</text>
        <input class="inp" v-model="username" placeholder="请输入用户名" placeholder-style="color:#bbb;font-size:28rpx;" />
      </view>
      <view class="input-group">
        <text class="input-icon">🔒</text>
        <input class="inp" v-model="password" type="password" placeholder="请输入密码" placeholder-style="color:#bbb;font-size:28rpx;" />
      </view>
      <button class="btn primary" :loading="l1" @click="pwdLogin">登 录</button>
      <view class="divider"><text>其他方式</text></view>
      <button class="btn wechat" :loading="l2" @click="wxLoginHandle">
        <text class="wx-icon">💬</text> 微信一键登录
      </button>
      <view class="link" @click="goRegister">没有账号？立即注册 →</view>
    </view>

    <!-- 绑定弹窗 -->
    <view class="mask" v-if="bindShow" @click="bindShow=false"></view>
    <view class="bind" v-if="bindShow">
      <!-- 模式切换 -->
      <view class="bind-tabs">
        <view class="bind-tab" :class="{on:bindMode==='bind'}" @click="bindMode='bind'">绑定已有账号</view>
        <view class="bind-tab" :class="{on:bindMode==='reg'}" @click="bindMode='reg'">微信直接注册</view>
      </view>

      <!-- 绑定已有账号 -->
      <view v-if="bindMode==='bind'">
        <text class="bind-desc">请输入已有账号进行绑定</text>
        <input class="inp2" v-model="bUser" placeholder="已有用户名" />
        <input class="inp2" v-model="bPwd" type="password" placeholder="密码" />
        <view class="row">
          <button class="btn-cancel" @click="bindShow=false">取消</button>
          <button class="btn-confirm" :loading="l3" @click="doBind">确认绑定</button>
        </view>
      </view>

      <!-- 微信直接注册 -->
      <view v-if="bindMode==='reg'">
        <text class="bind-desc">将用您的微信直接创建新账号</text>
        <input class="inp2" v-model="bNick" placeholder="昵称（选填）" />
        <view class="row">
          <button class="btn-cancel" @click="bindShow=false">取消</button>
          <button class="btn-confirm" :loading="l4" @click="doWxRegister">立即注册</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { login, wxLogin, wxBind, wxRegister } from '@/api/index'

const role = ref('user')
const username = ref(''), password = ref(''), l1 = ref(false), l2 = ref(false), l3 = ref(false), l4 = ref(false)
const bindShow = ref(false), bindMode = ref('bind'), bUser = ref(''), bPwd = ref(''), bNick = ref(''), openid = ref('')

function loginOk(user, token) {
  uni.setStorageSync('user', user)
  uni.setStorageSync('token', token)
  uni.setStorageSync('role', role.value)
  uni.switchTab({ url: '/pages/index/index' })
}

async function pwdLogin() {
  if (!username.value || !password.value) { uni.showToast({ title: '请填写完整', icon: 'none' }); return }
  l1.value = true
  try { const r = await login(username.value, password.value, role.value); loginOk(r.data.user, r.data.token) } catch (e) {} finally { l1.value = false }
}

async function wxLoginHandle() {
  l2.value = true
  try {
    const lr = await new Promise((ok, fail) => uni.login({ provider: 'weixin', success: ok, fail }))
    const oid = lr.code
    try {
      const r = await wxLogin(oid)
      loginOk(r.data.user, r.data.token)
    } catch (e) {
      if (e.code === 1001) { openid.value = oid; bindShow.value = true }
    }
  } catch (e) { uni.showToast({ title: '微信登录失败', icon: 'none' }) }
  finally { l2.value = false }
}

async function doBind() {
  if (!bUser.value || !bPwd.value) { uni.showToast({ title: '请填写账号密码', icon: 'none' }); return }
  l3.value = true
  try { const r = await wxBind(bUser.value, bPwd.value, openid.value); uni.showToast({ title: '绑定成功' }); bindShow.value = false; loginOk(r.data.user, r.data.token) } catch (e) {} finally { l3.value = false }
}

async function doWxRegister() {
  l4.value = true
  try {
    const r = await wxRegister(openid.value, bNick.value || '')
    uni.showToast({ title: '注册成功' }); bindShow.value = false
    uni.setStorageSync('user', r.data.user)
    uni.setStorageSync('token', r.data.token)
    uni.setStorageSync('role', 'user')
    setTimeout(() => uni.switchTab({ url: '/pages/index/index' }), 800)
  } catch (e) {} finally { l4.value = false }
}

function goRegister() { uni.navigateTo({ url: '/pages/login/register' }) }
</script>

<style scoped>
.page { min-height: 100vh; background: #f0f2f5; }

/* 头部 */
.header { padding: 60rpx 40rpx 100rpx; text-align: center; background: linear-gradient(160deg, #5B8DEF 0%, #4A6CF7 40%, #6C5CE7 100%); position: relative; overflow: hidden; }
.logo-area { display: flex; align-items: center; justify-content: center; gap: 16rpx; }
.logo-icon { font-size: 56rpx; }
.title { font-size: 44rpx; font-weight: 800; color: #fff; letter-spacing: 2rpx; }
.subtitle { font-size: 26rpx; color: rgba(255,255,255,0.75); margin-top: 16rpx; display: block; }
.wave { position: absolute; bottom: -2rpx; left: 0; right: 0; height: 60rpx; background: #f0f2f5; border-radius: 50% 50% 0 0; }

/* 角色选择 */
.role-box { display: flex; margin: -40rpx 30rpx 0; gap: 16rpx; position: relative; z-index: 2; }
.role-item { flex: 1; text-align: center; padding: 28rpx 16rpx; background: #fff; border-radius: 16rpx; box-shadow: 0 4rpx 20rpx rgba(0,0,0,0.08); transition: all 0.3s; }
.role-item.on { background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; transform: translateY(-4rpx); box-shadow: 0 8rpx 25rpx rgba(74,108,247,0.35); }
.role-icon { font-size: 40rpx; display: block; }
.role-text { font-size: 24rpx; margin-top: 8rpx; display: block; }
.role-item.on .role-text { color: #fff; }

/* 表单 */
.form { margin: 24rpx 30rpx; background: #fff; border-radius: 20rpx; padding: 40rpx 30rpx; box-shadow: 0 4rpx 24rpx rgba(0,0,0,0.06); }
.input-group { display: flex; align-items: center; background: #f5f7fa; border-radius: 14rpx; padding: 0 20rpx; margin-bottom: 20rpx; border: 2rpx solid transparent; transition: border-color 0.3s; }
.input-group:focus-within { border-color: #5B8DEF; background: #fff; }
.input-icon { font-size: 32rpx; margin-right: 12rpx; }
.inp { flex: 1; height: 88rpx; font-size: 28rpx; }

/* 按钮 */
.btn { height: 90rpx; line-height: 90rpx; border-radius: 45rpx; font-size: 32rpx; font-weight: 600; border: none; }
.btn.primary { background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; box-shadow: 0 6rpx 20rpx rgba(74,108,247,0.3); }
.btn.primary:active { opacity: 0.85; }
.divider { text-align: center; margin: 28rpx 0; position: relative; }
.divider::before, .divider::after { content: ''; position: absolute; top: 50%; width: 30%; height: 1rpx; background: #e8e8e8; }
.divider::before { left: 0; }
.divider::after { right: 0; }
.divider text { font-size: 24rpx; color: #bbb; background: #fff; padding: 0 24rpx; position: relative; z-index: 1; }
.btn.wechat { background: linear-gradient(135deg, #07C160, #06AD56); color: #fff; box-shadow: 0 6rpx 20rpx rgba(7,193,96,0.3); display: flex; align-items: center; justify-content: center; gap: 12rpx; }
.wx-icon { font-size: 36rpx; }
.link { text-align: center; margin-top: 28rpx; font-size: 26rpx; color: #5B8DEF; }

/* 弹窗 */
.mask { position: fixed; inset: 0; background: rgba(0,0,0,0.55); z-index: 998; backdrop-filter: blur(4rpx); }
.bind { position: fixed; left: 40rpx; right: 40rpx; top: 22%; background: #fff; border-radius: 24rpx; padding: 44rpx 32rpx 32rpx; z-index: 999; box-shadow: 0 20rpx 60rpx rgba(0,0,0,0.2); }
.bind-tabs { display: flex; gap: 0; margin-bottom: 24rpx; border-radius: 14rpx; overflow: hidden; border: 2rpx solid #e8e8e8; }
.bind-tab { flex: 1; text-align: center; padding: 18rpx 0; font-size: 24rpx; color: #999; background: #f9fafb; transition: all 0.2s; }
.bind-tab.on { background: #5B8DEF; color: #fff; font-weight: 600; }
.bind-title { font-size: 34rpx; font-weight: 700; display: block; text-align: center; margin-bottom: 8rpx; }
.bind-desc { font-size: 24rpx; color: #999; display: block; text-align: center; margin-bottom: 28rpx; }
.inp2 { border: 2rpx solid #e8e8e8; border-radius: 14rpx; padding: 22rpx 24rpx; font-size: 28rpx; margin-bottom: 20rpx; width: 100%; box-sizing: border-box; background: #f9fafb; height: 88rpx; }
.row { display: flex; gap: 20rpx; margin-top: 8rpx; }
.btn-cancel { flex: 1; background: #f0f2f5; border-radius: 45rpx; height: 84rpx; line-height: 84rpx; font-size: 28rpx; border: none; color: #666; }
.btn-confirm { flex: 1; background: linear-gradient(135deg, #5B8DEF, #4A6CF7); color: #fff; border-radius: 45rpx; height: 84rpx; line-height: 84rpx; font-size: 28rpx; border: none; }
</style>
