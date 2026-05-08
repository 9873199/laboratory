<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>报修管理</span>
        <el-button type="primary" @click="loadRepairs">刷新</el-button>
      </div>
    </template>
    <el-table :data="repairs" style="width: 100%">
      <el-table-column label="设备" width="150">
        <template #default="{ row }">
          {{ row.device?.name }}
        </template>
      </el-table-column>
      <el-table-column prop="problemDescription" label="问题描述" min-width="200" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.resolved ? 'success' : 'warning'">{{ row.resolved ? '已解决' : '待处理' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="resolution" label="解决方案" min-width="150" />
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button v-if="!row.resolved && isAdmin" type="primary" size="small" @click="handleResolve(row.id)">处理</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const repairs = ref([])

const isAdmin = computed(() => authStore.user?.role === 'ADMIN')

const loadRepairs = async () => {
  try {
    const response = await axios.get('/api/repairs')
    repairs.value = response.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const handleResolve = async (id) => {
  try {
    const { value: resolution } = await ElMessageBox.prompt('请输入解决方案', '处理报修', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '请输入解决方案'
    })
    await axios.post(`/api/repairs/${id}/resolve`, { resolution })
    ElMessage.success('处理成功')
    loadRepairs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data || '操作失败')
    }
  }
}

onMounted(() => {
  loadRepairs()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
