<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>设备列表</span>
      </div>
    </template>
    <el-table :data="devices" style="width: 100%">
      <el-table-column prop="name" label="设备名称" width="150" />
      <el-table-column prop="model" label="型号" width="150" />
      <el-table-column prop="totalQuantity" label="数量" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'NORMAL' ? 'success' : 'danger'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="需要审批" width="100">
        <template #default="{ row }">
          <el-tag :type="row.requiresApproval ? 'warning' : 'info'">{{ row.requiresApproval ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" />
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const devices = ref([])

const loadDevices = async () => {
  try {
    const response = await axios.get('/api/devices')
    devices.value = response.data
  } catch (error) {
    ElMessage.error('加载设备失败')
  }
}

onMounted(() => {
  loadDevices()
})
</script>
