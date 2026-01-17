<template>
  <div>
    <header class="header">
      <div class="left-nav">
        <router-link
          v-if="!showLoginModal"
          @click.prevent="goBack"
          class="nav-link back-link"
          to="#"
        >
          ⬅ 返回
        </router-link>
      </div>

      <div class="center-nav">
        <router-link to="/" class="nav-link">🏠 首页</router-link>
        <router-link to="/user/login" class="nav-link">👤 用户登录</router-link>
        <router-link to="/register/user" class="nav-link">📝 用户注册</router-link>
        <router-link to="/login/admin" class="nav-link">🛡 管理员登录</router-link>
      </div>
    </header>

    <router-view :show-login="showLogin" />
  </div>
</template>

<script>

const API_BASE = 'http://localhost:8081/api'

export default {
  data() {
    return {
      showLoginModal: false
    };
  },
  methods: {
    goBack() {
      if (this.showLoginModal) {
        this.closeLoginModal();
      } else {
        this.$router.back();
      }
    },
    showLogin() {
      this.showLoginModal = true;
    },
    closeLoginModal() {
      this.showLoginModal = false;
    },
    logoutAllUsersBeforeUnload() {
      try {
        const xhr = new XMLHttpRequest();
        xhr.open("PUT", `${API_BASE}/user/logoutAll`, false);
        xhr.send();
        localStorage.removeItem("userId");
        localStorage.removeItem("isLoggedIn");
      } catch (error) {
        console.error("网页关闭时登出失败：", error);
      }
    }
  },
  mounted() {
    window.addEventListener("unload", () => {
      navigator.sendBeacon(`${API_BASE}/user/logoutAll`);
    });
  }
};
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 24px;
  background-color: #c8efe0; 
  border-bottom: 2px solid #a4e9ce;
  box-shadow: 0 4px 8px rgba(0,0,0,0.05);
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
}

.left-nav {
  display: flex;
  align-items: center;
}

.center-nav {
  display: flex;
  gap: 18px;
  align-items: center;
  flex-wrap: wrap;
}

.nav-link {
  color: #6F4E37; 
  text-decoration: none;
  font-weight: 600;
  padding: 6px 12px;
  border-radius: 8px;
  transition: background-color 0.2s, color 0.2s;
}

.nav-link:hover {
  background-color: #a4e9ce;
  color: #4b3326;
}

.back-link {
  font-size: 14px;
  background-color: #f9f5ef;
  border: 1px solid #c8efe0;
  padding: 5px 10px;
  border-radius: 8px;
  color: #4b3326;
}

.back-link:hover {
  background-color: #e3f8f2;
  color: #333;
}
</style>
