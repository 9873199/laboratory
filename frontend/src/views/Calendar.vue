<template>
  <div class="calendar-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>预约日历</span>
          <div class="header-controls">
            <el-select 
              v-model="selectedDevice" 
              placeholder="选择设备查看预约" 
              clearable
              style="width: 300px; margin-right: 10px;"
              @change="loadDeviceReservations"
            >
              <el-option 
                v-for="device in devices" 
                :key="device.id" 
                :label="device.name" 
                :value="device.id" 
              />
            </el-select>
            <el-button type="primary" @click="loadMyReservations">只看我的预约</el-button>
          </div>
        </div>
      </template>

      <FullCalendar
        ref="calendarRef"
        :options="calendarOptions"
      />
    </el-card>

    <el-dialog 
      v-model="dialogVisible" 
      title="创建预约" 
      width="500px"
    >
      <el-form :model="reservationForm" label-width="100px">
        <el-form-item label="设备">
          <el-select v-model="reservationForm.deviceId" placeholder="请选择设备" style="width: 100%;">
            <el-option 
              v-for="device in devices" 
              :key="device.id" 
              :label="device.name" 
              :value="device.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间">
          <el-date-picker
            v-model="reservationForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-date-picker
            v-model="reservationForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreateReservation" :loading="loading">确认预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import FullCalendar from '@fullcalendar/vue3'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import interactionPlugin from '@fullcalendar/interaction'

const calendarRef = ref(null)
const devices = ref([])
const reservations = ref([])
const selectedDevice = ref(null)
const dialogVisible = ref(false)
const loading = ref(false)

const reservationForm = ref({
  deviceId: null,
  startTime: null,
  endTime: null
})

const calendarOptions = computed(() => ({
  plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
  initialView: 'timeGridWeek',
  headerToolbar: {
    left: 'prev,next today',
    center: 'title',
    right: 'dayGridMonth,timeGridWeek,timeGridDay'
  },
  locale: 'zh-cn',
  timeZone: 'local',
  slotDuration: '00:30:00',
  slotLabelInterval: '01:00',
  slotLabelFormat: {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false
  },
  allDaySlot: false,
  events: calendarEvents.value,
  editable: false,
  selectable: true,
  select: handleDateSelect,
  eventClick: handleEventClick,
  weekends: true,
  height: 'auto',
  validRange: {
    start: new Date(),
    end: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
  }
}))

const calendarEvents = computed(() => {
  return reservations.value.map(r => ({
    id: r.id,
    title: selectedDevice.value ? '已预约' : r.device?.name || '预约',
    start: r.startTime,
    end: r.endTime,
    backgroundColor: selectedDevice.value ? '#909399' : '#409EFF',
    borderColor: selectedDevice.value ? '#909399' : '#409EFF',
    extendedProps: {
      device: r.device,
      status: r.status
    }
  }))
})

const loadDevices = async () => {
  try {
    const response = await axios.get('/api/devices')
    devices.value = response.data.filter(d => d.status === 'NORMAL')
  } catch (error) {
    ElMessage.error('加载设备失败')
  }
}

const loadMyReservations = async () => {
  try {
    const response = await axios.get('/api/reservations/my')
    reservations.value = response.data
    selectedDevice.value = null
  } catch (error) {
    ElMessage.error('加载预约失败')
  }
}

const loadDeviceReservations = async () => {
  if (!selectedDevice.value) {
    loadMyReservations()
    return
  }
  
  try {
    const response = await axios.get(`/api/reservations/device/${selectedDevice.value}`)
    const endDate = new Date(Date.now() + 7 * 24 * 60 * 60 * 1000)
    const startDate = new Date()
    
    reservations.value = response.data.filter(
      r => new Date(r.endTime) > startDate && 
           new Date(r.startTime) < endDate &&
           ['PENDING_APPROVAL', 'APPROVED', 'CHECKED_IN'].includes(r.status)
    )
  } catch (error) {
    ElMessage.error('加载预约失败')
  }
}

const handleDateSelect = (info) => {
  if (selectedDevice.value) {
    const device = devices.value.find(d => d.id === selectedDevice.value)
    if (device) {
      reservationForm.value = {
        deviceId: selectedDevice.value,
        startTime: new Date(info.start),
        endTime: new Date(info.end)
      }
      dialogVisible.value = true
    }
  } else {
    ElMessage.info('请先选择设备，然后选择时间创建预约')
  }
}

const handleEventClick = (info) => {
  const reservation = reservations.value.find(r => r.id === parseInt(info.event.id))
  if (reservation) {
    ElMessage.info(`${reservation.device?.name}: ${getEventStatusText(reservation.status)}`)
  }
}

const getEventStatusText = (status) => {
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

const handleCreateReservation = async () => {
  if (!reservationForm.value.deviceId) {
    ElMessage.warning('请选择设备')
    return
  }
  if (!reservationForm.value.startTime || !reservationForm.value.endTime) {
    ElMessage.warning('请选择预约时间')
    return
  }

  try {
    loading.value = true
    await axios.post('/api/reservations', {
      deviceId: reservationForm.value.deviceId,
      startTime: reservationForm.value.startTime.toISOString(),
      endTime: reservationForm.value.endTime.toISOString()
    })
    ElMessage.success('预约成功')
    dialogVisible.value = false
    loadDeviceReservations()
  } catch (error) {
    ElMessage.error(error.response?.data || '预约失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDevices()
  loadMyReservations()
})
</script>

<style scoped>
.calendar-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-controls {
  display: flex;
  align-items: center;
}

:deep(.fc) {
  font-family: 'Helvetica Neue', Arial, sans-serif;
}

:deep(.fc-button-primary) {
  background-color: #409EFF;
  border-color: #409EFF;
}

:deep(.fc-button-primary:hover) {
  background-color: #66b1ff;
  border-color: #66b1ff;
}
</style>
