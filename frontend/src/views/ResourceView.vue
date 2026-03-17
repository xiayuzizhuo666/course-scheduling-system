<template>
  <div class="resource-page">
    <div class="page-header">
      <div class="header-info">
        <h2>资源管理</h2>
        <p>管理教师、教室、班级、课程等基础数据</p>
      </div>
      <button class="refresh-btn" @click="reloadAll">
        <Icon icon="solar:refresh-bold-duotone" />
        刷新数据
      </button>
    </div>
    
    <div class="tabs-wrapper">
      <div class="tabs-header">
        <button 
          v-for="tab in tabs" 
          :key="tab.key"
          class="tab-btn"
          :class="{ active: activeTab === tab.key }"
          @click="activeTab = tab.key"
        >
          <Icon :icon="tab.icon" />
          {{ tab.label }}
          <span class="tab-count">{{ getTabCount(tab.key) }}</span>
        </button>
      </div>
      
      <div class="tab-content">
        <div class="toolbar">
          <div class="search-box">
            <Icon icon="solar:magnifer-bold-duotone" />
            <input type="text" placeholder="搜索..." v-model="searchQuery" />
          </div>
          <button class="add-btn" @click="openCreate">
            <Icon icon="solar:add-circle-bold-duotone" />
            新增{{ currentTabLabel }}
          </button>
        </div>
        
        <div class="data-table-wrapper">
          <table class="data-table" v-if="filteredRows.length > 0">
            <thead>
              <tr>
                <th v-for="col in currentColumns" :key="col.key">{{ col.label }}</th>
                <th class="actions-col">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(row, idx) in filteredRows" :key="row.id || idx">
                <td v-for="col in currentColumns" :key="col.key">
                  <template v-if="col.type === 'boolean'">
                    <span class="status-badge" :class="row[col.key] ? 'active' : 'inactive'">
                      {{ row[col.key] ? '是' : '否' }}
                    </span>
                  </template>
                  <template v-else>{{ row[col.key] }}</template>
                </td>
                <td class="actions-cell">
                  <button class="action-btn edit" @click="openEdit(row)">
                    <Icon icon="solar:pen-bold-duotone" />
                  </button>
                  <button class="action-btn delete" @click="removeRow(row)">
                    <Icon icon="solar:trash-bin-trash-bold-duotone" />
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
          
          <div class="empty-state" v-else>
            <Icon icon="solar:database-bold-duotone" class="empty-icon" />
            <h4>暂无数据</h4>
            <p>点击"新增"按钮添加{{ currentTabLabel }}</p>
          </div>
        </div>
      </div>
    </div>
    
    <div class="modal-overlay" v-if="dialogVisible" @click.self="dialogVisible = false">
      <div class="modal-content">
        <div class="modal-header">
          <h3>{{ editing ? '编辑' : '新增' }}{{ currentTabLabel }}</h3>
          <button class="close-btn" @click="dialogVisible = false">
            <Icon icon="solar:close-circle-bold-duotone" />
          </button>
        </div>
        
        <div class="modal-body">
          <div class="form-group" v-for="col in currentColumns" :key="col.key">
            <label>{{ col.label }}</label>
            <div class="input-wrapper">
              <input 
                v-if="col.type === 'number'"
                type="number"
                v-model.number="model[col.key]"
                :placeholder="'请输入' + col.label"
              />
              <input 
                v-else-if="col.type !== 'boolean'"
                type="text"
                v-model="model[col.key]"
                :placeholder="'请输入' + col.label"
              />
              <div v-else class="toggle-wrapper">
                <button 
                  class="toggle-btn"
                  :class="{ active: model[col.key] }"
                  @click="model[col.key] = !model[col.key]"
                >
                  <span class="toggle-slider"></span>
                </button>
                <span class="toggle-label">{{ model[col.key] ? '是' : '否' }}</span>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn secondary" @click="dialogVisible = false">取消</button>
          <button class="btn primary" @click="submit">保存</button>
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
  createClassGroup, createCourse, createRoom, createTeacher,
  deleteClassGroup, deleteCourse, deleteRoom, deleteTeacher,
  listClassGroups, listCourses, listRooms, listTeachers,
  updateClassGroup, updateCourse, updateRoom, updateTeacher,
  type ClassGroup, type Course, type Room, type Teacher
} from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

type Column = { key: string; label: string; type?: 'text' | 'number' | 'boolean' };

const store = useAppStore();
const activeTab = ref('teacher');
const searchQuery = ref('');
const dialogVisible = ref(false);
const editing = ref<Record<string, unknown> | null>(null);
const model = ref<Record<string, unknown>>({});

const tabs = [
  { key: 'teacher', label: '教师', icon: 'solar:users-group-rounded-bold-duotone' },
  { key: 'room', label: '教室', icon: 'solar:buildings-2-bold-duotone' },
  { key: 'classGroup', label: '班级', icon: 'solar:square-academic-cap-bold-duotone' },
  { key: 'course', label: '课程', icon: 'solar:book-bookmark-bold-duotone' }
];

const columns: Record<string, Column[]> = {
  teacher: [
    { key: 'name', label: '姓名' },
    { key: 'department', label: '院系' },
    { key: 'title', label: '职称' }
  ],
  room: [
    { key: 'code', label: '教室编号' },
    { key: 'campus', label: '校区' },
    { key: 'capacity', label: '容量', type: 'number' },
    { key: 'multimedia', label: '多媒体', type: 'boolean' }
  ],
  classGroup: [
    { key: 'name', label: '班级名称' },
    { key: 'major', label: '专业' },
    { key: 'grade', label: '年级', type: 'number' }
  ],
  course: [
    { key: 'name', label: '课程名称' },
    { key: 'weeklyHours', label: '周学时', type: 'number' },
    { key: 'studentCount', label: '人数', type: 'number' },
    { key: 'requireMultimedia', label: '多媒体', type: 'boolean' }
  ]
};

const currentColumns = computed(() => columns[activeTab.value] || []);
const currentTabLabel = computed(() => tabs.find(t => t.key === activeTab.value)?.label || '');

const currentRows = computed(() => {
  switch (activeTab.value) {
    case 'teacher': return store.teachers;
    case 'room': return store.rooms;
    case 'classGroup': return store.classGroups;
    case 'course': return store.courses;
    default: return [];
  }
});

const filteredRows = computed(() => {
  if (!searchQuery.value) return currentRows.value;
  const query = searchQuery.value.toLowerCase();
  return currentRows.value.filter((row: Record<string, unknown>) => 
    Object.values(row).some(v => 
      String(v).toLowerCase().includes(query)
    )
  );
});

const getTabCount = (key: string) => {
  switch (key) {
    case 'teacher': return store.teachers.length;
    case 'room': return store.rooms.length;
    case 'classGroup': return store.classGroups.length;
    case 'course': return store.courses.length;
    default: return 0;
  }
};

const reloadAll = async () => {
  try {
    const [t, r, c, co] = await Promise.all([
      listTeachers(), listRooms(), listClassGroups(), listCourses()
    ]);
    if (t.code === 200) store.setTeachers(t.data);
    if (r.code === 200) store.setRooms(r.data);
    if (c.code === 200) store.setClassGroups(c.data);
    if (co.code === 200) store.setCourses(co.data);
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '加载资源数据失败');
  }
};

const openCreate = () => {
  editing.value = null;
  model.value = Object.fromEntries(
    currentColumns.value.map(col => [col.key, col.type === 'boolean' ? false : col.type === 'number' ? 0 : ''])
  );
  dialogVisible.value = true;
};

const openEdit = (row: Record<string, unknown>) => {
  editing.value = row;
  model.value = { ...row };
  dialogVisible.value = true;
};

const submit = async () => {
  try {
    let res;
    if (activeTab.value === 'teacher') {
      if (editing.value) {
        const { id, ...payload } = model.value as Teacher;
        res = await updateTeacher(Number(id), payload as Omit<Teacher, 'id'>);
      } else {
        res = await createTeacher(model.value as Omit<Teacher, 'id'>);
      }
    } else if (activeTab.value === 'room') {
      if (editing.value) {
        const { id, ...payload } = model.value as Room;
        res = await updateRoom(Number(id), payload as Omit<Room, 'id'>);
      } else {
        res = await createRoom(model.value as Omit<Room, 'id'>);
      }
    } else if (activeTab.value === 'classGroup') {
      if (editing.value) {
        const { id, ...payload } = model.value as ClassGroup;
        res = await updateClassGroup(Number(id), payload as Omit<ClassGroup, 'id'>);
      } else {
        res = await createClassGroup(model.value as Omit<ClassGroup, 'id'>);
      }
    } else if (activeTab.value === 'course') {
      if (editing.value) {
        const { id, ...payload } = model.value as Course;
        res = await updateCourse(Number(id), payload as Omit<Course, 'id'>);
      } else {
        res = await createCourse(model.value as Omit<Course, 'id'>);
      }
    }
    
    if (res && res.code === 200) {
      ElMessage.success(editing.value ? '更新成功' : '创建成功');
      dialogVisible.value = false;
      await reloadAll();
    } else if (res) {
      ElMessage.error(res.message);
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '操作失败');
  }
};

const removeRow = async (row: Record<string, unknown>) => {
  try {
    await ElMessageBox.confirm('确定要删除此记录吗？', '确认删除');
    let res;
    if (activeTab.value === 'teacher') {
      res = await deleteTeacher(Number(row.id));
    } else if (activeTab.value === 'room') {
      res = await deleteRoom(Number(row.id));
    } else if (activeTab.value === 'classGroup') {
      res = await deleteClassGroup(Number(row.id));
    } else if (activeTab.value === 'course') {
      res = await deleteCourse(Number(row.id));
    }
    if (res && res.code === 200) {
      ElMessage.success('删除成功');
      await reloadAll();
    } else if (res) {
      ElMessage.error(res.message);
    }
  } catch {
    // cancelled
  }
};

onMounted(reloadAll);
</script>

<style scoped>
.resource-page {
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

.refresh-btn .iconify {
  font-size: 16px;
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
  gap: 8px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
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

.tab-count {
  padding: 2px 8px;
  background: var(--color-bg-tertiary);
  border-radius: 10px;
  font-size: 12px;
}

.tab-btn.active .tab-count {
  background: rgba(255, 107, 53, 0.15);
}

.tab-content {
  padding: 20px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: var(--color-bg-tertiary);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  width: 280px;
}

.search-box .iconify {
  font-size: 18px;
  color: var(--color-text-muted);
}

.search-box input {
  flex: 1;
  background: transparent;
  border: none;
  color: var(--color-text-primary);
  font-size: 14px;
}

.search-box input:focus {
  outline: none;
}

.search-box input::placeholder {
  color: var(--color-text-muted);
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

.add-btn .iconify {
  font-size: 18px;
}

.data-table-wrapper {
  overflow-x: auto;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 12px 16px;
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

.actions-col {
  width: 100px;
}

.actions-cell {
  display: flex;
  gap: 8px;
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
}

.action-btn.edit:hover {
  border-color: var(--color-accent-primary);
  color: var(--color-accent-primary);
}

.action-btn.delete:hover {
  border-color: var(--color-accent-quaternary);
  color: var(--color-accent-quaternary);
}

.action-btn .iconify {
  font-size: 16px;
}

.status-badge {
  padding: 4px 10px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.status-badge.active {
  background: rgba(0, 212, 170, 0.15);
  color: var(--color-accent-secondary);
}

.status-badge.inactive {
  background: var(--color-bg-tertiary);
  color: var(--color-text-muted);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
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

.toggle-label {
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

.btn.primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(255, 107, 53, 0.4);
}
</style>
