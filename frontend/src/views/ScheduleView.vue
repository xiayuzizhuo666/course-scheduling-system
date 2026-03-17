<template>
  <div class="schedule-page">
    <div class="control-bar">
      <div class="semester-selector">
        <label>
          <Icon icon="solar:calendar-minimalistic-bold-duotone" />
          当前学期
        </label>
        <div class="selector-wrapper">
          <input 
            v-model="semesterId" 
            type="text" 
            placeholder="输入学期ID，如 2026-Spring"
          />
        </div>
      </div>
      
      <div class="action-buttons">
        <button class="action-btn primary" @click="onGenerate" :disabled="generating">
          <Icon icon="solar:magic-stick-3-bold-duotone" />
          <span>{{ generating ? '排课中...' : '智能排课' }}</span>
        </button>
        <button class="action-btn" @click="onLoad">
          <Icon icon="solar:refresh-bold-duotone" />
          <span>加载课表</span>
        </button>
        <button class="action-btn" @click="onValidate">
          <Icon icon="solar:shield-check-bold-duotone" />
          <span>冲突检测</span>
        </button>
        <button class="action-btn success" @click="openExport" :disabled="!hasAssignments">
          <Icon icon="solar:file-download-bold-duotone" />
          <span>导出课表</span>
        </button>
        <button class="action-btn danger" @click="onClear">
          <Icon icon="solar:trash-bin-trash-bold-duotone" />
          <span>清空</span>
        </button>
      </div>
    </div>
    
    <div class="summary-cards" v-if="store.timetable">
      <div class="summary-card">
        <div class="summary-icon assignments">
          <Icon icon="solar:calendar-mark-bold-duotone" />
        </div>
        <div class="summary-content">
          <span class="summary-value">{{ store.timetable.summary.assignmentCount }}</span>
          <span class="summary-label">课时记录</span>
        </div>
      </div>
      
      <div class="summary-card" :class="{ warning: store.timetable.summary.conflictCount > 0 }">
        <div class="summary-icon conflicts">
          <Icon icon="solar:danger-triangle-bold-duotone" />
        </div>
        <div class="summary-content">
          <span class="summary-value">{{ store.timetable.summary.conflictCount }}</span>
          <span class="summary-label">冲突数量</span>
        </div>
      </div>
      
      <div class="summary-card">
        <div class="summary-icon time">
          <Icon icon="solar:clock-circle-bold-duotone" />
        </div>
        <div class="summary-content">
          <span class="summary-value small">{{ formatTime(store.timetable.updatedAt) }}</span>
          <span class="summary-label">最近更新</span>
        </div>
      </div>
    </div>
    
    <div class="main-content">
      <div class="table-section">
        <div class="section-header">
          <h3>
            <Icon icon="solar:list-bold-duotone" />
            课时列表
          </h3>
          <span class="count-badge" v-if="store.timetable">
            {{ store.timetable.assignments.length }} 条
          </span>
        </div>
        
        <div class="table-wrapper" v-if="store.timetable && store.timetable.assignments.length > 0">
          <table class="data-table">
            <thead>
              <tr>
                <th>ID</th>
                <th>课程</th>
                <th>教室</th>
                <th>星期</th>
                <th>节次</th>
                <th>操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in store.timetable.assignments" :key="row.assignmentId">
                <td class="id-cell">{{ row.assignmentId }}</td>
                <td class="course-cell">{{ row.courseName }}</td>
                <td class="room-cell">{{ row.roomCode }}</td>
                <td>
                  <span class="day-badge">{{ dayNames[row.dayOfWeek] || row.dayOfWeek }}</span>
                </td>
                <td>第{{ row.period }}节</td>
                <td>
                  <button class="table-action-btn" @click="openEdit(row)">
                    <Icon icon="solar:pen-bold-duotone" />
                    调整
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div class="empty-state" v-else>
          <Icon icon="solar:inbox-line-bold-duotone" class="empty-icon" />
          <h4>暂无课表数据</h4>
          <p>点击"智能排课"按钮开始自动排课</p>
        </div>
      </div>
      
      <div class="conflict-section" v-if="store.timetable && store.timetable.conflicts.length > 0">
        <div class="section-header warning">
          <h3>
            <Icon icon="solar:danger-circle-bold-duotone" />
            冲突预警
          </h3>
          <span class="count-badge danger">{{ store.timetable.conflicts.length }} 条</span>
        </div>
        
        <div class="conflict-list">
          <div 
            v-for="(conflict, idx) in store.timetable.conflicts.slice(0, 5)" 
            :key="idx"
            class="conflict-item"
          >
            <div class="conflict-type">{{ conflict.type }}</div>
            <div class="conflict-reason">{{ conflict.reason }}</div>
          </div>
          <div class="more-hint" v-if="store.timetable.conflicts.length > 5">
            还有 {{ store.timetable.conflicts.length - 5 }} 条冲突未显示
          </div>
        </div>
      </div>
    </div>
    
    <div class="edit-modal" v-if="editVisible" @click.self="editVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>
            <Icon icon="solar:pen-new-square-bold-duotone" />
            手动调整课时
          </h3>
          <button class="close-btn" @click="editVisible = false">
            <Icon icon="solar:close-circle-bold-duotone" />
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label>教室ID</label>
            <div class="input-wrapper">
              <input type="number" v-model.number="editForm.roomId" :min="1" />
            </div>
          </div>
          
          <div class="form-row">
            <div class="form-group">
              <label>星期</label>
              <div class="input-wrapper">
                <input type="number" v-model.number="editForm.dayOfWeek" :min="1" :max="7" />
              </div>
            </div>
            
            <div class="form-group">
              <label>节次</label>
              <div class="input-wrapper">
                <input type="number" v-model.number="editForm.period" :min="1" :max="12" />
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn secondary" @click="editVisible = false">取消</button>
          <button class="btn primary" @click="onSaveEdit" :disabled="saving">
            {{ saving ? '保存中...' : '保存调整' }}
          </button>
        </div>
      </div>
    </div>
    
    <div class="edit-modal" v-if="exportVisible" @click.self="exportVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>
            <Icon icon="solar:file-download-bold-duotone" />
            导出课表
          </h3>
          <button class="close-btn" @click="exportVisible = false">
            <Icon icon="solar:close-circle-bold-duotone" />
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-group">
            <label>导出维度</label>
            <div class="select-options">
              <button 
                v-for="opt in dimensionOptions" 
                :key="opt.value"
                class="option-btn"
                :class="{ active: exportForm.dimension === opt.value }"
                @click="exportForm.dimension = opt.value"
              >
                <Icon :icon="opt.icon" />
                {{ opt.label }}
              </button>
            </div>
          </div>
          
          <div class="form-group">
            <label>导出格式</label>
            <div class="format-options">
              <button 
                class="format-btn"
                :class="{ active: exportForm.format === 'excel' }"
                @click="exportForm.format = 'excel'"
              >
                <Icon icon="vscode-icons:file-type-excel" />
                <span>Excel</span>
              </button>
              <button 
                class="format-btn"
                :class="{ active: exportForm.format === 'pdf' }"
                @click="exportForm.format = 'pdf'"
              >
                <Icon icon="vscode-icons:file-type-pdf2" />
                <span>PDF</span>
              </button>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn secondary" @click="exportVisible = false">取消</button>
          <button class="btn primary" @click="onExport" :disabled="exporting">
            {{ exporting ? '导出中...' : '确认导出' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue';
import { ElMessage } from 'element-plus';
import { Icon } from '@iconify/vue';
import { 
  clearTimetable, 
  generateTimetable, 
  getTimetable, 
  updateAssignment, 
  validateTimetable, 
  exportExcel, 
  exportPdf 
} from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const semesterId = ref('2026-Spring');
const editVisible = ref(false);
const exportVisible = ref(false);
const generating = ref(false);
const exporting = ref(false);
const saving = ref(false);
const selectedAssignmentId = ref<number | null>(null);
const editForm = ref({ roomId: 1, dayOfWeek: 1, period: 1 });
const exportForm = ref({ dimension: 'ALL', format: 'excel' });

const dimensionOptions = [
  { value: 'CLASS_GROUP', label: '按班级', icon: 'solar:square-academic-cap-bold-duotone' },
  { value: 'TEACHER', label: '按教师', icon: 'solar:users-group-rounded-bold-duotone' },
  { value: 'ROOM', label: '按教室', icon: 'solar:buildings-2-bold-duotone' },
  { value: 'ALL', label: '导出全部', icon: 'solar:widget-bold-duotone' }
];

const dayNames: Record<number, string> = {
  1: '周一', 2: '周二', 3: '周三', 4: '周四', 5: '周五', 6: '周六', 7: '周日'
};

const hasAssignments = computed(() => 
  store.timetable && store.timetable.assignments.length > 0
);

const formatTime = (time: string) => {
  if (!time) return '-';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', { 
    month: '2-digit', 
    day: '2-digit', 
    hour: '2-digit', 
    minute: '2-digit' 
  });
};

const onGenerate = async () => {
  generating.value = true;
  try {
    const res = await generateTimetable(semesterId.value);
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    store.setTimetable(res.data);
    ElMessage.success('智能排课完成');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '自动排课失败');
  } finally {
    generating.value = false;
  }
};

const onLoad = async () => {
  try {
    const res = await getTimetable(semesterId.value);
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    store.setTimetable(res.data);
    ElMessage.success('课表已加载');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载课表失败');
  }
};

const onValidate = async () => {
  try {
    const res = await validateTimetable(semesterId.value);
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    ElMessage.info(`检测到 ${res.data.conflictCount} 个冲突`);
    if (store.timetable) {
      store.setTimetable({ ...store.timetable, conflicts: res.data.conflicts as never[] });
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '校验失败');
  }
};

const onClear = async () => {
  try {
    const res = await clearTimetable(semesterId.value);
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    store.setTimetable(null);
    ElMessage.success('已清空本学期课表');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '清空课表失败');
  }
};

const openEdit = (row: { assignmentId: number; roomId: number; dayOfWeek: number; period: number }) => {
  selectedAssignmentId.value = row.assignmentId;
  editForm.value = { roomId: row.roomId, dayOfWeek: row.dayOfWeek, period: row.period };
  editVisible.value = true;
};

const onSaveEdit = async () => {
  if (!selectedAssignmentId.value) return;
  saving.value = true;
  try {
    const res = await updateAssignment(
      semesterId.value,
      selectedAssignmentId.value,
      editForm.value.roomId,
      editForm.value.dayOfWeek,
      editForm.value.period
    );
    if (res.code !== 200) {
      ElMessage.error(res.message);
      return;
    }
    store.setTimetable(res.data);
    editVisible.value = false;
    ElMessage.success('调整已保存');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '保存调整失败');
  } finally {
    saving.value = false;
  }
};

const openExport = () => {
  if (!store.timetable || store.timetable.assignments.length === 0) {
    ElMessage.warning('请先生成或加载课表');
    return;
  }
  exportVisible.value = true;
};

const onExport = async () => {
  exporting.value = true;
  try {
    const blob = exportForm.value.format === 'excel'
      ? await exportExcel(semesterId.value, exportForm.value.dimension)
      : await exportPdf(semesterId.value, exportForm.value.dimension);
    
    const url = window.URL.createObjectURL(new Blob([blob as BlobPart]));
    const link = document.createElement('a');
    link.href = url;
    const ext = exportForm.value.format === 'excel' ? 'xlsx' : 'pdf';
    link.setAttribute('download', `课表_${semesterId.value}_${exportForm.value.dimension}.${ext}`);
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
    
    exportVisible.value = false;
    ElMessage.success('导出成功');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导出失败');
  } finally {
    exporting.value = false;
  }
};
</script>

<style scoped>
.schedule-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.control-bar {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
  padding: 20px 24px;
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
}

.semester-selector {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.semester-selector label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.semester-selector label .iconify {
  font-size: 16px;
  color: var(--color-accent-primary);
}

.selector-wrapper input {
  width: 280px;
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
  transition: all var(--transition-base);
}

.selector-wrapper input:focus {
  outline: none;
  border-color: var(--color-accent-primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 53, 0.1);
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all var(--transition-base);
}

.action-btn:hover:not(:disabled) {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.action-btn.primary {
  background: var(--gradient-accent);
  border: none;
  color: var(--color-bg-primary);
}

.action-btn.primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}

.action-btn.success {
  background: rgba(0, 212, 170, 0.15);
  border-color: rgba(0, 212, 170, 0.3);
  color: var(--color-accent-secondary);
}

.action-btn.success:hover:not(:disabled) {
  background: var(--color-accent-secondary);
  color: var(--color-bg-primary);
}

.action-btn.danger {
  background: rgba(238, 66, 102, 0.15);
  border-color: rgba(238, 66, 102, 0.3);
  color: var(--color-accent-quaternary);
}

.action-btn.danger:hover:not(:disabled) {
  background: var(--color-accent-quaternary);
  color: white;
}

.action-btn .iconify {
  font-size: 16px;
}

.summary-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  transition: all var(--transition-base);
}

.summary-card:hover {
  border-color: var(--color-accent-primary);
  transform: translateY(-2px);
}

.summary-card.warning {
  border-color: var(--color-accent-quaternary);
  background: rgba(238, 66, 102, 0.05);
}

.summary-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.summary-icon .iconify {
  font-size: 24px;
}

.summary-icon.assignments {
  background: rgba(255, 107, 53, 0.15);
}

.summary-icon.assignments .iconify {
  color: var(--color-accent-primary);
}

.summary-icon.conflicts {
  background: rgba(238, 66, 102, 0.15);
}

.summary-icon.conflicts .iconify {
  color: var(--color-accent-quaternary);
}

.summary-icon.time {
  background: rgba(0, 212, 170, 0.15);
}

.summary-icon.time .iconify {
  color: var(--color-accent-secondary);
}

.summary-content {
  display: flex;
  flex-direction: column;
}

.summary-value {
  font-family: var(--font-display);
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}

.summary-value.small {
  font-size: 16px;
  font-weight: 500;
}

.summary-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
}

.table-section {
  background: var(--gradient-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 24px;
  border-bottom: 1px solid var(--color-border);
}

.section-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-family: var(--font-display);
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.section-header h3 .iconify {
  font-size: 20px;
  color: var(--color-accent-primary);
}

.section-header.warning h3 .iconify {
  color: var(--color-accent-quaternary);
}

.count-badge {
  padding: 4px 12px;
  background: var(--color-bg-tertiary);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  color: var(--color-text-secondary);
}

.count-badge.danger {
  background: rgba(238, 66, 102, 0.15);
  color: var(--color-accent-quaternary);
}

.table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 14px 16px;
  text-align: left;
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-muted);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  background: var(--color-bg-tertiary);
  border-bottom: 1px solid var(--color-border);
}

.data-table td {
  padding: 14px 16px;
  font-size: 14px;
  color: var(--color-text-primary);
  border-bottom: 1px solid var(--color-border);
}

.data-table tr:hover td {
  background: var(--color-bg-tertiary);
}

.id-cell {
  font-family: var(--font-display);
  font-weight: 600;
  color: var(--color-text-muted);
}

.course-cell {
  font-weight: 500;
}

.room-cell {
  color: var(--color-text-secondary);
}

.day-badge {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(255, 107, 53, 0.15);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
  color: var(--color-accent-primary);
}

.table-action-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: transparent;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  color: var(--color-text-secondary);
  font-size: 12px;
  cursor: pointer;
  transition: all var(--transition-fast);
}

.table-action-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.table-action-btn .iconify {
  font-size: 14px;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 64px;
  color: var(--color-text-muted);
  margin-bottom: 16px;
}

.empty-state h4 {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: var(--color-text-muted);
  margin: 0;
}

.conflict-section {
  background: rgba(238, 66, 102, 0.05);
  border: 1px solid rgba(238, 66, 102, 0.2);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.conflict-list {
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.conflict-item {
  padding: 12px 16px;
  background: var(--color-bg-card);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
}

.conflict-type {
  font-size: 12px;
  font-weight: 600;
  color: var(--color-accent-quaternary);
  margin-bottom: 4px;
}

.conflict-reason {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.more-hint {
  text-align: center;
  font-size: 12px;
  color: var(--color-text-muted);
  padding: 8px;
}

.edit-modal {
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
  width: 480px;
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
  display: flex;
  align-items: center;
  gap: 10px;
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.modal-header h3 .iconify {
  font-size: 22px;
  color: var(--color-accent-primary);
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
  gap: 20px;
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

.input-wrapper input {
  width: 100%;
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-primary);
  font-size: 14px;
  transition: all var(--transition-base);
}

.input-wrapper input:focus {
  outline: none;
  border-color: var(--color-accent-primary);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.select-options {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 10px;
}

.option-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all var(--transition-base);
}

.option-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-text-primary);
}

.option-btn.active {
  border-color: var(--color-accent-primary);
  background: rgba(255, 107, 53, 0.1);
  color: var(--color-accent-primary);
}

.option-btn .iconify {
  font-size: 18px;
}

.format-options {
  display: flex;
  gap: 12px;
}

.format-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  color: var(--color-text-secondary);
  cursor: pointer;
  transition: all var(--transition-base);
}

.format-btn:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-text-primary);
}

.format-btn.active {
  border-color: var(--color-accent-primary);
  background: rgba(255, 107, 53, 0.1);
  color: var(--color-accent-primary);
}

.format-btn .iconify {
  font-size: 32px;
}

.format-btn span {
  font-size: 13px;
  font-weight: 500;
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
