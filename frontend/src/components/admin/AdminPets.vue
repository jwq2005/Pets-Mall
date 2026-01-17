<template>
  <div class="pet-management">
    <div class="sidebar">
      <div class="chart-section">
        <h2>🐶 宠物品种统计</h2>
        <div ref="chartRef" class="chart-container"></div>
      </div>
      
    </div>

    <div class="main-content">
      <h2>宠物管理</h2>
        <button class="btn-add" @click="showAddModal = true">添加新宠物</button>
      <table class="pet-table">
        <thead>
          <tr>
            <th>名称</th>
            <th>类型</th>
            <th>价格</th>
            <th>是否售出</th>
            <th>图片</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="pet in pets" :key="pet.petId">
            <td>{{ pet.name }}</td>
            <td>{{ pet.type }}</td>
            <td>{{ pet.price.toFixed(2) }}</td>
            <td>{{ pet.isSold ? '是' : '否' }}</td>
            <td>
              <img :src="pet.photoUrl" alt="宠物图片" class="pet-photo" v-if="pet.photoUrl"/>
              <span v-else>无图片</span>
            </td>
            <td>
              <button @click="editPet(pet)" class="btn-edit">修改</button>
              <button @click="deletePet(pet.petId)" class="btn-delete">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-if="showAddModal || showEditModal" class="modal-overlay">
      <div class="modal">
        <h3>{{ showAddModal ? '添加新宠物' : '修改宠物' }}</h3>
        <form @submit.prevent="showAddModal ? addPet() : updatePet()">
          <label>
            名称:
            <input v-model.trim="form.name" required />
          </label>
          <label>
            类型:
            <input v-model.trim="form.type" required />
          </label>
          <label>
            品种:
            <select v-model="form.breed" required>
              <option disabled value="">请选择品种</option>
              <option>猫</option>
              <option>狗</option>
              <option>鸟</option>
              <option>鼠</option>
              <option>兔</option>
              <option>鸭</option>
            </select>
          </label>
          <label>
            价格:
            <input type="number" v-model.number="form.price" min="0" step="0.01" required />
          </label>
          <label>
            是否售出:
            <select v-model="form.isSold" required>
              <option :value="false">否</option>
              <option :value="true">是</option>
            </select>
          </label>

          <label>
            图片链接:
            <input 
              v-model.trim="form.photoUrl" 
              type="url" 
              placeholder="可留空或输入图片链接" 
            />
          </label>

          <label class="upload-label">
            <span>上传图片:</span>
            <input 
              type="file" 
              accept="image/*" 
              @change="handleFileUpload" 
              class="file-input"
            />
            <div v-if="form.photoUrl" class="preview-wrapper">
              <img :src="form.photoUrl" alt="图片预览" class="preview-img" />
            </div>
          </label>

          <div class="modal-buttons">
            <button type="submit">{{ showAddModal ? '添加' : '保存' }}</button>
            <button type="button" @click="closeModal">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const API_BASE = 'http://localhost:8081/api'

const pets = ref([])
const showAddModal = ref(false)
const showEditModal = ref(false)
const chartRef = ref(null)
let chartInstance = null

const form = ref({
  petId: null,
  name: '',
  type: '',
  breed: '',  
  price: 0,
  isSold: false,
  photoUrl: '',
})

const fetchPets = async () => {
  try {
    const res = await axios.get(`${API_BASE}/pets`)
    pets.value = res.data
  } catch (err) {
    alert('获取宠物列表失败：' + (err.response?.data || err.message))
  }
}

const fetchPetBreedStats = async () => {
  try {
    const res = await axios.get(`${API_BASE}/pets/stats/breed`)
    const chartData = Object.entries(res.data).map(([breed, info]) => ({
      name: breed,
      value: info.count,
      types: info.types
    }))
    renderChart(chartData)
  } catch (err) {
    alert('获取统计数据失败：' + (err.response?.data || err.message))
  }
}

function renderChart(data) {
  if (!chartInstance && chartRef.value) {
    chartInstance = echarts.init(chartRef.value)
  }

  const option = {
    title: {
      text: '宠物品种分布',
      left: 'center',
    },
    tooltip: {
      trigger: 'item',
      formatter: params => {
        const types = params.data.types || []
        return `
          ${params.name}<br/>
          数量: ${params.value}<br/>
          包含类型: ${types.join(', ')}
        `
      }
    },
    legend: {
      orient: 'vertical',
      left: 'left'
    },
    series: [
      {
        name: '宠物品种',
        type: 'pie',
        radius: '40%',
        data,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

onMounted(() => {
  fetchPets()
  fetchPetBreedStats()
})

function closeModal() {
  showAddModal.value = false
  showEditModal.value = false
  resetForm()
}

function resetForm() {
  form.value = {
    petId: null,
    name: '',
    type: '',
    breed: '',
    price: 0,
    isSold: false,
    photoUrl: '',
  }
}

async function addPet() {
  try {
    await axios.post(`${API_BASE}/pets`, form.value)
    alert('添加成功')
    closeModal()
    fetchPets()
    fetchPetBreedStats()
  } catch (err) {
    alert('添加失败：' + (err.response?.data || err.message))
  }
}

function editPet(pet) {
  form.value = {
    petId: pet.petId,
    name: pet.name,
    type: pet.type,
    breed: pet.breed || '',
    price: pet.price,
    isSold: pet.isSold,
    photoUrl: pet.photoUrl || '',
  }
  showEditModal.value = true
}

async function updatePet() {
  try {
    await axios.put(`${API_BASE}/pets/${form.value.petId}`, form.value)
    alert('修改成功')
    closeModal()
    fetchPets()
    fetchPetBreedStats()
  } catch (err) {
    alert('修改失败：' + (err.response?.data || err.message))
  }
}

async function deletePet(id) {
  if (confirm('确定删除该宠物吗？')) {
    try {
      await axios.delete(`${API_BASE}/pets/${id}`)
      alert('删除成功')
      fetchPets()
      fetchPetBreedStats()
    } catch (err) {
      alert('删除失败：' + (err.response?.data || err.message))
    }
  }
}

function handleFileUpload(event) {
  const file = event.target.files[0]
  if (!file) return

  if (file.size > 1024 * 1024) {
    alert('上传图片不能超过1MB')
    return
  }

  const reader = new FileReader()
  reader.onload = e => {
    form.value.photoUrl = e.target.result
  }
  reader.readAsDataURL(file)
}
</script>

<style scoped>
.admin-section, 
.pet-management {
  display: flex;
  gap: 30px;
  max-width: 100%; 
  padding: 30px 5%;
  background-color: #FFF9F5;
  margin: 30px auto;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(163, 181, 201, 0.25);
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  box-sizing: border-box;
}


h2, .modal h3 {   
  text-align: center;
  color: #D4748C;
  margin-bottom: 24px;
  font-weight: 700;
  font-size: 2rem;
  letter-spacing: 1px;
}

.btn-add,
.btn-edit,
.btn-delete,
.btn-save,
.btn-cancel {
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s ease;
  font-size: 14px;
}

.btn-add {
  background-color: #ffe3e3;
  color: #35424A;
  padding: 12px 26px;
  margin-bottom: 20px;
}

.btn-add:hover {
  background-color: #f2bfc6;
}

.btn-edit {
  background-color: #A1E3C7;
  color: #fff;
  padding: 8px 14px;
}

.btn-edit:hover {
  background-color: #7ad3ae;
}

.btn-delete {
  background-color: #fabbbb;
  color: white;
  padding: 8px 14px;
}

.btn-delete:hover {
  background-color: #dd7474;
}

table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 14px;
  table-layout: fixed;
}

th, td {
  background: white;
  padding: 14px 12px;
  text-align: center;
  vertical-align: middle;
  border-radius: 12px;
  font-size: 14px;
  color: #35424A;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

th {
  font-weight: 700;
  background-color: #ffe3e3;
  color: #cd5e7a;
}

.product-img, .pet-photo, .preview-img {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.2);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.modal {
  background: #FFF9F5;
  padding: 30px 35px;
  border-radius: 16px;
  width: 420px;
  max-width: 90%;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.15);
  color: #35424A;
}

.modal label {
  display: block;
  margin-bottom: 6px;
  font-weight: 600;
  color: #555;
}

.modal input,
.modal select,
.modal textarea {
  width: 100%;
  padding: 10px 14px;
  margin-bottom: 18px;
  border-radius: 10px;
  border: 1.6px solid #A1E3C7;
  font-size: 15px;
  color: #35424A;
  box-sizing: border-box;
  transition: border-color 0.3s ease;
}

.modal input:focus,
.modal textarea:focus {
  border-color: #7ad3ae;
  outline: none;
}

.modal-buttons,
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}

.btn-save {
  background-color: #A1E3C7;
  color: white;
  padding: 10px 20px;
}

.btn-save:hover {
  background-color: #7ad3ae;
}

.btn-cancel {
  background-color: #F9D6DA;
  color: #35424A;
  padding: 10px 20px;
}

.btn-cancel:hover {
  background-color: #f2bfc6;
}

.upload-label {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
  font-weight: 600;
  color: #35424A;
}

.file-input {
  cursor: pointer;
  padding: 6px 10px;
  border: 1px solid #ddd;
  border-radius: 8px;
  background-color: #f9f9f9;
  transition: background-color 0.3s ease;
  font-size: 1rem;
  width: 140px;
}

.file-input:hover {
  background-color: #e6e6e6;
}

.preview-wrapper {
  flex-grow: 1;
  height: 60px;
  display: flex;
  align-items: center;
}

.preview-img {
  max-height: 60px;
  max-width: 100%;
  object-fit: contain;
  border-radius: 8px;
  box-shadow: 0 0 6px rgba(0,0,0,0.1);
}

.sidebar {
  flex-shrink: 0;
  width: 450px;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 20px;
  padding: 20px 30px 20px 30px;
  border-right: 1px solid #e8e8e8;
  max-height: 80vh;
  overflow-y: auto;
  background-color: #f9f9f9;
  border-radius: 16px 0 0 16px;
  box-shadow: 0 6px 18px rgba(163, 181, 201, 0.15);
  box-sizing: border-box;
}

.chart-section {
  width: 100%;
  background: #fff;
  border-radius: 12px;
  padding: 25px 30px;
  box-sizing: border-box;
  box-shadow: 0 3px 10px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  align-items: flex-end; 
  position: relative;   
  overflow: visible;   
  z-index: 1;      
}

.chart-container {
  width: 300px; 
  height: 320px;
  margin-top: 10px;
}

.echarts-tooltip {
  white-space: normal !important;
  max-width: 280px !important;
  word-wrap: break-word !important;
}

.pet-photo {
  max-width: 80px;
  max-height: 80px;
  object-fit: cover;
}

.main-content {
  flex-grow: 1;
  margin-left: 30px;
}

.pet-management {
  display: flex;
  gap: 30px;
}

</style>

