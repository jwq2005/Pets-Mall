<template>
  <div class="services-page">
    <h1>🐾 宠物服务预约</h1>

    <div class="category-grid">
      <div class="category" v-for="category in categories" :key="category.categoryId">
        <h2>{{ category.name }}</h2>
        <p class="category-description">{{ category.description }}</p>

        <button @click="toggleCategory(category)">
          {{ category.showPackages ? '关闭套餐' : '查看套餐' }}
        </button>

        <transition name="fade">
          <div v-if="category.showPackages" class="service-list">
            <div class="service-card" v-for="item in category.items" :key="item.serviceId">
              <img :src="item.photoUrl || defaultImage" class="service-img" />
              <div class="service-info">
                <h3>{{ item.name }}</h3>
                <p>{{ item.description }}</p>
                <p class="price">💰 {{ item.price }} 元 / {{ item.duration }} 分钟</p>
                <button @click="bookService(category.name, item)">立即预约</button>
               
              </div>
            </div>
          </div>
        </transition>
      </div>
    </div>

    <LoginPrompt :visible="showLoginPrompt" @close="showLoginPrompt = false" />

           <AppointmentModal
        v-if="showModal"
        :visible="showModal"
        :serviceName="selectedService"
        :serviceId="selectedServiceId"
        :userId="userId"
        @close="showModal = false"
        @confirm="onAppointmentConfirmed"
/>

  </div>

</template>


<script>
import axios from 'axios'
import LoginPrompt from '@/components/LoginPrompt.vue'
import AppointmentModal from './AppointmentModal.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  name: 'Services',
  components: { LoginPrompt, AppointmentModal },
  data() {
    return {
      categories: [],
      showLoginPrompt: false,
      showModal: false,
      selectedService: '',
      selectedServiceId: null,
      defaultImage: 'https://img1.imgtp.com/2023/07/10/default.jpg',
      userId: null,
      appointments: []
    }
  },
  async created() {
  try {
    await this.fetchCategories();
    await this.fetchAppointments();

    try {
      const userRes = await axios.get(`${API_BASE}/user/current`);
      this.userId = userRes.data.userId;
    } catch (loginErr) {
      this.userId = null;
    }

  } catch (e) {
    console.error("初始化失败:", e);
    alert("页面加载失败，请稍后再试");
  }
}
,
  methods: {
    async fetchCategories() {
      try {
        const res = await axios.get(`${API_BASE}/services/categories`);
        this.categories = res.data.map(cat => ({ ...cat, showPackages: false }));
      } catch (err) {
        console.error('加载分类失败', err);
      }
    },
    toggleCategory(category) {
      category.showPackages = !category.showPackages;
      this.categories = [...this.categories];
    },
    bookService(categoryName, service) {
  if (!this.userId) {
    this.showLoginPrompt = true;
    return;
  }
  this.selectedService = service;
  this.selectedServiceId = service.serviceId;
  this.showModal = true;
},

    async onAppointmentConfirmed(appointmentData) {
      try {
        await axios.post(`${API_BASE}/appointments`, {
          userId: this.userId,
          petId: appointmentData.petId,
          serviceId: this.selectedService.serviceId,
          appointmentTime: appointmentData.appointmentTime
        });

        alert('预约成功！');
        this.showModal = false;
        this.fetchAppointments();
      } catch (err) {
        alert('预约失败，请重试');
        console.error(err);
      }
    },
    async fetchAppointments() {
      if (!this.userId) {
        console.warn('userId 为空，跳过获取预约列表');
        return;
      }
      try {
        const res = await axios.get(`${API_BASE}/appointments/user/${this.userId}`);
        this.appointments = res.data;
      } catch (err) {
        console.error('获取预约列表失败', err);
      }
    }
  }
}

</script>


<style scoped>
.services-page {
  background: linear-gradient(to right, #e0f7fa, #f1f8e9);
  min-height: 100vh;
  padding: 40px 5vw;
  font-family: 'Segoe UI', sans-serif;
}

.services-page h1 {
  text-align: center;
  font-size: 2.5rem;
  color: #00796b;
  margin-bottom: 40px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 30px;
}

.category {
  background: #ffffff;
  padding: 25px 30px;
  border-radius: 18px;
  box-shadow: 0 4px 15px rgba(0, 121, 107, 0.1);
}

.category h2 {
  font-size: 1.8rem;
  color: #004d40;
  margin-bottom: 10px;
}

.category-description {
  font-size: 14px;
  color: #666;
  margin-bottom: 15px;
}

.category button {
  padding: 8px 14px;
  background: #00796b;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: background 0.3s;
  margin-bottom: 20px;
}

.category button:hover {
  background: #004d40;
}

.service-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 30px;
}

.service-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s ease;
}

.service-card:hover {
  transform: translateY(-5px);
}

.service-img {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.service-info {
  padding: 15px 20px;
}

.service-info h3 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #333;
}

.service-info p {
  font-size: 14px;
  color: #666;
  margin: 4px 0;
}

.price {
  font-weight: bold;
  color: #e53935;
}

.service-info button {
  margin-top: 10px;
  padding: 8px 12px;
  border: none;
  background: #00796b;
  color: white;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
}

.service-info button:hover {
  background: #004d40;
}

::v-deep .login-prompt {
  z-index: 999;
}

.fade-enter-active, .fade-leave-active {
  transition: all 0.4s ease;
}
.fade-enter-from, .fade-leave-to {
  max-height: 0;
  opacity: 0;
  overflow: hidden;
}
.fade-enter-to, .fade-leave-from {
  max-height: 500px;
  opacity: 1;
}
</style>

