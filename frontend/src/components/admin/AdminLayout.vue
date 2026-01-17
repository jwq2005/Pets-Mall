<template>
  <div class="admin-layout">
    <aside class="sidebar">
      <ul>
        <li @click="$router.push('/admin/pets')">宠物管理</li>
        <li @click="$router.push('/admin/shop')">商城管理</li>
        <li @click="$router.push('/admin/services')">服务管理</li>
        <li @click="$router.push('/admin/users')">用户管理</li>
        <li @click="$router.push('/admin/shipment')">物流管理</li>
        <li @click="$router.push('/admin/appointments')">预约管理</li>
        <li @click="$router.push('/admin/rating')">评价管理</li>
        <li @click="logout">退出登录</li>
      </ul>
    </aside>

    <main class="main-content">
      <router-view />
    </main>
  </div>
</template>

<script>
const API_BASE = 'http://localhost:8081/api'
export default {
  methods: {
    logout() {
      this.$router.push(`${API_BASE}/admin/login`)
    }
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
}
.sidebar {
  width: 200px;
  background-color: #f8f8f8;
  padding: 1rem;
  box-shadow: 2px 0 5px rgba(0,0,0,0.1);
}
.sidebar ul {
  list-style: none;
  padding: 0;
}
.sidebar li {
  margin: 1rem 0;
  cursor: pointer;
  padding: 0.5rem 0.8rem;
  border-radius: 5px;
  transition: background-color 0.3s;
}
.sidebar li:hover {
  background-color: #00bcd4;
  color: white;
}
.main-content {
  flex: 1;
  padding: 1rem;
  background-color: #fff;
  overflow-y: auto;
}
</style>
