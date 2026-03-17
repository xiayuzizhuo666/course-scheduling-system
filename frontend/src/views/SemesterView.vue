<template>
  <div class="semester-page">
    <div class="page-header">
      <div class="header-info">
        <h2>学期管理</h2>
        <p>配置学期信息，设置当前学期</p>
      </div>
      <div class="header-actions">
        <button class="refresh-btn" @click="reload">
          <Icon icon="solar:refresh-bold-duotone" />
          刷新
        </button>
        <button class="add-btn" @click="openCreate">
          <Icon icon="solar:add-circle-bold-duotone" />
          新增学期
        </button>
      </div>
    </div>
    
    <div class="semester-grid" v-if="store.semesters.length > 0">
      <div 
        v-for="semester in store.semesters" 
        :key="semester.semesterId"
        class="semester-card"
        :class="{ current: semester.isCurrent }"
      >
        <div class="card-header">
          <div class="semester-name">{{ semester.name }}</div>
          <div class="semester-status">
            <span v-if="semester.isCurrent" class="status-badge current">当前学期</span>
            <span v-else-if="semester.isActive" class="status-badge active">已激活</span>
            <span v-else class="status-badge inactive">已禁用</span>
          </div>
        </div>
        
        <div class="card-body">
          <div class="info-row">
            <Icon icon="solar:tag-bold-duotone" />
            <span class="info-label">学期ID</span>
            <span class="info-value">{{ semester.semesterId }}</span>
          </div>
          <div class="info-row">
            <Icon icon="solar:calendar-bold-duotone" />
            <span class="info-label">起止日期</span>
            <span class="info-value">{{ semester.startDate }} ~ {{ semester.endDate }}</span>
          </div>
          <div class="info-row">
            <Icon icon="solar:calendar-minimalistic-bold-duotone" />
            <span class="info-label">教学周数</span>
            <span class="info-value">{{ semester.teachingWeeks || 18 }} 周</span>
          </div>
        </div>
        
        <div class="card-actions">
          <button class="action-btn edit" @click="openEdit(semester)">
            <Icon icon="solar:pen-bold-duotone" />
            编辑
          </button>
          <button 
            class="action-btn set-current" 
            @click="setAsCurrent(semester)"
            :disabled="semester.isCurrent"
          >
            <Icon icon="solar:star-bold-duotone" />
            设为当前
          </button>
          <button 
            class="action-btn delete" 
            @click="remove(semester)"
            :disabled="semester.isCurrent"
          >
            <Icon icon="solar:trash-bin-trash-bold-duotone" />
            删除
          </button>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-else>
      <Icon icon="solar:calendar-minimalistic-bold-duotone" class="empty-icon" />
      <h4>暂无学期数据</h4>
      <p>点击"新增学期"按钮创建学期</p>
    </div>
    
    <div class="modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editing ? '编辑学期' : '新增学期' }}</h3>
          <button class="close-btn" @click="dialogVisible = false">
            <Icon icon="solar:close-circle-bold-duotone" />
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label>学期ID</label>
            <input 
              type="text" 
              v-model="form.semesterId" 
              :disabled="!!editing"
              placeholder="如: 2024-1"
            />
          </div>
          
          <div class="form-group">
            <label>学期名称</label>
            <input type="text" v-model="form.name" placeholder="如: 2024年春季学期" />
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>开始日期</label>
              <input type="date" v-model="form.startDate" />
            </div>
            <div class="form-group">
              <label>结束日期</label>
              <input type="date" v-model="form.endDate" />
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>教学周数</label>
              <input type="number" v-model.number="form.teachingWeeks" :min="1" :max="30" />
            </div>
            <div class="form-group">
              <label>是否激活</label>
              <div class="toggle-wrapper">
                <button 
                  class="toggle-btn"
                  :class="{ active: form.isActive }"
                  @click="form.isActive = !form.isActive"
                >
                  <span class="toggle-slider"></span>
                </button>
                <span>{{ form.isActive ? '已激活' : '未激活' }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn secondary" @click="dialogVisible = false">取消</button>
          <button class="btn primary" @click="submit" :disabled="submitting">
            {{ submitting ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Icon } from '@iconify/vue';
import {
  listSemesters, createSemester, updateSemester,
  setCurrentSemester, deleteSemester, type Semester
} from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const editing = ref<Semester | null>(null);
const form = ref({
  semesterId: '',
  name: '',
  startDate: '',
  endDate: '',
  teachingWeeks: 18,
  isActive: true
});

const reload = async () => {
  loading.value = true;
  try {
    const res = await listSemesters();
    if (res.code === 200) {
      store.setSemesters(res.data);
    } else {
      ElMessage.error(res.message);
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载学期数据失败');
  } finally {
    loading.value = false;
  }
};

const openCreate = () => {
  editing.value = null;
  form.value = {
    semesterId: '', name: '', startDate: '', endDate: '',
    teachingWeeks: 18, isActive: true
  };
  dialogVisible.value = true;
};

const openEdit = (row: Semester) => {
  editing.value = row;
  form.value = {
    semesterId: row.semesterId,
    name: row.name,
    startDate: row.startDate,
    endDate: row.endDate,
    teachingWeeks: row.teachingWeeks || 18,
    isActive: row.isActive
  };
  dialogVisible.value = true;
};

const submit = async () => {
  if (!form.value.semesterId || !form.value.name || !form.value.startDate || !form.value.endDate) {
    ElMessage.warning('请填写必填项');
    return;
  }
  submitting.value = true;
  try {
    if (editing.value) {
      const res = await updateSemester(editing.value.semesterId, {
        name: form.value.name,
        startDate: form.value.startDate,
        endDate: form.value.endDate,
        teachingWeeks: form.value.teachingWeeks,
        isActive: form.value.isActive
      });
      if (res.code === 200) {
        ElMessage.success('学期已更新');
        dialogVisible.value = false;
        await reload();
      } else {
        ElMessage.error(res.message);
      }
    } else {
      const res = await createSemester(form.value);
      if (res.code === 200) {
        ElMessage.success('学期已创建');
        dialogVisible.value = false;
        await reload();
      } else {
        ElMessage.error(res.message);
      }
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存失败');
  } finally {
    submitting.value = false;
  }
};

const setAsCurrent = async (row: Semester) => {
  try {
    await ElMessageBox.confirm(`确定要将"${row.name}"设为当前学期吗？`, '确认操作');
    const res = await setCurrentSemester(row.semesterId);
    if (res.code === 200) {
      ElMessage.success('已设为当前学期');
      await reload();
    } else {
      ElMessage.error(res.message);
    }
  } catch {
    // cancelled
  }
};

const remove = async (row: Semester) => {
  try {
    await ElMessageBox.confirm(`确定要删除学期"${row.name}"吗？此操作不可恢复。`, '确认删除');
    const res = await deleteSemester(row.semesterId);
    if (res.code === 200) {
      ElMessage.success('学期已删除');
      await reload();
    } else {
      ElMessage.error(res.message);
    }
  } catch {
    // cancelled
  }
};

onMounted(reload);
</script>

<style scoped>
.semester-page {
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

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-base);
}

.refresh-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: var(--gradient-accent);
  border: none;
  border-radius: var(--radius-md);
  color: var(--color-bg-primary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.semester-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.semester-card {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: all var(--transition-base);
}

.semester-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-4px);
}

.semester-card.current {
  border-color: var(--color-accent-secondary);
  box-shadow: 0 0 30px rgba(0, 212, 170, 0.15);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid var(--color-border);
  background: var(--color-bg-tertiary);
}

.semester-name {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.status-badge {
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.status-badge.current {
  background: rgba(0, 212, 170, 0.15);
  color: var(--color-accent-secondary);
}

.status-badge.active {
  background: rgba(255, 107, 53, 0.15);
  color: var(--color-accent-primary);
}

.status-badge.inactive {
  background: var(--color-bg-secondary);
  color: var(--color-text-muted);
}

.card-body {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.info-row .iconify {
  font-size: 18px;
  color: var(--color-accent-primary);
}

.info-label {
  font-size: 13px;
  color: var(--color-text-muted);
  min-width: 70px;
}

.info-value {
  font-size: 14px;
  color: var(--color-text-primary);
}

.card-actions {
  display: flex;
  gap: 8px;
  padding: 16px 20px;
  border-top: 1px solid var(--color-border);
}

.action-btn {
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

.action-btn:hover:not(:disabled) {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.action-btn.set-current:hover:not(:disabled) {
  border-color: var(--color-accent-secondary);
  color: var(--color-accent-secondary);
}

.action-btn.delete:hover:not(:disabled) {
  border-color: var(--color-accent-quaternary);
  color: var(--color-accent-quaternary);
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

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  width: 520px;
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid var(--color-border);
}

.modal-header h3 {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--color-text-muted);
  transition: color var(--transition-fast);
}

.close-btn:hover {
  color: var(--color-text-primary);
}

.close-btn .iconify {
  font-size: 24px;
}

.modal-body {
  padding: 24px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.form-group input {
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
  transition: all var(--transition-base);
}

.form-group input:focus {
  outline: none;
  border-color: var(--color-accent-primary);
}

.form-group input:disabled {
  opacity: 0.6;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.toggle-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
}

.toggle-btn {
  width: 48px;
  height: 26px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: 13px;
  position: relative;
  cursor: pointer;
  transition: all var(--transition-base);
}

.toggle-btn.active {
  background: var(--color-accent-primary);
  border-color: var(--color-accent-primary);
}

.toggle-slider {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 20px;
  height: 20px;
  background: var(--color-text-primary);
  border-radius: 50%;
  transition: all var(--transition-base);
}

.toggle-btn.active .toggle-slider {
  left: 24px;
  background: var(--color-bg-primary);
}

.toggle-wrapper span {
  font-size: 14px;
  color: var(--color-text-secondary);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--color-border);
}

.btn {
  padding: 12px 24px;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.btn.secondary {
  background: transparent;
  border: 1px solid var(--color-border);
  color: var(--color-text-secondary);
}

.btn.secondary:hover {
  border-color: var(--color-text-primary);
  color: var(--color-text-primary);
}

.btn.primary {
  background: var(--gradient-accent);
  border: none;
  color: var(--color-bg-primary);
}

.btn.primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
