<template>
  <div class="notification-page">
    <div class="page-header">
      <div class="header-info">
        <h2>通知中心</h2>
        <p>查看系统通知和排课提醒</p>
      </div>
      <div class="header-actions">
        <button class="mark-all-btn" @click="markAllRead" :disabled="store.unreadCount === 0">
          <Icon icon="solar:check-read-bold-duotone" />
          全部已读
        </button>
        <button class="refresh-btn" @click="reload">
          <Icon icon="solar:refresh-bold-duotone" />
          刷新
        </button>
      </div>
    </div>
    
    <div class="tabs-wrapper">
      <div class="tabs-header">
        <button 
          class="tab-btn"
          :class="{ active: activeTab === 'all' }"
          @click="activeTab = 'all'"
        >
          <Icon icon="solar:inbox-bold-duotone" />
          全部通知
        </button>
        <button 
          class="tab-btn"
          :class="{ active: activeTab === 'unread' }"
          @click="activeTab = 'unread'"
        >
          <Icon icon="solar:bell-bold-duotone" />
          未读通知
          <span class="unread-badge" v-if="store.unreadCount > 0">
            {{ store.unreadCount > 99 ? '99+' : store.unreadCount }}
          </span>
        </button>
      </div>
    </div>
    
    <div class="notification-list" v-if="displayNotifications.length > 0">
      <div 
        v-for="item in displayNotifications" 
        :key="item.id"
        class="notification-card"
        :class="{ unread: !item.isRead }"
        @click="handleClick(item)"
      >
        <div class="notification-icon" :class="getTypeClass(item.type)">
          <Icon :icon="getTypeIcon(item.type)" />
        </div>
        
        <div class="notification-content">
          <div class="notification-header">
            <span class="notification-type">{{ getTypeLabel(item.type) }}</span>
            <span class="notification-time">{{ formatTime(item.createdAt) }}</span>
          </div>
          <h4 class="notification-title">{{ item.title }}</h4>
          <p class="notification-text">{{ item.content }}</p>
        </div>
        
        <div class="notification-actions" v-if="!item.isRead">
          <button class="read-btn" @click.stop="markRead(item)">
            <Icon icon="solar:check-circle-bold-duotone" />
            标记已读
          </button>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-else>
      <Icon icon="solar:bell-off-bold-duotone" class="empty-icon" />
      <h4>暂无通知</h4>
      <p>{{ activeTab === 'unread' ? '没有未读通知' : '还没有收到任何通知' }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { Icon } from '@iconify/vue';
import {
  listNotifications, listUnreadNotifications,
  getUnreadCount, markNotificationRead, markAllNotificationsRead,
  type Notification
} from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const loading = ref(false);
const activeTab = ref('all');

const displayNotifications = computed(() => {
  if (activeTab.value === 'unread') {
    return store.notifications.filter(n => !n.isRead);
  }
  return store.notifications;
});

const getTypeClass = (type: string) => {
  switch (type) {
    case 'SCHEDULE_COMPLETE': return 'success';
    case 'SCHEDULE_CONFLICT': return 'danger';
    case 'SCHEDULE_CHANGE': return 'warning';
    case 'SYSTEM': return 'info';
    default: return '';
  }
};

const getTypeIcon = (type: string) => {
  switch (type) {
    case 'SCHEDULE_COMPLETE': return 'solar:check-circle-bold-duotone';
    case 'SCHEDULE_CONFLICT': return 'solar:danger-triangle-bold-duotone';
    case 'SCHEDULE_CHANGE': return 'solar:refresh-circle-bold-duotone';
    case 'SYSTEM': return 'solar:settings-bold-duotone';
    default: return 'solar:bell-bold-duotone';
  }
};

const getTypeLabel = (type: string) => {
  switch (type) {
    case 'SCHEDULE_COMPLETE': return '排课完成';
    case 'SCHEDULE_CONFLICT': return '冲突预警';
    case 'SCHEDULE_CHANGE': return '课表变更';
    case 'SYSTEM': return '系统通知';
    default: return '通知';
  }
};

const formatTime = (time: string) => {
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  
  if (minutes < 1) return '刚刚';
  if (minutes < 60) return `${minutes}分钟前`;
  if (hours < 24) return `${hours}小时前`;
  if (days < 7) return `${days}天前`;
  return date.toLocaleDateString();
};

const reload = async () => {
  loading.value = true;
  try {
    const [listRes, countRes] = await Promise.all([
      activeTab.value === 'unread' ? listUnreadNotifications() : listNotifications(),
      getUnreadCount()
    ]);
    if (listRes.code === 200) {
      store.setNotifications(listRes.data);
    }
    if (countRes.code === 200) {
      store.setUnreadCount(countRes.data.count);
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载通知失败');
  } finally {
    loading.value = false;
  }
};

const handleClick = async (item: Notification) => {
  if (!item.isRead) {
    await markRead(item);
  }
};

const markRead = async (item: Notification) => {
  try {
    const res = await markNotificationRead(item.id);
    if (res.code === 200) {
      item.isRead = true;
      item.readAt = new Date().toISOString();
      store.setUnreadCount(Math.max(0, store.unreadCount - 1));
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败');
  }
};

const markAllRead = async () => {
  try {
    const res = await markAllNotificationsRead();
    if (res.code === 200) {
      store.notifications.forEach(n => {
        n.isRead = true;
        n.readAt = new Date().toISOString();
      });
      store.setUnreadCount(0);
      ElMessage.success('已全部标记为已读');
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败');
  }
};

onMounted(reload);
</script>

<style scoped>
.notification-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-info h2 {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.header-info p {
  font-size: 13px;
  color: var(--color-text-muted);
  margin: 4px 0 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.refresh-btn, .mark-all-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: var(--radius-md);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-base);
}

.refresh-btn {
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.refresh-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.mark-all-btn {
  background: rgba(0, 212, 170, 0.15);
  border: 1px solid rgba(0, 212, 170, 0.3);
  color: var(--color-accent-secondary);
}

.mark-all-btn:hover:not(:disabled) {
  background: var(--color-accent-secondary);
  color: var(--color-bg-primary);
}

.mark-all-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.tabs-wrapper {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.tabs-header {
  display: flex;
  border-bottom: 1px solid var(--color-border);
  padding: 0 16px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 24px;
  background: transparent;
  border: none;
  color: var(--color-text-secondary);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  position: relative;
  transition: all var(--transition-base);
}

.tab-btn:hover {
  color: var(--color-text-primary);
}

.tab-btn.active {
  color: var(--color-accent-primary);
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: var(--color-accent-primary);
}

.tab-btn .iconify {
  font-size: 18px;
}

.unread-badge {
  padding: 2px 8px;
  background: var(--color-accent-quaternary);
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
  color: white;
}

.notification-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px;
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-base);
}

.notification-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateX(4px);
}

.notification-card.unread {
  background: rgba(255, 107, 53, 0.05);
  border-left: 3px solid var(--color-accent-primary);
}

.notification-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.notification-icon .iconify {
  font-size: 24px;
}

.notification-icon.success {
  background: rgba(0, 212, 170, 0.15);
}

.notification-icon.success .iconify {
  color: var(--color-accent-secondary);
}

.notification-icon.danger {
  background: rgba(238, 66, 102, 0.15);
}

.notification-icon.danger .iconify {
  color: var(--color-accent-quaternary);
}

.notification-icon.warning {
  background: rgba(255, 210, 63, 0.15);
}

.notification-icon.warning .iconify {
  color: var(--color-accent-tertiary);
}

.notification-icon.info {
  background: rgba(139, 148, 158, 0.15);
}

.notification-icon.info .iconify {
  color: var(--color-text-secondary);
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.notification-type {
  padding: 2px 10px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-sm);
  font-size: 11px;
  font-weight: 500;
  color: var(--color-text-muted);
}

.notification-time {
  font-size: 12px;
  color: var(--color-text-muted);
}

.notification-title {
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 6px;
}

.notification-text {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notification-actions {
  flex-shrink: 0;
}

.read-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  color: var(--color-text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.read-btn:hover {
  border-color: var(--color-accent-secondary);
  color: var(--color-accent-secondary);
}

.read-btn .iconify {
  font-size: 16px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 80px;
  color: var(--color-text-muted);
  margin-bottom: 20px;
}

.empty-state h4 {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0;
}
</style>
