<template>
  <div class="login-container">
    <div class="login-box">
      <h2>🐾 用户登录</h2>
      <form @submit.prevent="handleLogin">
        <label>
          用户名
          <input v-model="name" placeholder="请输入用户名" required />
        </label>
        <label>
          密码
          <input type="password" v-model="password" placeholder="请输入密码" required />
        </label>
        <button type="submit" :disabled="loading">
          {{ loading ? '登录中...' : '登录' }}
        </button>
      </form>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

const API_BASE = 'http://localhost:8081/api'

export default {
  data() {
    return {
      name: '',
      password: '',
      loading: false
    }
  },
  methods: {
    async handleLogin() {
      if (!this.name || !this.password) {
        alert('请填写用户名和密码');
        return;
      }
      this.loading = true;
      try {
        const res = await axios.post(`${API_BASE}/user/login`, {
          name: this.name,
          password: this.password
        },
        {
        headers: {
          'Content-Type': 'application/json'
        }
      }
      );

        if (res.data && res.data.success) {
          alert(res.data.message || '登录成功！');

          const redirectPath = this.$route.query.redirect || '/';
          this.$router.push(redirectPath);
        } else {
          alert(res.data.message || '用户名或密码错误');
        }
      } catch (error) {
        console.error(error);
        alert('请求失败，请检查网络或稍后再试');
      } finally {
        this.loading = false;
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

button:disabled {
  background-color: #80cbc4;
  cursor: not-allowed;
}

button:hover:not(:disabled) {
  background-color: #0097a7;
}
</style>
