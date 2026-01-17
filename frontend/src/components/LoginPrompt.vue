<template>
  <div class="overlay" v-if="visible">
    <div class="modal">
      <button class="close-btn" @click="$emit('close')">×</button>
      <h2 class="title">请先登录</h2>
      <p class="message">登录后即可访问此功能哦～</p>
      <div class="actions">
        <router-link to="/user/login">
          <button class="btn login">🐾 登录</button>
        </router-link>
        <router-link to="/register/user">
          <button class="btn register">📝 注册</button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  props: {
    visible: {
      type: Boolean,
      required: true
    }
  }
}
</script>

<style scoped>
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal {
  background: #fff;
  padding: 30px 25px;
  border-radius: 16px;
  width: 320px;
  text-align: center;
  box-shadow: 0 12px 28px rgba(0, 0, 0, 0.15);
  border: 3px solid #c8efe0;
  position: relative;
  animation: popup 0.25s ease-out;
}

@keyframes popup {
  from {
    transform: scale(0.95);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.close-btn {
  position: absolute;
  top: 10px;
  right: 14px;
  font-size: 20px;
  background: none;
  border: none;
  cursor: pointer;
  color: #6f4e37;
}

.title {
  color: #6f4e37;
  font-size: 20px;
  margin-bottom: 10px;
  font-weight: bold;
}

.message {
  font-size: 14px;
  color: #6f4e37;
  margin-bottom: 20px;
}

.actions {
  display: flex;
  justify-content: space-around;
  gap: 12px;
}

.btn {
  padding: 8px 16px;
  font-size: 14px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  font-weight: 500;
  transition: background 0.2s ease;
}

.btn.login {
  background: #c8efe0;
  color: #4b3326;
}
.btn.login:hover {
  background: #a4e9ce;
}

.btn.register {
  background: #f9d3a1;
  color: #4b3326;
}
.btn.register:hover {
  background: #f7c58b;
}
</style>
