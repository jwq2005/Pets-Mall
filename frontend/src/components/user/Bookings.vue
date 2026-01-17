<template> 
  <div class="bookings-page">
    <h1 class="page-title">📝 我的预约</h1>

    <LoginPrompt :visible="showLoginPrompt" @close="showLoginPrompt = false" />

    <div v-if="!showLoginPrompt">
      <div v-if="bookings.length === 0" class="no-bookings">
        <p>还没有任何预约哦，<router-link to="/user/services">前往预约吧</router-link> 😊</p>
      </div>

      <div v-else class="booking-grid">
        <div v-for="booking in bookings" :key="booking.id" class="booking-card">
          <img :src="booking.image" class="booking-img" />

          <div class="booking-info">
            <h3>{{ booking.service }}</h3>
            <p>预约时间：{{ booking.time }}</p>
            <p>服务类型：{{ booking.package }}</p>
            <p>状态：<span :class="['status', booking.status]">{{ booking.status }}</span></p>
          </div>

          <div class="booking-actions">
            <button
              class="btn cancel"
              v-if="booking.status === '已预约'"
              @click="cancelBooking(booking)"
            >
              取消预约
            </button>

            <button
              class="btn review"
              v-if="booking.status === '已完成'"
              @click="openReviewDialog(booking)"
            >
              {{ booking.hasReviewed ? '查看评价' : '评价' }}
            </button>

            <button class="btn detail" @click="openDetail(booking)">查看详情</button>
          </div>
        </div>
      </div>
    </div>

    <AppointmentDetailModal
      v-model:visible="showDetailModal"
      :appointment="selectedBooking || {}"
    />

    <ReviewDialog
      v-if="showReviewModal && reviewData.appointmentId && userId"
      :visible="showReviewModal"
      @update:visible="val => showReviewModal = val"
      :appointmentId="reviewData.appointmentId"
      :userId="userId"
      :readonly="reviewData.readonly"
      @submitted="fetchAppointments()"
    />
  </div>
</template>


<script>
import axios from 'axios'
import LoginPrompt from '@/components/LoginPrompt.vue'
import AppointmentDetailModal from './AppointmentDetailModal.vue'
import ReviewDialog from './ReviewDialog.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  name: "Bookings",
  components: { LoginPrompt, AppointmentDetailModal, ReviewDialog },
  data() {
    return {
      bookings: [],
      userId: null,
      showLoginPrompt: false,
      selectedBooking: null,
      showDetailModal: false,

      showReviewModal: false,
      reviewData: {
        appointmentId: null,
        readonly: false,
      },
    }
  },
  async mounted() {
    await this.checkLogin()
    if (!this.showLoginPrompt) {
      await this.fetchAppointments()
    }
  },
  methods: {
    async checkLogin() {
      try {
        const loginRes = await axios.get(`${API_BASE}/user/logged-in`)
        if (loginRes.data.loggedIn) {
          const userRes = await axios.get(`${API_BASE}/user/current`)
          this.userId = userRes.data.userId
          this.showLoginPrompt = false
        } else {
          this.showLoginPrompt = true
        }
      } catch (err) {
        console.error("登录检测失败", err)
        this.showLoginPrompt = true
      }
    },

    async fetchAppointments() {
      if (!this.userId) return
      try {
        const res = await axios.get(`${API_BASE}/appointments/user/${this.userId}`)
        const appointments = res.data

        const appointmentsTransformed = appointments.map(item => ({
          id: item.appointmentId,
          service: item.serviceName || '未知服务',
          package: item.description || '',
          time: item.appointmentTime?.replace('T', ' ').slice(0, 16),
          createdTime: item.createdTime?.replace('T', ' ').slice(0, 16) || '',
          status: item.status,
          petName: item.petName || '未知宠物',
          hasReviewed: item.hasReviewed || false,
        }))

        this.bookings = appointmentsTransformed
      } catch (err) {
        console.error('获取预约失败', err)
      }
    },

    openDetail(booking) {
      this.selectedBooking = booking
      this.showDetailModal = true
    },

    async cancelBooking(booking) {
      try {
        await axios.put(`${API_BASE}/appointments/${booking.id}/cancel`)
        booking.status = '已取消'
        alert('预约已取消')
      } catch (err) {
        console.error('取消预约失败', err)
        alert('取消预约失败，请重试')
      }
    },

    openReviewDialog(booking) {
      this.reviewData.appointmentId = booking.id
      this.reviewData.readonly = booking.hasReviewed
      this.showReviewModal = true
    },
  }
}
</script>


<style scoped>
.bookings-page {
  padding: 40px;
  background: linear-gradient(to right, #fefefe, #ecf8f4);
  min-height: 100vh;
}

.page-title {
  text-align: center;
  font-size: 28px;
  color: #444;
  margin-bottom: 30px;
  font-weight: bold;
  border-bottom: 2px solid #c2e9e0;
  padding-bottom: 10px;
  width: fit-content;
  margin: 0 auto 30px;
}

.booking-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  justify-content: center;
}

.booking-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 20px;
  display: flex;
  flex-direction: column;
  width: 300px;
}

.booking-img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 15px;
  object-fit: cover;
}

.booking-info h3 {
  font-size: 18px;
  margin-bottom: 10px;
}

.booking-info p {
  margin: 4px 0;
  font-size: 14px;
  color: #555;
}

.status {
  font-weight: bold;
  padding: 2px 6px;
  border-radius: 5px;
}

.status.待服务 {
  background-color: #fff3cd;
  color: #856404;
}
.status.已完成 {
  background-color: #d4edda;
  color: #155724;
}

.booking-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.no-bookings {
  text-align: center;
  padding: 50px 20px;
  font-size: 18px;
  color: #777;
}
.no-bookings a {
  color: #409EFF;
  font-weight: bold;
  text-decoration: none;
}

.btn {
  flex: 1;
  padding: 8px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: 0.2s ease;
}

.btn.cancel {
  background-color: #f44336;
  color: white;
}
.btn.cancel:hover {
  background-color: #c62828;
}

.btn.detail {
  background-color: #00acc1;
  color: white;
}
.btn.detail:hover {
  background-color: #00838f;
}
</style>
