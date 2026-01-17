<template>
  <div class="admin-users">
    <h2>用户管理</h2>

    <table class="user-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>姓名</th>
          <th>联系方式</th>
          <th>邮箱</th>
          <th>个性签名</th>
          <th>性别</th>
          <th>头像</th>
          <th>登录状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <template v-for="user in users" :key="user.userId">
          <tr class="user-row" :class="{ expanded: expandedUserId === user.userId }">
            <td>{{ user.userId }}</td>
            <td>{{ user.name }}</td>
            <td>{{ user.contact }}</td>
            <td>{{ user.email }}</td>
            <td class="signature">{{ user.signature || '无' }}</td>
            <td>{{ user.gender }}</td>
            <td>
              <img :src="user.avatar" alt="用户头像" class="avatar" />
            </td>
            <td>
              <span :class="user.logged ? 'online' : 'offline'">
                {{ user.logged ? '在线' : '离线' }}
              </span>
            </td>
            <td>
              <button class="btn-toggle" @click="togglePets(user.userId)">
                {{ expandedUserId === user.userId ? '隐藏宠物' : '查看宠物' }}
              </button>
            </td>
          </tr>

          <tr v-if="expandedUserId === user.userId">
            <td colspan="9" class="pets-cell">
              <div v-if="userPets[user.userId] && userPets[user.userId].length > 0" class="pets-table-wrapper">
                <table class="pets-table">
                  <thead>
                    <tr>
                      <th>宠物名</th>
                      <th>品种</th>
                      <th>性别</th>
                      <th>来源</th>
                      <th>照片</th>
                    </tr>
                  </thead>
                  <tbody>
                    <tr v-for="pet in userPets[user.userId]" :key="pet.userPetId" class="pet-row">
                      <td>{{ pet.name }}</td>
                      <td>{{ pet.breed }}</td>
                      <td>{{ pet.gender }}</td>
                      <td>{{ pet.source === 'shop' ? '该店购买' : '自己拥有' }}</td>
                      <td>
                        <img :src="pet.userPetPhotoUrl" alt="宠物照片" class="pet-photo" />
                      </td>
                    </tr>
                  </tbody>
                </table>
              </div>
              <div v-else class="no-pets-msg">
                该用户暂无宠物
              </div>
            </td>
          </tr>
        </template>
      </tbody>
    </table>
  </div>
</template>

<script>

const API_BASE = 'http://localhost:8081/api'
export default {
  data() {
    return {
      users: [],
      userPets: {},
      expandedUserId: null,
    };
  },
  methods: {
    fetchUsers() {
      fetch(`${API_BASE}/user/all`)
        .then((res) => res.json())
        .then((data) => {
          this.users = data;
        })
        .catch((err) => {
          console.error('获取用户失败：', err);
          alert('获取用户失败');
        });
    },
    togglePets(userId) {
      if (this.expandedUserId === userId) {
        this.expandedUserId = null;
      } else {
        this.expandedUserId = userId;
        if (!this.userPets[userId]) {
          fetch(`${API_BASE}/user/${userId}/pets`)
            .then((res) => res.json())
            .then((data) => {
              this.userPets[userId] = data;
            })
            .catch((err) => {
              console.error('获取用户宠物失败：', err);
              alert('获取用户宠物失败');
            });
        }
      }
    },
  },
  mounted() {
    this.fetchUsers();
  },
};
</script>

<style scoped>
.admin-users {
  padding: 30px 40px;
  background-color: #FFF9F5;
  max-width: 1080px;
  margin: 30px auto;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(163, 181, 201, 0.25);
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

h2 {
  text-align: center;
  color: #D4748C;
  margin-bottom: 24px;
  font-weight: 700;
  font-size: 2rem;
  letter-spacing: 1px;
}

.user-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 14px;
  table-layout: fixed;
}

.user-table thead th {
  background-color: #ffe3e3;
  color: #cd5e7a;
  font-weight: 700;
  padding: 14px 12px;
  border-radius: 12px;
  text-align: center;
  user-select: none;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.user-table tbody td {
  background: white;
  padding: 14px 12px;
  text-align: center;
  vertical-align: middle;
  border-radius: 12px;
  font-size: 14px;
  color: #35424A;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.online {
  color: #2e7d32;
  font-weight: 700;
}

.offline {
  color: #a3a3a3;
  font-style: italic;
}

.btn-toggle {
  background-color: #A1E3C7;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s ease;
  user-select: none;
}

.btn-toggle:hover {
  background-color: #7ad3ae;
}

.pets-cell {
  padding: 0 !important;
  border: none;
}

.pets-table-wrapper {
  overflow-x: auto;
  padding: 12px 20px;
}

.pets-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 10px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 8px 20px rgba(163, 181, 201, 0.25);
  table-layout: fixed;
}

.pets-table thead th {
  background-color: #ffe3e3;
  color: #cd5e7a;
  font-weight: 700;
  padding: 14px 12px;
  border-radius: 12px;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pets-table tbody td {
  background: white;
  padding: 14px 12px;
  text-align: center;
  vertical-align: middle;
  border-radius: 12px;
  font-size: 14px;
  color: #35424A;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pet-photo {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.no-pets-msg {
  padding: 20px 0;
  font-style: italic;
  color: #888;
  text-align: center;
  font-weight: 600;
}

.signature {
  max-width: 140px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
