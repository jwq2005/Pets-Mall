<template>
  <div class="filters-panel">
    <div class="filter-group">
      <div class="filter-right">
        <label>
          价格区间：
          <select v-model="filters.priceRange">
            <option value="">全部</option>
            <option value="0-500">0 - 500</option>
            <option value="500-1000">500 - 1000</option>
            <option value="1000+">1000 以上</option>
          </select>
        </label>

        <label>
          性别：
          <select v-model="filters.gender">
            <option value="">全部</option>
            <option value="雄">雄性</option>
            <option value="雌">雌性</option>
          </select>
        </label>

        <label>
          售出状态：
          <select v-model="filters.isSold">
            <option value="">全部</option>
            <option :value="true">已售出</option>
            <option :value="false">未售出</option>
          </select>
        </label>

        <button class="clear-btn" @click="clearFilters">清空筛选</button>
      </div>
    </div>

    <div class="pet-list">
      <div class="pet-card" v-for="pet in filteredPets" :key="pet.petId">
        <img :src="pet.photoUrl" :alt="pet.name" />
        <h3>{{ pet.name }}</h3>
        <p>性别：{{ pet.gender === 'male' ? '雄性' : pet.gender === 'female' ? '雌性' : pet.gender }}</p>
        <p>价格：¥{{ pet.price }}</p>
        <p v-if="pet.isSold" class="sold">已售出</p>
        <button :disabled="pet.isSold" @click="handleBuy(pet)">
          {{ pet.isSold ? '已售出' : '购买' }}
        </button>
      </div>
      <p v-if="filteredPets.length === 0" class="empty-text">暂无符合条件的宠物</p>
    </div>

    <LoginPrompt :visible="!loggedIn && showPrompt" @close="showPrompt = false" />

    <PurchaseModal
      :visible="paymentVisible"
      :price="currentPetToBuy?.price || 0"
      :petId="currentPetToBuy?.petId || null"
      @close="onPaymentClose"
      @paid="onPaymentSuccess"
    />
  </div>
</template>

<script>
import axios from 'axios'
import LoginPrompt from '../LoginPrompt.vue'
import PurchaseModal from './PurchaseModal.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  components: {
    LoginPrompt,
    PurchaseModal
  },
  data() {
    return {
      pets: [],
      filters: {
        priceRange: '',
        gender: '',
        isSold: ''
      },
      showPrompt: false,
      loggedIn: false,
      paymentVisible: false,
      currentPetToBuy: null
    }
  },
  computed: {
    filteredPets() {
      return this.pets.filter(pet => {
        const price = Number(pet.price)

        if (this.filters.priceRange) {
          if (this.filters.priceRange === '0-500' && (price < 0 || price > 500)) return false
          if (this.filters.priceRange === '500-1000' && (price < 500 || price > 1000)) return false
          if (this.filters.priceRange === '1000+' && price <= 1000) return false
        }

        if (this.filters.gender && pet.gender !== this.filters.gender) return false
        if (this.filters.isSold !== '' && pet.isSold !== this.filters.isSold) return false

        return true
      })
    }
  },
  mounted() {
    this.fetchPets()
  },
  methods: {
    async fetchPets() {
      try {
        const res = await axios.get(`${API_BASE}/pets`)
        this.pets = res.data
      } catch {
        alert('加载宠物列表失败')
      }
    },
    async handleBuy(pet) {
      try {
        const res = await axios.get(`${API_BASE}/user/logged-in`)
        if (res.data.loggedIn) {
          this.currentPetToBuy = pet
          this.paymentVisible = true
        } else {
          this.showPrompt = true
        }
      } catch {
        alert('购买失败')
      }
    },
    onPaymentClose() {
      this.paymentVisible = false
      this.currentPetToBuy = null
    },
    async onPaymentSuccess() {
      this.paymentVisible = false
      this.currentPetToBuy = null
      await this.fetchPets()
    },
    clearFilters() {
      this.filters = {
        priceRange: '',
        gender: '',
        isSold: ''
      }
    }
  }
}
</script>

<style scoped>
.filters-panel {
  background: #f0fdf4;
  padding: 15px 5vw;
  border-bottom: 2px solid #c8efe0;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.03);
  font-family: 'Segoe UI', sans-serif;
}

.filter-group {
  display: flex;
  justify-content: flex-end;
}

.filter-right {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.filter-right label {
  font-size: 0.95rem;
  color: #333;
  display: flex;
  flex-direction: column;
}

.filter-right select {
  margin-top: 5px;
  padding: 6px 10px;
  border-radius: 6px;
  border: 1px solid #ccc;
  font-size: 0.9rem;
  min-width: 110px;
}

.clear-btn {
  padding: 8px 16px;
  background-color: #4caf50;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.3s;
  font-weight: bold;
  margin-top: 22px;
}

.clear-btn:hover {
  background-color: #d32f2f;
}

.pet-list {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 30px;
  padding: 40px 5vw;
  background: linear-gradient(to right, #e0f7fa, #f1f8e9);
  min-height: 100vh;
}

.pet-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.05);
  border: 1px solid #c8efe0;
  padding: 15px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  transition: 0.3s;
}

.pet-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.pet-card img {
  width: 100%;
  height: 160px;
  object-fit: cover;
  border-radius: 12px;
  margin-bottom: 15px;
}

.pet-card h3 {
  font-size: 1.2rem;
  color: #4e342e;
  margin-bottom: 6px;
}

.pet-card p {
  font-size: 0.9rem;
  color: #555;
  margin: 4px 0;
}

.pet-card p.sold {
  color: red;
  font-weight: 600;
}

.empty-text {
  text-align: center;
  margin-top: 20px;
  font-size: 1rem;
  color: #777;
}

button {
  margin-top: auto;
  padding: 8px 14px;
  border: none;
  background: #4caf50;
  color: white;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
  transition: background 0.3s;
  width: 100%;
}

button:hover:not(:disabled) {
  background: #388e3c;
}

button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
</style>
