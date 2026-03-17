<template>
  <div class="dashboard-page">
    <div class="welcome-section">
      <div class="welcome-content">
        <div class="greeting">
          <span class="time-greeting">{{ timeGreeting }}</span>
          <h1 class="welcome-title">准备好高效排课了吗？</h1>
          <p class="welcome-desc">一键智能排课，让课表安排变得简单</p>
        </div>
        <div class="quick-actions">
          <button class="action-btn primary" @click="goTimetable">
            <Icon icon="solar:magic-stick-3-bold-duotone" />
            <span>开始排课</span>
          </button>
          <button class="action-btn secondary" @click="goResources">
            <Icon icon="solar:database-bold-duotone" />
            <span>管理资源</span>
          </button>
        </div>
      </div>
      <div class="welcome-visual">
        <div class="visual-card card-1">
          <Icon icon="solar:calendar-bold-duotone" />
          <span>智能排课</span>
        </div>
        <div class="visual-card card-2">
          <Icon icon="solar:shield-check-bold-duotone" />
          <span>冲突检测</span>
        </div>
        <div class="visual-card card-3">
          <Icon icon="solar:document-text-bold-duotone" />
          <span>一键导出</span>
        </div>
      </div>
    </div>
    
    <div class="stats-section">
      <div class="stats-header">
        <h2>数据概览</h2>
        <span class="stats-subtitle">实时统计，一目了然</span>
      </div>
      
      <div class="stats-grid">
        <div class="stat-card large">
          <div class="stat-icon teachers">
            <Icon icon="solar:users-group-rounded-bold-duotone" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedStats.teacherCount }}</span>
            <span class="stat-label">位教师</span>
          </div>
          <div class="stat-trend up">
            <Icon icon="solar:arrow-up-bold" />
            <span>活跃</span>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon rooms">
            <Icon icon="solar:buildings-2-bold-duotone" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedStats.roomCount }}</span>
            <span class="stat-label">间教室</span>
          </div>
        </div>
        
        <div class="stat-card">
          <div class="stat-icon classes">
            <Icon icon="solar:square-academic-cap-bold-duotone" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedStats.classGroupCount }}</span>
            <span class="stat-label">个班级</span>
          </div>
        </div>
        
        <div class="stat-card wide">
          <div class="stat-icon courses">
            <Icon icon="solar:book-bookmark-bold-duotone" />
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ animatedStats.courseCount }}</span>
            <span class="stat-label">门课程</span>
          </div>
          <div class="stat-progress">
            <div class="progress-bar" :style="{ width: courseProgress + '%' }"></div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="features-section">
      <div class="feature-card">
        <div class="feature-header">
          <div class="feature-icon">
            <Icon icon="solar:cpu-bolt-bold-duotone" />
          </div>
          <h3>智能算法</h3>
        </div>
        <p>基于约束满足的智能排课引擎，自动避开时间冲突，优化资源分配</p>
        <div class="feature-tags">
          <span class="tag">遗传算法</span>
          <span class="tag">冲突检测</span>
        </div>
      </div>
      
      <div class="feature-card">
        <div class="feature-header">
          <div class="feature-icon">
            <Icon icon="solar:pen-new-square-bold-duotone" />
          </div>
          <h3>手动调整</h3>
        </div>
        <p>灵活的手动调整功能，支持拖拽修改，实时预览冲突提示</p>
        <div class="feature-tags">
          <span class="tag">可视化</span>
          <span class="tag">实时校验</span>
        </div>
      </div>
      
      <div class="feature-card">
        <div class="feature-header">
          <div class="feature-icon">
            <Icon icon="solar:file-download-bold-duotone" />
          </div>
          <h3>多格式导出</h3>
        </div>
        <p>支持 Excel、PDF 多种格式导出，按班级、教师、教室维度灵活选择</p>
        <div class="feature-tags">
          <span class="tag">Excel</span>
          <span class="tag">PDF</span>
        </div>
      </div>
    </div>
    
    <div class="tips-section">
      <div class="tip-card">
        <Icon icon="solar:lightbulb-bolt-bold-duotone" class="tip-icon" />
        <div class="tip-content">
          <h4>小贴士</h4>
          <p>设置教师偏好可以优化排课结果，让教师的时间安排更合理</p>
        </div>
        <button class="tip-action" @click="goPreferences">
          去设置
          <Icon icon="solar:arrow-right-bold" />
        </button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Icon } from '@iconify/vue';
import { fetchDashboard } from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const router = useRouter();

const animatedStats = reactive({
  teacherCount: 0,
  roomCount: 0,
  classGroupCount: 0,
  courseCount: 0
});

const timeGreeting = computed(() => {
  const hour = new Date().getHours();
  if (hour < 6) return '夜深了';
  if (hour < 12) return '早上好';
  if (hour < 14) return '中午好';
  if (hour < 18) return '下午好';
  return '晚上好';
});

const courseProgress = computed(() => {
  const total = Math.max(store.dashboard.courseCount, 1);
  const scheduled = Math.floor(total * 0.75);
  return (scheduled / total) * 100;
});

const animateValue = (target: number, key: keyof typeof animatedStats, duration = 1000) => {
  const start = animatedStats[key];
  const increment = (target - start) / (duration / 16);
  let current = start;
  
  const timer = setInterval(() => {
    current += increment;
    if ((increment > 0 && current >= target) || (increment < 0 && current <= target)) {
      animatedStats[key] = target;
      clearInterval(timer);
    } else {
      animatedStats[key] = Math.round(current);
    }
  }, 16);
};

const load = async () => {
  try {
    const res = await fetchDashboard();
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    const data = {
      teacherCount: Number(res.data.teacherCount ?? 0),
      roomCount: Number(res.data.roomCount ?? 0),
      classGroupCount: Number(res.data.classGroupCount ?? 0),
      courseCount: Number(res.data.courseCount ?? 0)
    };
    store.setDashboard(data);
    
    animateValue(data.teacherCount, 'teacherCount');
    animateValue(data.roomCount, 'roomCount');
    animateValue(data.classGroupCount, 'classGroupCount');
    animateValue(data.courseCount, 'courseCount');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载仪表盘数据失败');
  }
};

const goTimetable = () => router.push('/timetable');
const goResources = () => router.push('/resources');
const goPreferences = () => router.push('/preferences');

onMounted(load);
</script>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 32px;
}

.welcome-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  padding: 40px;
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-xl);
  position: relative;
  overflow: hidden;
}

.welcome-section::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(255, 107, 53, 0.1) 0%, transparent 70%);
  pointer-events: none;
}

.welcome-content {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 24px;
  z-index: 1;
}

.greeting {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.time-greeting {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-accent-primary);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.welcome-title {
  font-family: var(--font-display);
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.2;
}

.welcome-desc {
  font-size: 16px;
  color: var(--color-text-secondary);
  margin: 0;
}

.quick-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 24px;
  border-radius: var(--radius-md);
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all var(--transition-base);
  border: none;
}

.action-btn.primary {
  background: var(--gradient-accent);
  color: var(--color-bg-primary);
}

.action-btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.action-btn.secondary {
  background: var(--color-bg-tertiary);
  color: var(--color-text-primary);
  border: 1px solid var(--color-border);
}

.action-btn.secondary:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.action-btn .iconify {
  font-size: 18px;
}

.welcome-visual {
  display: grid;
  grid-template-columns: 1fr 1fr;
  grid-template-rows: 1fr 1fr;
  gap: 16px;
  position: relative;
}

.visual-card {
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  transition: all var(--transition-base);
}

.visual-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-4px);
}

.visual-card .iconify {
  font-size: 32px;
  color: var(--color-accent-primary);
}

.visual-card span {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.card-1 {
  grid-row: span 2;
}

.card-1 .iconify {
  font-size: 48px;
  background: var(--gradient-accent);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stats-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.stats-header h2 {
  font-family: var(--font-display);
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.stats-subtitle {
  font-size: 13px;
  color: var(--color-text-muted);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-template-rows: auto auto;
  gap: 16px;
}

.stat-card {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: relative;
  overflow: hidden;
  transition: all var(--transition-base);
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: var(--gradient-accent);
  opacity: 0;
  transition: opacity var(--transition-base);
}

.stat-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-4px);
  box-shadow: var(--shadow-glow);
}

.stat-card:hover::before {
  opacity: 1;
}

.stat-card.large {
  grid-row: span 2;
}

.stat-card.wide {
  grid-column: span 2;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-icon .iconify {
  font-size: 24px;
}

.stat-icon.teachers {
  background: rgba(255, 107, 53, 0.15);
}

.stat-icon.teachers .iconify {
  color: var(--color-accent-primary);
}

.stat-icon.rooms {
  background: rgba(0, 212, 170, 0.15);
}

.stat-icon.rooms .iconify {
  color: var(--color-accent-secondary);
}

.stat-icon.classes {
  background: rgba(255, 210, 63, 0.15);
}

.stat-icon.classes .iconify {
  color: var(--color-accent-tertiary);
}

.stat-icon.courses {
  background: rgba(238, 66, 102, 0.15);
}

.stat-icon.courses .iconify {
  color: var(--color-accent-quaternary);
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-family: var(--font-display);
  font-size: 36px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.stat-trend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  width: fit-content;
}

.stat-trend.up {
  background: rgba(0, 212, 170, 0.15);
  color: var(--color-accent-secondary);
}

.stat-trend .iconify {
  font-size: 14px;
}

.stat-progress {
  height: 4px;
  background: var(--color-bg-tertiary);
  border-radius: 2px;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: var(--gradient-accent);
  border-radius: 2px;
  transition: width 1s ease-out;
}

.features-section {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.feature-card {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 28px;
  transition: all var(--transition-base);
}

.feature-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-4px);
}

.feature-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.feature-icon {
  width: 48px;
  height: 48px;
  background: var(--gradient-accent);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.feature-icon .iconify {
  font-size: 24px;
  color: var(--color-bg-primary);
}

.feature-header h3 {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.feature-card p {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
  margin: 0 0 16px;
}

.feature-tags {
  display: flex;
  gap: 8px;
}

.tag {
  padding: 4px 12px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: var(--color-text-muted);
}

.tips-section {
  margin-top: 8px;
}

.tip-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px 24px;
  background: rgba(255, 210, 63, 0.08);
  border: 1px solid rgba(255, 210, 63, 0.2);
  border-radius: var(--radius-lg);
}

.tip-icon {
  font-size: 32px;
  color: var(--color-accent-tertiary);
}

.tip-content {
  flex: 1;
}

.tip-content h4 {
  font-family: var(--font-display);
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 4px;
}

.tip-content p {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0;
}

.tip-action {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: transparent;
  border: 1px solid var(--color-accent-tertiary);
  border-radius: var(--radius-md);
  color: var(--color-accent-tertiary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.tip-action:hover {
  background: var(--color-accent-tertiary);
  color: var(--color-bg-primary);
}

.tip-action .iconify {
  font-size: 14px;
}
</style>
