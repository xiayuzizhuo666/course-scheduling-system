<template>
  <router-view v-if="isLoginPage" />
  <div v-else class="app-shell">
    <div class="noise-overlay"></div>
    
    <aside class="sidebar">
      <div class="sidebar-header">
        <div class="brand">
          <div class="brand-icon">
            <Icon icon="solar:calendar-bold-duotone" />
          </div>
          <div class="brand-text">
            <span class="brand-name">智慧排课</span>
            <span class="brand-version">v2.0</span>
          </div>
        </div>
      </div>
      
      <nav class="nav-menu">
        <div class="nav-section">
          <span class="nav-section-title">主菜单</span>
          <router-link to="/dashboard" class="nav-item" :class="{ active: activePath === '/dashboard' }">
            <Icon icon="solar:home-smile-bold-duotone" />
            <span>工作台</span>
          </router-link>
          <router-link to="/timetable" class="nav-item" :class="{ active: activePath === '/timetable' }">
            <Icon icon="solar:calendar-mark-bold-duotone" />
            <span>排课中心</span>
          </router-link>
          <router-link to="/resources" class="nav-item" :class="{ active: activePath === '/resources' }">
            <Icon icon="solar:database-bold-duotone" />
            <span>资源管理</span>
          </router-link>
        </div>
        
        <div class="nav-section">
          <span class="nav-section-title">配置</span>
          <router-link to="/semesters" class="nav-item" :class="{ active: activePath === '/semesters' }">
            <Icon icon="solar:calendar-minimalistic-bold-duotone" />
            <span>学期管理</span>
          </router-link>
          <router-link to="/preferences" class="nav-item" :class="{ active: activePath === '/preferences' }">
            <Icon icon="solar:tuning-2-bold-duotone" />
            <span>教师偏好</span>
          </router-link>
        </div>
        
        <div class="nav-section">
          <span class="nav-section-title">消息</span>
          <router-link to="/notifications" class="nav-item" :class="{ active: activePath === '/notifications' }">
            <Icon icon="solar:bell-bold-duotone" />
            <span>通知中心</span>
            <span v-if="store.unreadCount > 0" class="badge">{{ store.unreadCount > 99 ? '99+' : store.unreadCount }}</span>
          </router-link>
        </div>
      </nav>
      
      <div class="sidebar-footer">
        <div class="user-card">
          <div class="user-avatar">
            <Icon icon="solar:user-circle-bold-duotone" />
          </div>
          <div class="user-info">
            <span class="user-name">管理员</span>
            <span class="user-role">{{ store.roles.length > 0 ? store.roles[0] : 'Admin' }}</span>
          </div>
        </div>
        <button class="logout-btn" @click="onLogout">
          <Icon icon="solar:logout-2-bold-duotone" />
          <span>退出</span>
        </button>
      </div>
    </aside>
    
    <main class="main-content">
      <header class="top-bar">
        <div class="page-title">
          <h1>{{ pageTitle }}</h1>
          <p class="page-subtitle">{{ pageSubtitle }}</p>
        </div>
        <div class="top-actions">
          <div class="quick-stats">
            <div class="quick-stat">
              <Icon icon="solar:users-group-rounded-bold-duotone" />
              <span>{{ store.dashboard.teacherCount }} 位教师</span>
            </div>
            <div class="quick-stat">
              <Icon icon="solar:buildings-2-bold-duotone" />
              <span>{{ store.dashboard.roomCount }} 间教室</span>
            </div>
          </div>
          <div class="current-time">
            <Icon icon="solar:clock-circle-bold-duotone" />
            <span>{{ currentTime }}</span>
          </div>
        </div>
      </header>
      
      <div class="content-area">
        <router-view />
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, onUnmounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Icon } from '@iconify/vue';
import { logout, getUnreadCount } from './api/scheduling';
import { useAppStore } from './store/useAppStore';

const route = useRoute();
const router = useRouter();
const store = useAppStore();

const isLoginPage = computed(() => route.path === '/login');
const activePath = computed(() => route.path);
const currentTime = ref('');

const pageTitles: Record<string, { title: string; subtitle: string }> = {
  '/dashboard': { title: '工作台', subtitle: '查看系统概览和快速操作' },
  '/timetable': { title: '排课中心', subtitle: '智能排课、手动调整、冲突检测' },
  '/resources': { title: '资源管理', subtitle: '管理教师、教室、班级、课程信息' },
  '/semesters': { title: '学期管理', subtitle: '配置学期信息和当前学期' },
  '/preferences': { title: '教师偏好', subtitle: '设置教师时间偏好和教室偏好' },
  '/notifications': { title: '通知中心', subtitle: '查看系统通知和排课提醒' }
};

const pageTitle = computed(() => pageTitles[route.path]?.title || '智慧排课');
const pageSubtitle = computed(() => pageTitles[route.path]?.subtitle || '');

const updateTime = () => {
  const now = new Date();
  currentTime.value = now.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit',
    hour12: false 
  });
};

let timeInterval: ReturnType<typeof setInterval>;

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount();
    if (res.code === 200) {
      store.setUnreadCount(res.data.count);
    }
  } catch {
    // ignore
  }
};

const onLogout = async () => {
  try {
    await logout();
  } catch (error) {
    ElMessage.warning(error instanceof Error ? error.message : '退出接口异常，已执行本地退出');
  }
  store.clearToken();
  store.setTimetable(null);
  ElMessage.success('已退出登录');
  router.push('/login');
};

onMounted(() => {
  loadUnreadCount();
  updateTime();
  timeInterval = setInterval(updateTime, 1000);
});

onUnmounted(() => {
  clearInterval(timeInterval);
});
</script>

<style scoped>
.app-shell {
  min-height: 100vh;
  display: grid;
  grid-template-columns: 260px 1fr;
  background: var(--color-bg-primary);
  position: relative;
}

.sidebar {
  background: var(--color-bg-secondary);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  position: relative;
  z-index: 100;
}

.sidebar-header {
  padding: 20px;
  border-bottom: 1px solid var(--color-border);
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
}

.brand-icon {
  width: 44px;
  height: 44px;
  background: var(--gradient-accent);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 20px rgba(255, 107, 53, 0.3);
}

.brand-icon .iconify {
  font-size: 24px;
  color: var(--color-bg-primary);
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-name {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.brand-version {
  font-size: 11px;
  color: var(--color-text-muted);
  font-weight: 500;
}

.nav-menu {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.nav-section {
  margin-bottom: 24px;
}

.nav-section-title {
  display: block;
  font-size: 11px;
  font-weight: 600;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  padding: 0 12px;
  margin-bottom: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  text-decoration: none;
  font-size: 14px;
  font-weight: 500;
  transition: all var(--transition-base);
  position: relative;
  margin-bottom: 4px;
}

.nav-item .iconify {
  font-size: 20px;
  transition: all var(--transition-base);
}

.nav-item:hover {
  background: var(--color-bg-tertiary);
  color: var(--color-text-primary);
}

.nav-item:hover .iconify {
  color: var(--color-accent-primary);
}

.nav-item.active {
  background: rgba(255, 107, 53, 0.1);
  color: var(--color-accent-primary);
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 24px;
  background: var(--color-accent-primary);
  border-radius: 0 2px 2px 0;
}

.nav-item.active .iconify {
  color: var(--color-accent-primary);
}

.badge {
  margin-left: auto;
  background: var(--color-accent-quaternary);
  color: white;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 20px;
  text-align: center;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid var(--color-border);
}

.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-md);
  margin-bottom: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar .iconify {
  font-size: 28px;
  color: var(--color-accent-primary);
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.user-role {
  font-size: 12px;
  color: var(--color-text-muted);
}

.logout-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.logout-btn:hover {
  border-color: var(--color-accent-quaternary);
  color: var(--color-accent-quaternary);
  background: rgba(238, 66, 102, 0.1);
}

.logout-btn .iconify {
  font-size: 18px;
}

.main-content {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  overflow: hidden;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 32px;
  background: var(--color-bg-secondary);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 50;
}

.page-title h1 {
  font-family: var(--font-display);
  font-size: 24px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.page-subtitle {
  font-size: 13px;
  color: var(--color-text-muted);
  margin: 4px 0 0;
}

.top-actions {
  display: flex;
  align-items: center;
  gap: 24px;
}

.quick-stats {
  display: flex;
  gap: 16px;
}

.quick-stat {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-md);
  font-size: 13px;
  color: var(--color-text-secondary);
}

.quick-stat .iconify {
  font-size: 18px;
  color: var(--color-accent-primary);
}

.current-time {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-md);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.current-time .iconify {
  font-size: 18px;
  color: var(--color-accent-secondary);
}

.content-area {
  flex: 1;
  padding: 24px 32px;
  overflow-y: auto;
}
</style>
