<template>
  <div class="preference-page">
    <div class="page-header">
      <div class="header-info">
        <h2>教师偏好设置</h2>
        <p>配置教师的时间偏好和教室偏好</p>
      </div>
      <div class="header-actions">
        <button class="refresh-btn" @click="reload">
          <Icon icon="solar:refresh-bold-duotone" />
          刷新
        </button>
        <button class="add-btn" @click="openCreate">
          <Icon icon="solar:add-circle-bold-duotone" />
          新增偏好
        </button>
      </div>
    </div>
    
    <div class="filter-bar">
      <div class="filter-group">
        <label>
          <Icon icon="solar:users-group-rounded-bold-duotone" />
          选择教师
        </label>
        <select v-model="selectedTeacher" @change="onTeacherChange">
          <option :value="null">全部教师</option>
          <option v-for="t in store.teachers" :key="t.id" :value="t.id">{{ t.name }}</option>
        </select>
      </div>
      <div class="filter-group">
        <label>
          <Icon icon="solar:calendar-minimalistic-bold-duotone" />
          选择学期
        </label>
        <select v-model="selectedSemester" @change="onSemesterChange">
          <option :value="null">全部学期</option>
          <option v-for="s in store.semesters" :key="s.semesterId" :value="s.semesterId">{{ s.name }}</option>
        </select>
      </div>
    </div>
    
    <div class="preference-list" v-if="filteredPreferences.length > 0">
      <div 
        v-for="pref in filteredPreferences" 
        :key="pref.id"
        class="preference-card"
      >
        <div class="pref-header">
          <div class="pref-teacher">
            <Icon icon="solar:user-rounded-bold-duotone" />
            {{ getTeacherName(pref.teacherId) }}
          </div>
          <span class="pref-type" :class="getTypeClass(pref.preferenceType)">
            {{ getTypeLabel(pref.preferenceType) }}
          </span>
        </div>
        
        <div class="pref-body">
          <div class="pref-info">
            <Icon icon="solar:calendar-bold-duotone" />
            <span>{{ pref.semesterId }}</span>
          </div>
          <div class="pref-detail" v-if="pref.preferenceType === 'PREFERRED_ROOM'">
            <Icon icon="solar:buildings-2-bold-duotone" />
            <span>{{ getRoomCode(pref.roomId) }}</span>
          </div>
          <div class="pref-detail" v-else-if="pref.dayOfWeek !== null">
            <Icon icon="solar:clock-circle-bold-duotone" />
            <span>周{{ pref.dayOfWeek }} 第{{ pref.startPeriod }}-{{ pref.endPeriod }}节</span>
          </div>
          <div class="pref-meta">
            <span class="meta-item">权重: {{ pref.weight }}</span>
            <span class="meta-item">优先级: {{ pref.priority }}</span>
          </div>
        </div>
        
        <div class="pref-actions">
          <span class="status-dot" :class="{ active: pref.isActive }"></span>
          <button class="action-btn edit" @click="openEdit(pref)">
            <Icon icon="solar:pen-bold-duotone" />
          </button>
          <button class="action-btn delete" @click="remove(pref)">
            <Icon icon="solar:trash-bin-trash-bold-duotone" />
          </button>
        </div>
      </div>
    </div>
    
    <div class="empty-state" v-else>
      <Icon icon="solar:tuning-2-bold-duotone" class="empty-icon" />
      <h4>暂无偏好设置</h4>
      <p>选择教师和学期后查看偏好，或点击新增</p>
    </div>
    
    <div class="modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editing ? '编辑偏好' : '新增偏好' }}</h3>
          <button class="close-btn" @click="dialogVisible = false">
            <Icon icon="solar:close-circle-bold-duotone" />
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-row">
            <div class="form-group">
              <label>教师</label>
              <select v-model="form.teacherId" :disabled="!!editing">
                <option :value="null">请选择</option>
                <option v-for="t in store.teachers" :key="t.id" :value="t.id">{{ t.name }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>学期</label>
              <select v-model="form.semesterId" :disabled="!!editing">
                <option value="">请选择</option>
                <option v-for="s in store.semesters" :key="s.semesterId" :value="s.semesterId">{{ s.name }}</option>
              </select>
            </div>
          </div>
          
          <div class="form-group">
            <label>偏好类型</label>
            <div class="type-options">
              <button 
                v-for="opt in typeOptions" 
                :key="opt.value"
                class="type-btn"
                :class="{ active: form.preferenceType === opt.value }"
                @click="form.preferenceType = opt.value"
              >
                <Icon :icon="opt.icon" />
                {{ opt.label }}
              </button>
            </div>
          </div>
          
          <template v-if="form.preferenceType !== 'PREFERRED_ROOM'">
            <div class="form-group">
              <label>星期</label>
              <select v-model="form.dayOfWeek">
                <option v-for="d in 5" :key="d" :value="d">周{{ d }}</option>
              </select>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>开始节次</label>
                <input type="number" v-model.number="form.startPeriod" :min="1" :max="12" />
              </div>
              <div class="form-group">
                <label>结束节次</label>
                <input type="number" v-model.number="form.endPeriod" :min="1" :max="12" />
              </div>
            </div>
          </template>
          
          <div class="form-group" v-if="form.preferenceType === 'PREFERRED_ROOM'">
            <label>偏好教室</label>
            <select v-model="form.roomId">
              <option :value="null">请选择</option>
              <option v-for="r in store.rooms" :key="r.id" :value="r.id">{{ r.code }}</option>
            </select>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>权重 (0-1)</label>
              <input type="number" v-model.number="form.weight" :min="0" :max="1" :step="0.1" />
            </div>
            <div class="form-group">
              <label>优先级 (1-10)</label>
              <input type="number" v-model.number="form.priority" :min="1" :max="10" />
            </div>
          </div>
          
          <div class="form-group">
            <label>是否启用</label>
            <div class="toggle-wrapper">
              <button 
                class="toggle-btn"
                :class="{ active: form.isActive }"
                @click="form.isActive = !form.isActive"
              >
                <span class="toggle-slider"></span>
              </button>
              <span>{{ form.isActive ? '已启用' : '已禁用' }}</span>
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
import { computed, onMounted, ref } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Icon } from '@iconify/vue';
import {
  listTeacherPreferences, listSemesterPreferences,
  createTeacherPreference, updateTeacherPreference, deleteTeacherPreference,
  listTeachers, listRooms, listSemesters, type TeacherPreference
} from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const loading = ref(false);
const submitting = ref(false);
const dialogVisible = ref(false);
const editing = ref<TeacherPreference | null>(null);
const selectedTeacher = ref<number | null>(null);
const selectedSemester = ref<string | null>(null);

const form = ref({
  teacherId: null as number | null,
  semesterId: '',
  preferenceType: 'UNAVAILABLE' as 'UNAVAILABLE' | 'PREFERRED' | 'PREFERRED_ROOM',
  dayOfWeek: null as number | null,
  startPeriod: 1,
  endPeriod: 2,
  roomId: null as number | null,
  weight: 1.0,
  priority: 1,
  isActive: true
});

const typeOptions = [
  { value: 'UNAVAILABLE', label: '不可用', icon: 'solar:close-circle-bold-duotone' },
  { value: 'PREFERRED', label: '偏好时段', icon: 'solar:star-bold-duotone' },
  { value: 'PREFERRED_ROOM', label: '偏好教室', icon: 'solar:buildings-2-bold-duotone' }
];

const filteredPreferences = computed(() => {
  let list = store.preferences;
  if (selectedTeacher.value) {
    list = list.filter(p => p.teacherId === selectedTeacher.value);
  }
  if (selectedSemester.value) {
    list = list.filter(p => p.semesterId === selectedSemester.value);
  }
  return list;
});

const getTeacherName = (id: number) => {
  const t = store.teachers.find(t => t.id === id);
  return t ? t.name : `教师${id}`;
};

const getRoomCode = (id: number | null) => {
  if (!id) return '-';
  const r = store.rooms.find(r => r.id === id);
  return r ? r.code : `教室${id}`;
};

const getTypeClass = (type: string) => {
  switch (type) {
    case 'UNAVAILABLE': return 'danger';
    case 'PREFERRED': return 'success';
    case 'PREFERRED_ROOM': return 'warning';
    default: return '';
  }
};

const getTypeLabel = (type: string) => {
  switch (type) {
    case 'UNAVAILABLE': return '不可用';
    case 'PREFERRED': return '偏好时段';
    case 'PREFERRED_ROOM': return '偏好教室';
    default: return type;
  }
};

const reload = async () => {
  loading.value = true;
  try {
    await Promise.all([loadTeachers(), loadRooms(), loadSemesters()]);
    if (selectedTeacher.value) {
      const res = await listTeacherPreferences(selectedTeacher.value, selectedSemester.value || undefined);
      if (res.code === 200) store.setPreferences(res.data);
    } else if (selectedSemester.value) {
      const res = await listSemesterPreferences(selectedSemester.value);
      if (res.code === 200) store.setPreferences(res.data);
    } else {
      store.setPreferences([]);
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载数据失败');
  } finally {
    loading.value = false;
  }
};

const loadTeachers = async () => {
  if (store.teachers.length === 0) {
    const res = await listTeachers();
    if (res.code === 200) store.setTeachers(res.data);
  }
};

const loadRooms = async () => {
  if (store.rooms.length === 0) {
    const res = await listRooms();
    if (res.code === 200) store.setRooms(res.data);
  }
};

const loadSemesters = async () => {
  if (store.semesters.length === 0) {
    const res = await listSemesters();
    if (res.code === 200) store.setSemesters(res.data);
  }
};

const onTeacherChange = () => reload();
const onSemesterChange = () => reload();

const openCreate = () => {
  editing.value = null;
  form.value = {
    teacherId: selectedTeacher.value,
    semesterId: selectedSemester.value || '',
    preferenceType: 'UNAVAILABLE',
    dayOfWeek: 1,
    startPeriod: 1,
    endPeriod: 2,
    roomId: null,
    weight: 1.0,
    priority: 1,
    isActive: true
  };
  dialogVisible.value = true;
};

const openEdit = (row: TeacherPreference) => {
  editing.value = row;
  form.value = {
    teacherId: row.teacherId,
    semesterId: row.semesterId,
    preferenceType: row.preferenceType,
    dayOfWeek: row.dayOfWeek,
    startPeriod: row.startPeriod || 1,
    endPeriod: row.endPeriod || 2,
    roomId: row.roomId,
    weight: row.weight,
    priority: row.priority,
    isActive: row.isActive
  };
  dialogVisible.value = true;
};

const submit = async () => {
  if (!form.value.teacherId || !form.value.semesterId || !form.value.preferenceType) {
    ElMessage.warning('请填写必填项');
    return;
  }
  submitting.value = true;
  try {
    const payload = {
      teacherId: form.value.teacherId,
      semesterId: form.value.semesterId,
      preferenceType: form.value.preferenceType,
      dayOfWeek: form.value.preferenceType !== 'PREFERRED_ROOM' ? form.value.dayOfWeek : null,
      startPeriod: form.value.preferenceType !== 'PREFERRED_ROOM' ? form.value.startPeriod : null,
      endPeriod: form.value.preferenceType !== 'PREFERRED_ROOM' ? form.value.endPeriod : null,
      roomId: form.value.preferenceType === 'PREFERRED_ROOM' ? form.value.roomId : null,
      weight: form.value.weight,
      priority: form.value.priority,
      isActive: form.value.isActive
    };
    
    if (editing.value) {
      const res = await updateTeacherPreference(editing.value.id, payload);
      if (res.code === 200) {
        ElMessage.success('偏好已更新');
        dialogVisible.value = false;
        await reload();
      } else {
        ElMessage.error(res.message);
      }
    } else {
      const res = await createTeacherPreference(payload);
      if (res.code === 200) {
        ElMessage.success('偏好已创建');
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

const remove = async (row: TeacherPreference) => {
  try {
    await ElMessageBox.confirm('确定要删除此偏好设置吗？', '确认删除');
    const res = await deleteTeacherPreference(row.id);
    if (res.code === 200) {
      ElMessage.success('偏好已删除');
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
.preference-page {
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

.refresh-btn, .add-btn {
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

.add-btn {
  background: var(--gradient-accent);
  border: none;
  color: var(--color-bg-primary);
  font-weight: 500;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.filter-bar {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.filter-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-group label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-muted);
}

.filter-group select {
  padding: 10px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
  min-width: 200px;
}

.preference-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
}

.preference-card {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: all var(--transition-base);
}

.preference-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-2px);
}

.pref-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pref-teacher {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.pref-teacher .iconify {
  font-size: 18px;
  color: var(--color-accent-primary);
}

.pref-type {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.pref-type.danger {
  background: rgba(238, 66, 102, 0.15);
  color: var(--color-accent-quaternary);
}

.pref-type.success {
  background: rgba(0, 212, 170, 0.15);
  color: var(--color-accent-secondary);
}

.pref-type.warning {
  background: rgba(255, 210, 63, 0.15);
  color: var(--color-accent-tertiary);
}

.pref-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pref-info, .pref-detail {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.pref-info .iconify, .pref-detail .iconify {
  font-size: 16px;
  color: var(--color-accent-primary);
}

.pref-meta {
  display: flex;
  gap: 12px;
  margin-top: 4px;
}

.meta-item {
  font-size: 12px;
  color: var(--color-text-muted);
}

.pref-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-text-muted);
}

.status-dot.active {
  background: var(--color-accent-secondary);
}

.action-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-fast);
  margin-left: auto;
}

.action-btn.edit:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.action-btn.delete:hover {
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

.form-group input, .form-group select {
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
}

.form-group input:focus, .form-group select:focus {
  outline: none;
  border-color: var(--color-accent-primary);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.type-options {
  display: flex;
  gap: 10px;
}

.type-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-base);
}

.type-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-text-primary);
}

.type-btn.active {
  border-color: var(--color-accent-primary);
  background: rgba(255, 107, 53, 0.1);
  color: var(--color-accent-primary);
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
