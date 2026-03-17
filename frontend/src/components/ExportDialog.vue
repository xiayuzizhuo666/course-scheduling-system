<template>
  <div class="export-dialog">
    <el-form :model="form" label-width="100px">
      <el-form-item label="学期" required>
        <el-select v-model="form.semesterId" placeholder="选择学期" style="width: 100%">
          <el-option v-for="s in store.semesters" :key="s.semesterId" :label="s.name" :value="s.semesterId" />
        </el-select>
      </el-form-item>
      <el-form-item label="导出维度" required>
        <el-radio-group v-model="form.dimension">
          <el-radio label="CLASS_GROUP">按班级</el-radio>
          <el-radio label="TEACHER">按教师</el-radio>
          <el-radio label="ROOM">按教室</el-radio>
          <el-radio label="ALL">全部</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item v-if="form.dimension !== 'ALL'" label="选择对象">
        <el-select 
          v-model="form.entityIds" 
          multiple 
          placeholder="选择具体对象（不选则导出全部）" 
          style="width: 100%"
        >
          <el-option 
            v-for="item in entityOptions" 
            :key="item.id" 
            :label="item.name" 
            :value="item.id" 
          />
        </el-select>
      </el-form-item>
      <el-form-item label="导出格式" required>
        <el-radio-group v-model="form.format">
          <el-radio label="excel">Excel</el-radio>
          <el-radio label="pdf">PDF</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <div class="preview-section" v-if="preview">
      <el-divider>预览信息</el-divider>
      <el-descriptions :column="2" border size="small">
        <el-descriptions-item label="维度">{{ preview.dimension }}</el-descriptions-item>
        <el-descriptions-item label="对象">{{ preview.entityName }}</el-descriptions-item>
        <el-descriptions-item label="排课数量">{{ preview.assignmentCount }}</el-descriptions-item>
        <el-descriptions-item label="日期范围">{{ preview.dateRange }}</el-descriptions-item>
      </el-descriptions>
    </div>
  </div>
  <div class="dialog-footer">
    <el-button @click="handlePreview" :loading="previewing">预览</el-button>
    <el-button type="primary" @click="handleExport" :loading="exporting">导出</el-button>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { ElMessage } from 'element-plus';
import { exportExcel, exportPdf, getExportPreview, type ExportPreview } from '../api/scheduling';
import { useAppStore } from '../store/useAppStore';

const store = useAppStore();
const emit = defineEmits(['close']);

const form = ref({
  semesterId: '',
  dimension: 'ALL' as 'CLASS_GROUP' | 'TEACHER' | 'ROOM' | 'ALL',
  entityIds: [] as number[],
  format: 'excel' as 'excel' | 'pdf'
});

const preview = ref<ExportPreview | null>(null);
const previewing = ref(false);
const exporting = ref(false);

const entityOptions = computed(() => {
  switch (form.value.dimension) {
    case 'CLASS_GROUP':
      return store.classGroups.map(c => ({ id: c.id, name: c.name }));
    case 'TEACHER':
      return store.teachers.map(t => ({ id: t.id, name: t.name }));
    case 'ROOM':
      return store.rooms.map(r => ({ id: r.id, name: r.code }));
    default:
      return [];
  }
});

watch(() => form.value.dimension, () => {
  form.value.entityIds = [];
  preview.value = null;
});

watch(() => form.value.semesterId, () => {
  preview.value = null;
});

const handlePreview = async () => {
  if (!form.value.semesterId) {
    ElMessage.warning('请选择学期');
    return;
  }
  previewing.value = true;
  try {
    const res = await getExportPreview(
      form.value.semesterId,
      form.value.dimension,
      form.value.entityIds.length > 0 ? form.value.entityIds : undefined
    );
    if (res.code === 200) {
      preview.value = res.data;
    } else {
      ElMessage.error(res.message);
    }
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '预览失败');
  } finally {
    previewing.value = false;
  }
};

const handleExport = async () => {
  if (!form.value.semesterId) {
    ElMessage.warning('请选择学期');
    return;
  }
  exporting.value = true;
  try {
    const blob = form.value.format === 'excel'
      ? await exportExcel(form.value.semesterId, form.value.dimension, form.value.entityIds.length > 0 ? form.value.entityIds : undefined)
      : await exportPdf(form.value.semesterId, form.value.dimension, form.value.entityIds.length > 0 ? form.value.entityIds : undefined);
    
    const url = window.URL.createObjectURL(new Blob([blob]));
    const link = document.createElement('a');
    link.href = url;
    const ext = form.value.format === 'excel' ? 'xlsx' : 'pdf';
    const dimensionLabel = form.value.dimension === 'ALL' ? '全部' : 
      form.value.dimension === 'CLASS_GROUP' ? '班级' :
      form.value.dimension === 'TEACHER' ? '教师' : '教室';
    link.download = `课表_${dimensionLabel}_${form.value.semesterId}.${ext}`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(url);
    
    ElMessage.success('导出成功');
    emit('close');
  } catch (error) {
    ElMessage.error(error instanceof Error ? error.message : '导出失败');
  } finally {
    exporting.value = false;
  }
};
</script>

<style scoped>
.export-dialog {
  padding: 0 20px;
}
.preview-section {
  margin-top: 16px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  padding: 16px 20px;
  border-top: 1px solid #eee;
}
</style>
