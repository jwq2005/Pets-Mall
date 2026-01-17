<template>
  <div class="shop-page">
    <h1>🐶 宠物商城</h1>

    <div class="filters-panel">
      <div class="filter-group">
        <div class="filter-right">
          <label>
            类别：
            <select v-model="filters.category">
              <option value="">全部</option>
              <option v-for="cat in uniqueCategories" :key="cat" :value="cat">{{ cat }}</option>
            </select>
          </label>

          <label>
            价格区间：
            <select v-model="filters.priceRange">
              <option value="">全部</option>
              <option value="0-50">0 - 50</option>
              <option value="50-100">50 - 100</option>
              <option value="100+">100 以上</option>
            </select>
          </label>

          <button class="clear-btn" @click="clearFilters">清空筛选</button>
        </div>
      </div>
    </div>

    <div class="product-grid">
      <div class="product-card" v-for="(item, index) in filteredProducts" :key="index">
        <img :src="item.photoUrl" class="product-img" />
        <div class="product-info">
          <h2>{{ item.name }}</h2>
          <p>{{ item.description }}</p>
          <p class="price">￥{{ item.price }}</p>
          <p>剩余库存：{{ item.stock }}</p>
          <button 
            @click="buy(item)" 
            :disabled="item.stock <= 0">
            {{ item.stock > 0 ? '立即购买' : '已售罄' }}
          </button>
        </div>
      </div>
      <p v-if="filteredProducts.length === 0" style="text-align:center; margin-top:20px;">
        暂无符合条件的商品
      </p>
    </div>

    <div v-if="showBuyDialog" class="modal">
      <h3>购买：{{ selectedProduct.name }}</h3>
      <label>
        数量：
        <input type="number" v-model.number="buyQuantity" min="1" :max="selectedProduct.stock" />
      </label>
      <label>
        地址：
        <input type="text" v-model="buyAddress" placeholder="请输入收货地址（必填）" />
      </label>
      <div class="modal-btns">
        <button @click="confirmPurchase">确认购买</button>
        <button @click="showBuyDialog = false">取消</button>
      </div>
    </div>

    <LoginPrompt :visible="!loggedIn && showPrompt" @close="showPrompt = false" />
  </div>
</template>

<script>
import axios from 'axios'
import LoginPrompt from '@/components/LoginPrompt.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  name: 'Shop',
  components: { LoginPrompt },
  data() {
    return {
      showPrompt: false,
      products: [],
      showBuyDialog: false,
      selectedProduct: null,
      buyQuantity: 1,
      buyAddress: '',
      loggedIn: false,
      userId: null,
      filters: {
        category: '',
        priceRange: ''
      }
    }
  },
  computed: {
    uniqueCategories() {
      const categories = this.products.map(p => p.category).filter(c => c)
      return [...new Set(categories)]
    },
    filteredProducts() {
      return this.products.filter(product => {
        const price = Number(product.price)
        if (this.filters.category && product.category !== this.filters.category) return false
        if (this.filters.priceRange) {
          if (this.filters.priceRange === '0-50' && (price < 0 || price > 50)) return false
          if (this.filters.priceRange === '50-100' && (price <= 50 || price > 100)) return false
          if (this.filters.priceRange === '100+' && price <= 100) return false
        }
        return true
      })
    }
  },
  created() {
    this.checkLogin()
    this.fetchProducts()
  },
  methods: {
    clearFilters() {
      this.filters = {
        category: '',
        priceRange: ''
      }
    },
    async checkLogin() {
      try {
        const res = await axios.get(`${API_BASE}/user/logged-in`)
        this.loggedIn = res.data.loggedIn
        if (this.loggedIn) {
          const userRes = await axios.get(`${API_BASE}/user/current`)
          this.userId = userRes.data.userId
        }
      } catch {
        this.loggedIn = false
      }
    },
    async fetchProducts() {
      try {
        const res = await axios.get(`${API_BASE}/shop/items`)
        this.products = res.data
      } catch (e) {
        alert('加载商品失败')
      }
    },
    buy(item) {
      if (!this.loggedIn) {
        this.showPrompt = true
        return
      }
      this.selectedProduct = item
      this.buyQuantity = 1
      this.buyAddress = ''
      this.showBuyDialog = true
    },
    async confirmPurchase() {
      if (!this.selectedProduct) return
      if (this.buyQuantity < 1) {
        alert('购买数量必须至少为1')
        return
      }

      try {
        await axios.post(`${API_BASE}/orders`, {
          userId: this.userId,
          shopId: this.selectedProduct.shopId,
          quantity: this.buyQuantity,
          address: this.buyAddress
        })

        alert(`成功购买 ${this.selectedProduct.name} x${this.buyQuantity}`)
        this.showBuyDialog = false

 
        await this.fetchProducts()
      } catch (error) {
        alert(error.response?.data || '购买失败，请稍后重试')
        console.error(error)
      }
    }
  }
}
</script>

<style scoped>
.shop-page {
  padding: 40px 5vw;
  background: linear-gradient(to right, #e0f7fa, #f1f8e9);
  min-height: 100vh;
  font-family: 'Segoe UI', sans-serif;
}

.shop-page h1 {
  font-size: 2.5rem;
  text-align: center;
  color: #00796b;
  margin-bottom: 40px;
}

.filters-panel {
  background: #f0fdf4;
  padding: 15px 5vw;
  border-bottom: 2px solid #c8efe0;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.03);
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

.product-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
  gap: 30px;
}

.product-card {
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  transition: 0.3s;
  border: 1px solid #c8efe0;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.product-img {
  width: 100%;
  height: 180px;
  object-fit: cover;
  background-color: #f0f0f0;
}

.product-info {
  padding: 15px 20px;
  text-align: center;
}

.product-info h2 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #4e342e;
}

.product-info p {
  font-size: 14px;
  color: #555;
  margin-bottom: 6px;
}

.price {
  font-weight: bold;
  color: #e53935;
  font-size: 16px;
}

.product-info button {
  margin-top: 10px;
  padding: 8px 14px;
  border: none;
  background: #4caf50;
  color: white;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 500;
}

.product-info button:hover {
  background: #388e3c;
}

.product-info button:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.modal {
  position: fixed;
  top: 50%;
  left: 50%;
  width: 360px;
  max-width: 90vw;
  background: #fff;
  border-radius: 14px;
  padding: 30px 25px;
  box-shadow: 0 14px 40px rgba(0, 0, 0, 0.15);
  transform: translate(-50%, -50%);
  z-index: 1000;
  animation: popIn 0.25s ease forwards;
}

@keyframes popIn {
  from {
    opacity: 0;
    transform: translate(-50%, -60%) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%) scale(1);
  }
}

.modal label {
  display: block;
  margin-bottom: 18px;
  font-weight: 600;
  color: #333;
  font-size: 16px;
}

.modal input[type="number"],
.modal input[type="text"] {
  width: 100%;
  padding: 9px 12px;
  margin-top: 6px;
  border: 1.8px solid #4caf50;
  border-radius: 8px;
  font-size: 15px;
  outline: none;
  transition: border-color 0.3s ease;
}

.modal input[type="number"]:focus,
.modal input[type="text"]:focus {
  border-color: #388e3c;
  box-shadow: 0 0 8px rgba(72, 168, 93, 0.4);
}

.modal-btns {
  margin-top: 25px;
  display: flex;
  justify-content: space-between;
  gap: 20px;
}

.modal-btns button {
  flex: 1;
  padding: 11px 0;
  font-size: 17px;
  font-weight: 700;
  border-radius: 10px;
  border: none;
  cursor: pointer;
  transition: background-color 0.3s ease;
  user-select: none;
}

.modal-btns button:first-child {
  background-color: #4caf50;
  color: white;
}

.modal-btns button:first-child:hover {
  background-color: #388e3c;
}

.modal-btns button:last-child {
  background-color: #eee;
  color: #555;
}

.modal-btns button:last-child:hover {
  background-color: #ccc;
}
</style>
