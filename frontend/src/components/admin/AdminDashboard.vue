<template>
  <div class="dashboard">
    <h1 class="title">管理后台</h1>
    <div class="grid-container">
      <div 
        v-for="item in modules" 
        :key="item.name" 
        class="card" 
        @click="goTo(item.route)"
      >
        <div class="icon">{{ item.icon }}</div>
        <div class="name">{{ item.name }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const router = useRouter()

const modules = [
  { name: '宠物管理', route: '/admin/pets', icon: '🐶' },
  { name: '商城管理', route: '/admin/shop', icon: '🛒' },
  { name: '服务管理', route: '/admin/services', icon: '📝' },
  { name: '用户管理', route: '/admin/users', icon: '👥' },
  { name: '订单与物流管理', route: '/admin/shipment', icon: '🚚' },
  { name: '预约管理', route: '/admin/appointments', icon: '📅' },
]

function goTo(route) {
  router.push(route)
}
</script>

<style scoped>
.dashboard {
  padding: 40px 20px;
  max-width: 1080px;
  margin: 0 auto;
  background-color: transparent; 
  min-height: 100vh;
}

.title {
  text-align: center;
  margin-bottom: 40px;
  font-size: 2.8rem;
  color: #D4748C;
  font-weight: 700;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
  letter-spacing: 1.4px;
}

.grid-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px 40px;
}

.card {
  background-color: #FFF9F5;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(163, 181, 201, 0.25);
  cursor: pointer;
  padding: 50px 0;
  text-align: center;
  transition: transform 0.25s ease, box-shadow 0.25s ease, background-color 0.3s ease;
  user-select: none;
  height: 180px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #35424A;
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

.card:hover {
  transform: translateY(-8px);
  box-shadow: 0 14px 28px rgba(163, 181, 201, 0.5);
  background-color: #FEEEEE;
  color: #D4748C;
}

.icon {
  font-size: 4.5rem;
  margin-bottom: 20px;
  transition: color 0.3s ease;
}

.name {
  font-size: 1.6rem;
  font-weight: 700;
  color: inherit;
  transition: color 0.3s ease;
}
</style>
