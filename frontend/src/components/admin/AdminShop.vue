<template>
  <div class="admin-section">
    <h2>商城管理</h2>

<div class="chart-container">
  <div class="chart-wrapper">
    <div ref="chartRef" class="category-chart"></div>
  </div>
</div>

    <button class="btn-add" @click="openAddModal">新增商品</button>

    <table>
      <thead>
        <tr>
          <th>图片</th>
          <th>名称</th>
          <th>分类</th>
          <th>价格</th>
          <th>库存</th>
          <th>描述</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="shop in shopList" :key="shop.shopId">
          <td><img :src="shop.photoUrl" alt="商品图片" class="product-img" /></td>
          <td>{{ shop.name }}</td>
          <td>{{ shop.category }}</td>
          <td>¥{{ shop.price.toFixed(2) }}</td>
          <td>{{ shop.stock }}</td>
          <td class="desc-cell">{{ shop.description }}</td>
          <td>
            <div class="btn-group">
              <button class="btn-edit" @click="openEditModal(shop)">修改</button>
              <button class="btn-delete" @click="deleteShop(shop.shopId)">删除</button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>

    <div v-if="showModal" class="modal-overlay">
      <div class="modal">
        <h3>{{ isEditing ? '修改商品' : '新增商品' }}</h3>
        <label>名称：</label>
        <input v-model="form.name" placeholder="请输入商品名称" />

        <label>分类：</label>
        <select v-model="form.category">
          <option value="">请选择分类</option>
          <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
        </select>

        <label>价格：</label>
        <input type="number" v-model.number="form.price" min="0" step="0.01" placeholder="请输入价格" />

        <label>库存：</label>
        <input type="number" v-model.number="form.stock" min="0" placeholder="请输入库存数量" />

        <label>描述：</label>
        <textarea v-model="form.description" placeholder="请输入商品描述"></textarea>

        <label>图片链接：</label>
        <input v-model="form.photoUrl" placeholder="请输入图片链接" />

        <div class="modal-actions">
          <button class="btn-save" @click="saveShop">保存</button>
          <button class="btn-cancel" @click="closeModal">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import * as echarts from 'echarts'

const API_BASE = 'http://localhost:8081/api'

const shopList = ref([])
const showModal = ref(false)
const isEditing = ref(false)
const chartRef = ref(null)
let chartInstance = null

const form = ref({
  shopId: null,
  name: '',
  category: '',
  price: 0,
  stock: 0,
  description: '',
  photoUrl: ''
})

const categories = ['食品', '配件', '家居', '玩具', '用品', '洗护', '服饰', '药品']

const renderChart = () => {
  if (!chartRef.value) return
  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }
  chartInstance.setOption({
    title: {
      text: '商品分类统计',
      left: 'center',
      top: 10,
      textStyle: {
        color: '#35424A',
        fontSize: 18,
        fontWeight: 600
      }
    },
    tooltip: { trigger: 'item' },
    legend: {
      orient: 'vertical',
      left: 5,
      itemGap: 14, 
      textStyle: { color: '#666' }
    },
    series: [
      {
        name: '商品数量',
        type: 'pie',
        radius: '60%',
        center: ['60%', '55%'],
        data: [], 
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.2)'
          }
        },
        label: {
          formatter: '{b}: {c} ({d}%)'
        }
      }
    ]
  })
}

const updateChartData = async () => {
  try {
    const res = await axios.get(`${API_BASE}/shop/stats/category`)
    const result = res.data
    const data = Object.entries(result).map(([name, value]) => ({
      name,
      value
    }))
    if (!chartInstance) return
    chartInstance.setOption({
      series: [{ data }]
    })
  } catch (error) {
    console.error('获取分类统计数据失败', error)
  }
}

const fetchShops = async () => {
  try {
    const res = await axios.get(`${API_BASE}/shop/items`)
    shopList.value = res.data
  } catch (error) {
    alert('获取商品列表失败：' + (error.response?.data || error.message))
  }
}

const openAddModal = () => {
  isEditing.value = false
  form.value = {
    shopId: null,
    name: '',
    category: '',
    price: 0,
    stock: 0,
    description: '',
    photoUrl: ''
  }
  showModal.value = true
}

const openEditModal = (shop) => {
  isEditing.value = true
  form.value = { ...shop }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
}

const saveShop = async () => {
  try {
    if (isEditing.value) {
      await axios.put(`${API_BASE}/shop/${form.value.shopId}`, form.value)
    } else {
      await axios.post(`${API_BASE}/shop/add`, form.value)
    }
    closeModal()
    await fetchShops()
    await updateChartData()
  } catch (error) {
    alert('保存失败：' + (error.response?.data || error.message))
  }
}

const deleteShop = async (id) => {
  if (confirm('确定删除该商品吗？')) {
    try {
      await axios.delete(`${API_BASE}/shop/${id}`)
      await fetchShops()
      await updateChartData()
    } catch (error) {
      alert('删除失败：' + (error.response?.data || error.message))
    }
  }
}

onMounted(async () => {
  renderChart()
  await fetchShops()
  await updateChartData()
})
</script>

<style scoped>
.admin-section, .pet-management {
  padding: 30px 40px;
  background-color: #FFF9F5;
  max-width: 1080px;
  margin: 30px auto;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(163, 181, 201, 0.25);
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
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


select {
  padding: 6px 10px;
  border-radius: 6px;
  border: 1px solid #ccc;
  font-size: 14px;
  width: 100%;
  margin-bottom: 10px;
}

.chart-container {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

.chart-wrapper {
  background: #fff;
  padding: 20px;
  border-radius: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  width: 600px;
}

.category-chart {
  width: 100%;
  height: 300px;
}


</style>
