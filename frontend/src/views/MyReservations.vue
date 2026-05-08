<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>我的预约</span>
        <el-button type="primary" @click="loadReservations">刷新</el-button>
      </div>
    </template>
    <el-table :data="reservations" style="width: 100%">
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
          <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button 
            v-if="canCheckIn(row)" 
            type="success" 
            size="small"
            @click="handleCheckIn(row.id)"
          >
            签到
          </el-button>
          <el-button 
            v-if="canCancel(row)" 
            type="danger" 
            size="small"
            @click="handleCancel(row.id)"
          >
            取消
          </el-button>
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
    const response = await axios.get('/api/reservations/my')
    reservations.value = response.data
  } catch (error) {
    ElMessage.error('加载预约失败')
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}

const getStatusType = (status) => {
  const types = {
    PENDING_APPROVAL: 'warning',
    APPROVED: 'primary',
    CHECKED_IN: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info',
    NO_SHOW: 'danger',
    COMPLETED: ''
  }
  return types[status] || ''
}

const getStatusText = (status) => {
  const texts = {
    PENDING_APPROVAL: '待审批',
    APPROVED: '已批准',
    CHECKED_IN: '已签到',
    REJECTED: '已拒绝',
    CANCELLED: '已取消',
    NO_SHOW: '爽约',
    COMPLETED: '已完成'
  }
  return texts[status] || status
}

const canCheckIn = (row) => row.status === 'APPROVED'
const canCancel = (row) => ['PENDING_APPROVAL', 'APPROVED'].includes(row.status)

const handleCheckIn = async (id) => {
  try {
    await axios.post(`/api/reservations/${id}/checkin`)
    ElMessage.success('签到成功')
    loadReservations()
  } catch (error) {
    ElMessage.error(error.response?.data || '签到失败')
  }
}

const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.post(`/api/reservations/${id}/cancel`)
    ElMessage.success('取消成功')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data || '取消失败')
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
