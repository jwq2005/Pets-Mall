<template>
  <div>
    <h1 class="page-title">欢迎来到宠物商城</h1>
  </div>

  <div class="home-container">
    <aside class="sidebar">
      <router-link to="/user/wiki" class="nav-item">🐾 宠物百科</router-link>
      <router-link to="/user/shop" class="nav-item"> 🛍  商城</router-link>
      <router-link to="/user/services" class="nav-item">📝 服务预约</router-link>
      <router-link to="/user/orders" class="nav-item">📦 我的订单</router-link>
      <router-link to="/user/bookings" class="nav-item">📅 我的预约</router-link>
      <router-link to="/user/profile" class="nav-item">🙋 个人信息</router-link>
    </aside>

    <main class="content">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.home-container {
  display: flex;
  height: 100vh;
  background-color: #f7f8fa;
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
}

.sidebar {
  width: 200px;
  background-color: #c8efe0; 
  border-right: 1px solid #ddd;
  display: flex;
  flex-direction: column;
  padding-top: 20px;
}

.nav-item {
  padding: 15px 20px;
  text-decoration: none;
  color: #6F4E37; 
  font-weight: 500;
  border-bottom: 1px solid #b2d8b2; 
  transition: background-color 0.3s, color 0.3s;
}

.nav-item:hover {
  background-color: #a4e9ce;
  color: #4b3326; 
}

.router-link-exact-active {
  border-left-color: #0d6efd;
  background-color: #d0e2ff;
  font-weight: 700;
  color: #0b5ed7;
}

.content {
  flex: 1;
  margin: 20px;
  padding: 30px 40px;
  background-image: url('@/assets/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  border-radius: 15px;
  box-shadow: 0 8px 24px rgba(0,0,0,0.1);
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}

.page-title {
  font-size: 2.8rem;
  color: #6F4E37;
  font-weight: 700;
  text-align: center;
  margin: 20px 0 10px;

  width: fit-content;
  margin-left: auto;
  margin-right: auto;
  padding-bottom: 8px;
}

.content h1 {
  font-size: 2.2rem;
  color: #6F4E37;
  margin-bottom: 25px;
  font-weight: 700;
  border-bottom: 3px solid #6F4E37;
  padding-bottom: 8px;
  width: fit-content;
}
</style>
