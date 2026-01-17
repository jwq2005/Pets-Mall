<template>
  <div class="login-container">
    <div class="login-box">
      <h2>🔐 管理员登录</h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input v-model="username" type="text" placeholder="请输入用户名" required />
        </div>
        <div class="form-group">
          <label>密码</label>
          <input v-model="password" type="password" placeholder="请输入密码" required />
        </div>
        <button type="submit" class="btn primary">登录</button>
      </form>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

const API_BASE = 'http://localhost:8081/api'

export default {
  data() {
    return {
      username: '',
      password: ''
    }
  },
  methods: {
    async handleLogin() {
      if (!this.username || !this.password) {
        alert('请输入用户名和密码');
        return;
      }

      try {
        const res = await axios.post(`${API_BASE}/admin/login`, {
          adminname: this.username,
          password: this.password
        });

        if (res.data.code === 0) {
          alert(`欢迎管理员 ${res.data.data.adminName} 登录成功！`);
          localStorage.setItem('adminInfo', JSON.stringify(res.data.data));
          this.$router.push('/admin/dashboard');
        } else {
          alert('用户名或密码错误');
        }

      } catch (error) {
        console.error('登录失败：', error);
        alert('服务器异常，请稍后重试');
      }
    }
  }
}
</script>


<style scoped>
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background: linear-gradient(to right, #f8f9fa, #e0f7fa);
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
}

.login-box {
  background: white;
  padding: 40px 30px;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 400px;
  text-align: center;
}

h2 {
  margin-bottom: 24px;
  color: #333;
  font-size: 22px;
}

form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

label {
  text-align: left;
  font-size: 14px;
  color: #555;
}

input {
  width: 100%;
  padding: 10px 12px;
  margin-top: 6px;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s;
}

input:focus {
  outline: none;
  border-color: #00bcd4;
  box-shadow: 0 0 0 2px rgba(0, 188, 212, 0.2);
}

button {
  background-color: #00bcd4;
  color: white;
  border: none;
  padding: 12px;
  font-size: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
}

button:hover {
  background-color: #0097a7;
}
</style>

