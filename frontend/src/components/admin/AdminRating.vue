<template>
  <div class="admin-management">
    <div class="main-content">
      <h2>评价管理</h2>
      <table class="review-table">
        <thead>
          <tr>
            <th>服务名称</th>
            <th>用户名</th>
            <th>星级</th>
            <th>评价内容</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(review, index) in reviews" :key="index">
            <td>{{ review.serviceName }}</td>
            <td>{{ review.userName }}</td>
            <td>
              <span v-for="star in 5" :key="star" :style="{ color: star <= review.rating ? '#f39c12' : '#ccc' }">
                {{ star <= review.rating ? '★' : '☆' }}
              </span>
            </td>
            <td>{{ review.comment }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>


<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'

const reviews = ref([])

const fetchReviews = async () => {
  try {
    const res = await axios.get('http://localhost:8081/api/reviews/admin')
    reviews.value = res.data
  } catch (error) {
    console.error('获取评价列表失败', error)
    alert('获取评价列表失败，请稍后重试')
  }
}

onMounted(() => {
  fetchReviews()
})
</script>

<style scoped>
.admin-management {
  max-width: 100%;
  padding: 30px 5%;
  margin: 30px auto;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  box-sizing: border-box;
  background-color: transparent;
  border-radius: 0;
  box-shadow: none;
}

.main-content {
  flex-grow: 1;
  padding: 0 10px;
}

h2 {
  text-align: center;
  color: #D4748C;
  margin-bottom: 24px;
  font-weight: 700;
  font-size: 2rem;
  letter-spacing: 1px;
}

.review-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 14px;
  table-layout: fixed;
}

.review-table th,
.review-table td {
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

.review-table th {
  font-weight: 700;
  background-color: #ffe3e3;
  color: #cd5e7a;
}

.review-table td span {
  font-size: 18px;
  color: #f39c12;
}

.review-table tbody tr:hover td {
  background-color: #faeeef;
  transition: background-color 0.3s ease;
}


</style>
