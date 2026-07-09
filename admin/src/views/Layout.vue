<template>
  <el-container class="layout">
    <!-- 模糊背景 -->
    <div class="bg-blur"></div>

    <!-- 侧边栏 -->
    <el-aside width="230px" class="aside">
      <div class="logo-box">
        <div class="logo-icon">🏛️</div>
        <div>
          <div class="logo-title">社团管理</div>
          <div class="logo-sub">Club Admin</div>
        </div>
      </div>

      <div class="menu-wrap">
        <div class="menu-label">主菜单</div>
        <div class="menu-list">
          <router-link to="/dashboard" class="menu-item" :class="{on:route.path==='/dashboard'}">
            <span class="mi-icon"><DataAnalysis /></span> 数据统计
          </router-link>
          <router-link v-if="can('user')" to="/users" class="menu-item" :class="{on:route.path==='/users'}">
            <span class="mi-icon"><User /></span> 用户管理
          </router-link>
          <router-link v-if="can('club')" to="/clubs" class="menu-item" :class="{on:route.path==='/clubs'}">
            <span class="mi-icon"><Flag /></span> 社团管理
          </router-link>
          <router-link v-if="can('venue')" to="/venues" class="menu-item" :class="{on:route.path==='/venues'}">
            <span class="mi-icon"><Location /></span> 场地管理
          </router-link>
          <router-link v-if="can('activity')" to="/activities" class="menu-item" :class="{on:route.path==='/activities'}">
            <span class="mi-icon"><Calendar /></span> 活动管理
          </router-link>
          <router-link v-if="can('member')" to="/members" class="menu-item" :class="{on:route.path==='/members'}">
            <span class="mi-icon"><UserFilled /></span> 成员审核
          </router-link>
          <router-link v-if="can('suggestion')" to="/suggestions" class="menu-item" :class="{on:route.path==='/suggestions'}">
            <span class="mi-icon"><ChatDotSquare /></span> 建议管理
          </router-link>
          <router-link v-if="can('venueSug')" to="/venue-suggestions" class="menu-item" :class="{on:route.path==='/venue-suggestions'}">
            <span class="mi-icon"><ChatLineSquare /></span> 场地建议
          </router-link>
          <div class="menu-label" style="margin-top:12px">系统</div>
          <router-link v-if="user?.role==='super_admin'" to="/leader-settings" class="menu-item" :class="{on:route.path==='/leader-settings'}">
            <span class="mi-icon"><Avatar /></span> 社团负责人设置
          </router-link>
        </div>
      </div>

      <div class="aside-footer">
        <div class="ver">v1.0</div>
      </div>
    </el-aside>

    <!-- 右侧 -->
    <el-container class="right">
      <el-header class="header">
        <div class="header-left">
          <span class="page-title">{{ route.meta.title }}</span>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-avatar :size="36" :src="user?.avatar">
            <el-icon :size="18"><UserFilled /></el-icon>
          </el-avatar>
          <div class="user-text">
            <div class="uname">{{ user?.nickname || user?.name }}</div>
            <div class="urole">{{ roleMap[user?.role] || user?.role }}</div>
          </div>
          <el-button circle :icon="Edit" size="small" title="修改个人信息" @click="router.push('/profile')" />
          <el-button circle :icon="SwitchButton" size="small" type="danger" title="退出" @click="logout" />
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Edit, SwitchButton, Avatar } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const user = ref(JSON.parse(localStorage.getItem('adminUser') || 'null'))
const roleMap = { super_admin: '超级管理员', user_admin: '用户管理员', club_admin: '社团管理员', venue_admin: '场地管理员' }

const permMap = {
  super_admin: ['user','club','venue','activity','member','suggestion','venueSug'],
  user_admin: ['user'],
  club_admin: ['club','activity','member','suggestion'],
  venue_admin: ['venue','venueSug'],
}
function can(key) { return user.value?.role === 'super_admin' || permMap[user.value?.role]?.includes(key) }
function logout() { localStorage.removeItem('token'); localStorage.removeItem('adminUser'); router.push('/login') }
</script>

<style scoped>
.layout { height: 100vh; position: relative; }

/* ===== 模糊背景 ===== */
.bg-blur {
  position: fixed; inset: 0; z-index: 0;
  background: url('/bg.jpg') no-repeat center/cover;
  filter: blur(10px) brightness(0.35);
  transform: scale(1.1); /* 消除模糊边缘白边 */
}

/* ===== 侧边栏 ===== */
.aside {
  background: rgba(20, 20, 40, 0.85);
  backdrop-filter: blur(8px);
  display: flex; flex-direction: column;
  overflow: hidden;
  position: relative; z-index: 1;
}
.logo-box {
  padding: 24px 20px;
  display: flex; align-items: center; gap: 12px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.logo-icon { font-size: 34px; }
.logo-title { font-size: 16px; font-weight: 700; color: #fff; }
.logo-sub { font-size: 11px; color: rgba(255,255,255,0.4); letter-spacing: 2px; }

.menu-wrap { flex: 1; overflow-y: auto; padding: 16px 12px; }
.menu-label { font-size: 11px; color: rgba(255,255,255,0.25); text-transform: uppercase; letter-spacing: 2px; padding: 0 12px 8px; }
.menu-list { display: flex; flex-direction: column; gap: 2px; }
.menu-item {
  display: flex; align-items: center; gap: 10px;
  padding: 11px 14px; border-radius: 10px;
  font-size: 14px; color: rgba(255,255,255,0.65);
  text-decoration: none; transition: all 0.2s;
  cursor: pointer;
}
.menu-item:hover { background: rgba(255,255,255,0.06); color: #fff; }
.menu-item.on {
  background: rgba(64,158,255,0.18); color: #409EFF;
  box-shadow: 0 0 12px rgba(64,158,255,0.1);
}
.mi-icon { font-size: 18px; width: 20px; text-align: center; }

.aside-footer { padding: 12px 20px; border-top: 1px solid rgba(255,255,255,0.06); }
.ver { font-size: 11px; color: rgba(255,255,255,0.2); }

/* ===== 头部 ===== */
.right { background: transparent; position: relative; z-index: 1; }
.header {
  background: rgba(255,255,255,0.75);
  backdrop-filter: blur(12px);
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 28px; height: 64px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.06);
  z-index: 1;
}
.header-left .page-title { font-size: 18px; font-weight: 600; color: #1a1a2e; }
.header-left .el-breadcrumb { margin-top: 2px; }

.header-right { display: flex; align-items: center; gap: 10px; }
.user-text { line-height: 1.3; }
.uname { font-size: 13px; font-weight: 600; color: #333; }
.urole { font-size: 11px; color: #999; }

/* ===== 内容区 ===== */
.main { padding: 24px 28px; overflow-y: auto; position: relative; z-index: 1; }
</style>
