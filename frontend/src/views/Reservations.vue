<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>设备预约</span>
      </div>
    </template>

    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="8">
        <el-select v-model="selectedCampus" placeholder="选择校区" @change="loadLabs" style="width: 100%">
          <el-option v-for="campus in campuses" :key="campus.id" :label="campus.name" :value="campus.id" />
        </el-select>
      </el-col>
      <el-col :span="8">
        <el-select v-model="selectedLab" placeholder="选择实验室" @change="loadDevices" style="width: 100%">
          <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
        </el-select>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="8" v-for="device in devices" :key="device.id">
        <el-card :shadow="'hover'" style="margin-bottom: 20px">
          <h3>{{ device.name }}</h3>
          <p>型号：{{ device.model }}</p>
          <p>数量：{{ device.totalQuantity }}</p>
          <p>状态：<el-tag :type="device.status === 'NORMAL' ? 'success' : 'danger'">{{ device.status }}</el-tag></p>
          <p>是否需要审批：<el-tag :type="device.requiresApproval ? 'warning' : 'info'">{{ device.requiresApproval ? '是' : '否' }}</el-tag></p>
          <p style="margin-top: 10px; color: #909399">{{ device.description }}</p>
          <el-button 
            type="primary" 
            style="margin-top: 10px; width: 100%"
            :disabled="device.status !== 'NORMAL'"
            @click="openReservationDialog(device)"
          >
            预约设备
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </el-card>

  <el-dialog v-model="dialogVisible" title="预约设备" width="500px">
    <el-form :model="reservationForm" label-width="100px">
      <el-form-item label="设备名称">
        <el-input :value="selectedDevice?.name" disabled />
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
      <el-button type="primary" @click="submitReservation" :loading="submitting">确认预约</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'

const campuses = ref([])
const labs = ref([])
const devices = ref([])
const selectedCampus = ref(null)
const selectedLab = ref(null)
const selectedDevice = ref(null)
const dialogVisible = ref(false)
const submitting = ref(false)

const reservationForm = reactive({
  startTime: null,
  endTime: null
})

const loadCampuses = async () => {
  try {
    const response = await axios.get('/api/campuses')
    campuses.value = response.data
  } catch (error) {
    ElMessage.error('加载校区失败')
  }
}

const loadLabs = async () => {
  if (!selectedCampus.value) {
    labs.value = []
    devices.value = []
    return
  }
  try {
    const response = await axios.get(`/api/campuses/${selectedCampus.value}/labs`)
    labs.value = response.data
  } catch (error) {
    ElMessage.error('加载实验室失败')
  }
}

const loadDevices = async () => {
  if (!selectedLab.value) {
    devices.value = []
    return
  }
  try {
    const response = await axios.get(`/api/devices/lab/${selectedLab.value}`)
    devices.value = response.data
  } catch (error) {
    ElMessage.error('加载设备失败')
  }
}

const openReservationDialog = (device) => {
  selectedDevice.value = device
  reservationForm.startTime = null
  reservationForm.endTime = null
  dialogVisible.value = true
}

const submitReservation = async () => {
  if (!reservationForm.startTime || !reservationForm.endTime) {
    ElMessage.warning('请选择预约时间')
    return
  }
  try {
    submitting.value = true
    await axios.post('/api/reservations', {
      deviceId: selectedDevice.value.id,
      startTime: reservationForm.startTime.toISOString(),
      endTime: reservationForm.endTime.toISOString()
    })
    ElMessage.success('预约成功')
    dialogVisible.value = false
  } catch (error) {
    ElMessage.error(error.response?.data || '预约失败')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadCampuses()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
