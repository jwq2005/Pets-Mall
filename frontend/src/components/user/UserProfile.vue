<template>
  <div class="user-page" v-if="userLoggedIn">
    <header class="user-header">
      <h1>👤 个人信息</h1>
    </header>

    <section class="user-main">
<aside class="user-left">
  <div class="avatar-wrapper">
    <img :src="user.avatar || defaultAvatar" class="avatar" />
    <label class="upload-btn">
      更换头像
      <input type="file" @change="handleAvatarUpload" hidden />
    </label>
  </div>

  <div class="pet-list" v-if="myPets.length">
    <h3>🐾 我的宠物</h3>
    <div class="pet-grid-left">
      <div v-for="(p, index) in myPets" :key="index" class="pet-card" style="position: relative;">
  <label class="upload-btn" style="position: absolute; top: 8px; left: 8px; padding: 4px 10px; font-size: 12px;">
    上传图片
    <input type="file" @change="e => handlePetImageUpload(e, p)" hidden />
  </label>
  
  <img :src="p.photoUrl || petFallback" class="pet-img" />
  <div class="pet-info">
    <p><strong>{{ p.name }}</strong></p>
    <p class="small-text"> {{ p.breed }} | {{ p.gender }}</p>
    <p class="source-tag">{{ p.source === 'shop' ? '商城购买' : '自行添加' }}</p>
    <button class="delete-btn" @click="confirmDelete(p)">🗑 删除</button>
  </div>
  </div>
</div>
</div>

  <div class="add-pet-form">
    <h3>➕ 添加新宠物</h3>
    <div class="pet-form">
      <input v-model="newPet.name" placeholder="名字" />
      <input v-model="newPet.breed" placeholder="品种" />
      <select v-model="newPet.gender">
        <option value="">选择性别</option>
        <option>雄</option>
        <option>雌</option>
      </select>
      <input v-model="newPet.photoUrl" placeholder="图片地址（可选）" />

  <label class="upload-btn" style="margin-bottom: 10px;">
    上传图片
    <input type="file" @change="handleNewPetImageUpload" hidden />
  </label>

      <button @click="addMyPet" class="btn success">🐾 添加</button>
    </div>
  </div>
</aside>


      <div class="user-right">

        <form @submit.prevent="saveProfile" class="profile-form">
          <div class="form-group">
            <label>ID</label>
            <input v-model="user.userId" disabled />
          </div>
          <div class="form-group">
            <label>用户名</label>
            <input v-model="user.name" required />
          </div>
          <div class="form-group">
            <label>邮箱</label>
            <input type="email" v-model="user.email" required />
          </div>
          <div class="form-group">
            <label>联系方式</label>
            <input v-model="user.contact" />
          </div>
          <div class="form-group">
            <label>性别</label>
            <select v-model="user.gender">
              <option value="">请选择</option>
              <option>男</option>
              <option>女</option>
              <option>其他</option>
            </select>
          </div>
          <div class="form-group">
            <label>个性签名</label>
            <input v-model="user.signature" placeholder="例如：每天都在被雪球黏住～" />
          </div>

          <div class="btns">
            <button type="submit" class="btn primary">保存</button>
            <button type="button" class="btn danger" @click="logout">退出登录</button>
          </div>
        </form>

      </div>
    </section>
  </div>


  <LoginPrompt :visible="!userLoggedIn && showLoginPrompt" @close="showLoginPrompt = false" />
</template>

<script>
import axios from 'axios'
import LoginPrompt from '@/components/LoginPrompt.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  components: { LoginPrompt },
  data() {
    return {
      userLoggedIn: false,
      showLoginPrompt: false,
      user: {
        userId: '',
        avatar: '',
        name: '',
        email: '',
        contact: '',
        gender: '',
        signature: '',
        createdAt: ''
      },
      pet: {
        name: '',
        breed: '',
        gender: '',
        image: ''
      },
      myPets: [], 
      newPet: {
        name: '',
        breed: '',
        gender: '',
        userPhotoUrl: ''
      },
      defaultAvatar: 'https://via.placeholder.com/100',
      petFallback: 'https://place-puppy.com/100x100'
    }
  },
  created() {
    this.checkLogin()
    this.loadMyPets()
  },
  methods: {
    async checkLogin() {
      try {
        const res = await axios.get(`${API_BASE}/user/current`)
        if (res.status === 200) {
          this.userLoggedIn = true
          this.user = res.data
          if (this.user.pet) {
            this.pet = this.user.pet
          }
        } else {
          this.userLoggedIn = false
          this.showLoginPrompt = true
        }
      } catch (error) {
        this.userLoggedIn = false
        this.showLoginPrompt = true
      }
    },

    async loadMyPets() {
      try {
        const res = await axios.get(`${API_BASE}/user`)
        this.myPets = res.data
      } catch (e) {
        console.error('加载我的宠物失败', e)
      }
    },

    async addMyPet() {
      try {
        await axios.post(`${API_BASE}/user/add`, this.newPet)
        alert('宠物添加成功！')
        this.newPet = { name: '', breed: '', gender: '', userPhotoUrl: '' }
        this.loadMyPets()
      } catch (error) {
        alert('添加失败')
      }
    },

    async saveProfile() {
      if (!this.user.userId) {
        alert('用户ID不存在，无法保存')
        return
      }
      try {
        const payload = {
          ...this.user,
          avatar: this.user.avatar
        }
        await axios.put(`${API_BASE}/user/${this.user.userId}`, payload)
        alert('保存成功！')
      } catch (error) {
        console.error('保存出错：', error)
        alert('保存失败，请稍后重试')
      }
    },

    handleAvatarUpload(e) {
      const file = e.target.files[0]
      if (file) {
        const reader = new FileReader()
        reader.onload = () => {
          this.user.avatar = reader.result
        }
        reader.readAsDataURL(file)
      }
    },

    async logout() {
      if (!this.user.userId) {
        alert('用户ID不存在，无法退出登录')
        return
      }
      try {
        await axios.post(`${API_BASE}/user/logout/${this.user.userId}`)
        this.userLoggedIn = false
        this.showLoginPrompt = true
        alert('已退出登录')
        this.$router.push('/')
      } catch (error) {
        alert('退出登录失败')
      }
    },


    confirmDelete(pet) {
  if (confirm(`确定要删除宠物 "${pet.name}" 吗？此操作不可恢复。`)) {
    this.deletePet(pet.id || pet.userPetId)
  }
},

async deletePet(userPetId) {
  try {
    await axios.delete(`${API_BASE}/user/pet/${userPetId}`)
    this.myPets = this.myPets.filter(p => (p.id || p.userPetId) !== userPetId)
    alert('删除成功')
  } catch (error) {
    console.error('删除失败', error)
    alert('删除失败，请稍后重试')
  }
},

 async handlePetImageUpload(e, pet) {
  const file = e.target.files[0];
  if (!file) return;

  const reader = new FileReader();
  reader.onload = async () => {
    const base64Image = reader.result;
    try {
      await axios.put(
        `${API_BASE}/user/pet/${pet.userPetId}/photo`,
        { userPetPhotoUrl: base64Image },
        { headers: { 'Content-Type': 'application/json' } }
      );
      pet.photoUrl = base64Image;
      alert('宠物图片更新成功');
    } catch (error) {
      console.error('上传失败：', error);
      alert('上传失败，请稍后重试');
    }
  };
  reader.readAsDataURL(file);
},

  handleNewPetImageUpload(e) {
  const file = e.target.files[0];
  if (!file) return;

  const reader = new FileReader();
  reader.onload = () => {
    const base64Image = reader.result;
    this.newPet.userPhotoUrl = base64Image;
    this.newPet.photoUrl = base64Image;
  };
  reader.readAsDataURL(file);
}



  }
}
</script>


<style scoped>
.user-page {
  min-height: 100vh;
  background: linear-gradient(to right, #f0f8ff, #d0f7e5);
  display: flex;
  flex-direction: column;
}

.user-header {
  padding: 30px;
  background-color: #00bcd4;
  text-align: center;
  color: white;
  font-size: 24px;
  box-shadow: 0 4px 8px rgba(0, 188, 212, 0.3);
}

.user-main {
  flex: 1;
  display: flex;
  padding: 40px;
  gap: 40px;
}

.user-left {
  width: 35%;
  padding-right: 1rem;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.avatar-wrapper {
  text-align: center;
  margin-bottom: 30px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  border: 3px solid #00bcd4;
  object-fit: cover;
  margin-bottom: 10px;
}

.pet-card {
  background: #fff;
  border-radius: 12px;
  padding: 15px;
  text-align: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  width: 100%;
}

.pet-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 10px;
}

.user-right {
  flex: 1;
  background: #fff;
  padding: 30px 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
}

.profile-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group label {
  margin-bottom: 6px;
  font-weight: bold;
  color: #444;
}

input, select {
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 16px;
  transition: 0.3s ease;
}

input:focus, select:focus {
  outline: none;
  border-color: #00bcd4;
  box-shadow: 0 0 5px rgba(0, 188, 212, 0.4);
}

.btns {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  gap: 15px;
}

.btn {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  color: white;
  cursor: pointer;
}

.primary {
  background-color: #00bcd4;
}

.primary:hover {
  background-color: #0097a7;
}

.danger {
  background-color: #f44336;
}

.danger:hover {
  background-color: #c62828;
}

.my-pets {
  margin-top: 40px;
  border-top: 1px solid #ccc;
  padding-top: 20px;
}
.pet-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
  margin-top: 10px;
}
.pet-card img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 10px;
}
.source-tag {
  font-size: 12px;
  color: #888;
}
.pet-form {
  display: grid;
  gap: 10px;
  margin-top: 10px;
  max-width: 400px;
}
.pet-form input {
  padding: 6px;
  border: 1px solid #aaa;
  border-radius: 6px;
}
.pet-form button {
  background-color: #28a745;
  color: white;
  padding: 8px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
}

.add-pet-form {
  background: #f9f9f9;
  padding: 0.75rem;
  border-radius: 6px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.05);
}

.add-pet-form input,
.add-pet-form select {
  width: 100%;
  margin-bottom: 0.5rem;
  padding: 0.4rem;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.upload-btn {
  cursor: pointer;
  display: inline-block;
  padding: 8px 20px;
  font-weight: 600;
  color: #00bcd4;
  border: 2px solid #00bcd4;
  border-radius: 20px;
  transition: all 0.3s ease;
  user-select: none;
  background-color: white;
  box-shadow: 0 0 5px rgba(0, 188, 212, 0.3);
  font-size: 14px;
}

.upload-btn:hover {
  background-color: #00bcd4;
  color: white;
  box-shadow: 0 0 12px rgba(0, 188, 212, 0.8);
}

.pet-grid-left {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(120px, 1fr));
  gap: 16px;
}

.pet-card {
  background: #fff;
  border-radius: 12px;
  padding: 12px;
  text-align: center;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s ease;
}
.pet-card:hover {
  transform: translateY(-4px);
}

.pet-img {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 8px;
  border: 2px solid #eee;
}

.pet-card .pet-info {
  text-align: center;
}

.small-text {
  font-size: 13px;
  color: #555;
  margin: 4px 0;
}

.source-tag {
  font-size: 12px;
  color: #888;
  margin-top: 4px;
}

.add-pet-form {
  background: #f4faff;
  padding: 16px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  margin-top: 1rem;
}

.add-pet-form h3 {
  margin-bottom: 10px;
  font-size: 16px;
  color: #00bcd4;
}

.pet-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.pet-form input,
.pet-form select {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 8px;
  font-size: 14px;
}

.pet-form button {
  background-color: #00bcd4;
  color: white;
  font-weight: bold;
  padding: 10px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: 0.3s ease;
}

.pet-form button:hover {
  background-color: #0097a7;
}


.delete-btn {
  margin-top: 6px;
  padding: 5px 10px;
  font-size: 13px;
  background-color: #f44336;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: 0.2s ease;
}
.delete-btn:hover {
  background-color: #c62828;
}


</style>
