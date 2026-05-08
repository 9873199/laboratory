<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>通知消息</span>
        <el-button type="primary" @click="loadNotifications">刷新</el-button>
      </div>
    </template>
    <el-timeline>
      <el-timeline-item
        v-for="notification in notifications"
        :key="notification.id"
        :timestamp="formatDate(notification.createdAt)"
        placement="top"
      >
        <el-card :class="{ 'unread': !notification.read }">
          <h4>{{ notification.title }}</h4>
          <p>{{ notification.content }}</p>
          <el-button v-if="!notification.read" type="text" @click="markAsRead(notification.id)">标记为已读</el-button>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const notifications = ref([])

const loadNotifications = async () => {
  try {
    const response = await axios.get('/api/notifications')
    notifications.value = response.data
  } catch (error) {
    ElMessage.error('加载失败')
  }
}

const formatDate = (date) => {
  return new Date(date).toLocaleString('zh-CN')
}

const markAsRead = async (id) => {
  try {
    await axios.put(`/api/notifications/${id}/read`)
    ElMessage.success('已标记为已读')
    loadNotifications()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.unread {
  border-left: 4px solid #409eff;
}
</style>
