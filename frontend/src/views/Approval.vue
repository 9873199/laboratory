<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>预约审批</span>
        <el-button type="primary" @click="loadReservations">刷新</el-button>
      </div>
    </template>
    <el-table :data="reservations" style="width: 100%">
      <el-table-column label="申请人" width="120">
        <template #default="{ row }">
          {{ row.user?.name }}
        </template>
      </el-table-column>
      <el-table-column label="设备" width="150">
        <template #default="{ row }">
          {{ row.device?.name }}
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="180">
        <template #default="{ row }">
          {{ formatDate(row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column label="状态" width="120">
        <template #default="{ row }">
          <el-tag type="warning">待审批</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button type="success" size="small" @click="handleApprove(row.id)">批准</el-button>
          <el-button type="danger" size="small" @click="handleReject(row.id)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const reservations = ref([])

const loadReservations = async () => {
  try {
    const response = await axios.get('/api/reservations/pending')
    reservations.value = response.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}

const handleApprove = async (id) => {
  try {
    await ElMessageBox.confirm('确定要批准该预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.post(`/api/reservations/${id}/approve`)
    ElMessage.success('批准成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data || '操作失败')
    }
  }
}

const handleReject = async (id) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝预约', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入拒绝原因'
    })
    await axios.post(`/api/reservations/${id}/reject`, { reason })
    ElMessage.success('拒绝成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data || '操作失败')
    }
  }
}

onMounted(() => {
  loadReservations()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
