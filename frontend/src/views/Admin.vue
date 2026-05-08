<template>
  <el-card>
    <template #header>
      <div class="card-header">
        <span>系统管理</span>
      </div>
    </template>
    <el-tabs v-model="activeTab">
      <el-tab-pane label="校区管理" name="campus">
        <div style="margin-bottom: 20px">
          <el-button type="primary" @click="openCampusDialog">添加校区</el-button>
        </div>
        <el-table :data="campuses" style="width: 100%">
          <el-table-column prop="name" label="校区名称" />
          <el-table-column prop="address" label="地址" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="danger" size="small" @click="deleteCampus(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="实验室管理" name="lab">
        <div style="margin-bottom: 20px">
          <el-button type="primary" @click="openLabDialog">添加实验室</el-button>
        </div>
        <el-table :data="labs" style="width: 100%">
          <el-table-column prop="name" label="实验室名称" />
          <el-table-column label="所属校区">
            <template #default="{ row }">
              {{ row.campus?.name }}
            </template>
          </el-table-column>
          <el-table-column prop="location" label="位置" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="danger" size="small" @click="deleteLab(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
      <el-tab-pane label="设备管理" name="device">
        <div style="margin-bottom: 20px">
          <el-button type="primary" @click="openDeviceDialog">添加设备</el-button>
        </div>
        <el-table :data="devices" style="width: 100%">
          <el-table-column prop="name" label="设备名称" />
          <el-table-column prop="model" label="型号" />
          <el-table-column prop="totalQuantity" label="数量" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'NORMAL' ? 'success' : 'danger'">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="danger" size="small" @click="deleteDevice(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>

  <el-dialog v-model="campusDialogVisible" title="添加校区" width="500px">
    <el-form :model="campusForm">
      <el-form-item label="校区名称">
        <el-input v-model="campusForm.name" />
      </el-form-item>
      <el-form-item label="地址">
        <el-input v-model="campusForm.address" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="campusDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitCampus">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="labDialogVisible" title="添加实验室" width="500px">
    <el-form :model="labForm">
      <el-form-item label="所属校区">
        <el-select v-model="labForm.campusId" style="width: 100%">
          <el-option v-for="campus in campuses" :key="campus.id" :label="campus.name" :value="campus.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="实验室名称">
        <el-input v-model="labForm.name" />
      </el-form-item>
      <el-form-item label="位置">
        <el-input v-model="labForm.location" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="labDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitLab">确定</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="deviceDialogVisible" title="添加设备" width="500px">
    <el-form :model="deviceForm">
      <el-form-item label="所属实验室">
        <el-select v-model="deviceForm.labId" style="width: 100%">
          <el-option v-for="lab in labs" :key="lab.id" :label="lab.name" :value="lab.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="设备名称">
        <el-input v-model="deviceForm.name" />
      </el-form-item>
      <el-form-item label="型号">
        <el-input v-model="deviceForm.model" />
      </el-form-item>
      <el-form-item label="数量">
        <el-input-number v-model="deviceForm.totalQuantity" :min="1" />
      </el-form-item>
      <el-form-item label="需要审批">
        <el-switch v-model="deviceForm.requiresApproval" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="deviceForm.description" type="textarea" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="deviceDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitDevice">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'

const activeTab = ref('campus')
const campuses = ref([])
const labs = ref([])
const devices = ref([])
const campusDialogVisible = ref(false)
const labDialogVisible = ref(false)
const deviceDialogVisible = ref(false)

const campusForm = reactive({ name: '', address: '' })
const labForm = reactive({ campusId: null, name: '', location: '' })
const deviceForm = reactive({
  labId: null,
  name: '',
  model: '',
  totalQuantity: 1,
  requiresApproval: false,
  description: ''
})

const loadData = async () => {
  try {
    const [campusRes, labRes, deviceRes] = await Promise.all([
      axios.get('/api/campuses'),
      axios.get('/api/labs'),
      axios.get('/api/devices')
    ])
    campuses.value = campusRes.data
    labs.value = labRes.data
    devices.value = deviceRes.data
  } catch (error) {
    ElMessage.error('加载数据失败')
  }
}

const openCampusDialog = () => {
  campusForm.name = ''
  campusForm.address = ''
  campusDialogVisible.value = true
}

const submitCampus = async () => {
  try {
    await axios.post('/api/campuses', campusForm)
    ElMessage.success('添加成功')
    campusDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteCampus = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', { type: 'warning' })
    await axios.delete(`/api/campuses/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const openLabDialog = () => {
  labForm.campusId = null
  labForm.name = ''
  labForm.location = ''
  labDialogVisible.value = true
}

const submitLab = async () => {
  try {
    await axios.post('/api/labs', labForm)
    ElMessage.success('添加成功')
    labDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteLab = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', { type: 'warning' })
    await axios.delete(`/api/labs/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const openDeviceDialog = () => {
  Object.assign(deviceForm, {
    labId: null,
    name: '',
    model: '',
    totalQuantity: 1,
    requiresApproval: false,
    description: ''
  })
  deviceDialogVisible.value = true
}

const submitDevice = async () => {
  try {
    await axios.post('/api/devices', { ...deviceForm, status: 'NORMAL' })
    ElMessage.success('添加成功')
    deviceDialogVisible.value = false
    loadData()
  } catch (error) {
    ElMessage.error('添加失败')
  }
}

const deleteDevice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除吗？', '提示', { type: 'warning' })
    await axios.delete(`/api/devices/${id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
