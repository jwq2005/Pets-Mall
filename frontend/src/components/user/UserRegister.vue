<template>
  <div class="register-container">
    <div class="register-box">
      <h2>📝 用户注册</h2>
      <form @submit.prevent="handleRegister">
        <label>
          用户名
          <input v-model="name" placeholder="请输入用户名" required />
        </label>
        <label>
          密码
          <input type="password" v-model="password" placeholder="请输入密码" required />
        </label>
        <label>
          邮箱
          <input type="email" v-model="email" placeholder="请输入邮箱" required />
        </label>
        <label>
          联系方式
          <input v-model="contact" placeholder="请输入手机号或微信号" required />
        </label>
        <button type="submit" :disabled="loading">
          {{ loading ? '注册中...' : '注册' }}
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
      email: '',
      contact: '',
      loading: false
    }
  },
  methods: {
    async handleRegister() {
      if (!this.name || !this.password || !this.email || !this.contact) {
        alert('请填写所有字段')
        return
      }

      this.loading = true
      try {
        const res = await axios.post(`${API_BASE}/user/register`, {
          name: this.name,
          password: this.password,
          email: this.email,
          contact: this.contact
        })

        if (res.data && res.data.success) {
          alert('注册成功！请登录。')
          this.$router.push('/')
        } else {
          alert(res.data.message || '注册失败，请重试')
        }
      } catch (error) {
        const msg = error?.response?.data?.message || '请求失败，请检查网络或稍后再试'
        alert(msg)
        console.error(error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(to right, #f8f9fa, #e0f7fa);
  padding: 20px;
  box-sizing: border-box;
}

.register-box {
  background: white;
  padding: 40px 30px;
  border-radius: 16px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.1);
  width: 100%;
  max-width: 420px;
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
  transition: border-color 0.3s, box-shadow 0.3s;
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
