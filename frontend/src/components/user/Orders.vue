<template>
  <div class="orders-page">
    <h1 class="page-title">📦 我的订单</h1>

    <div class="total-price" v-if="orders.length > 0">
      🧾 总价合计：<strong>¥{{ totalPrice }}</strong>
    </div>

    <LoginPrompt :visible="showLoginPrompt" @close="showLoginPrompt = false" />

    <div v-if="!showLoginPrompt">
      <div v-if="orders.length === 0" class="no-orders">
        <p>还没有任何订单哦，<router-link to="/user/shop">前往商城购买吧</router-link> 🛒</p>
      </div>

      <div v-else class="orders-grid">
        <div v-for="order in orders" :key="order.orderId" class="order-card">
          <img :src="order.image" class="order-img" />
          <div class="order-info">
            <h3>{{ order.name }}</h3>
            <p>下单时间：{{ order.orderTime.replace('T', ' ') }}</p>
            <p>单价：￥{{ order.shop?.price?.toFixed(2) ?? '0.00' }}</p>
            <p>数量：{{ order.quantity ?? 0 }}</p>
            <p>小计：￥{{ (order.shop?.price && order.quantity) ? (order.shop.price * order.quantity).toFixed(2) : '0.00' }}</p>
            <p>订单状态：
              <span :class="['status', order.status.toLowerCase()]">{{ order.status }}</span>
            </p>
          </div>
          <div class="order-actions">
            <button v-if="order.status === '待支付'" class="btn pay" @click="openPayment(order.orderId)">去支付</button>
            <PaymentModal
              :visible="activePaymentOrderId === order.orderId"
              :orderId="order.orderId"
              @close="activePaymentOrderId = null"
              @paid="loadOrders"
            />
            <button v-if="order.status === '已发货'" class="btn track" @click="checkShipment(order.orderId)">查看物流</button>

            <button class="btn again" @click="reorder(order)">再次购买</button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showBuyDialog" class="modal">
      <h3>再次购买：{{ selectedProduct?.name }}</h3>
      <label>
        数量：
        <input type="number" v-model.number="buyQuantity" min="1" />
      </label>
      <label>
        地址：
        <input type="text" v-model="buyAddress" placeholder="请输入收货地址（必填）" />
      </label>
      <div class="modal-btns">
        <button @click="confirmReorderPurchase">确认下单</button>
        <button @click="showBuyDialog = false">取消</button>
      </div>
    </div>

    <ShipmentModal
  :visible="activeShipmentOrderId !== null"
  :shipment="shipmentInfo"
  @close="activeShipmentOrderId = null"
  @update-status="handleStatusUpdate"
/>

  </div>
</template>

<script>
import axios from 'axios'
import LoginPrompt from '@/components/LoginPrompt.vue'
import PaymentModal from './PaymentModal.vue'
import ShipmentModal from './ShipmentModal.vue'

const API_BASE = 'http://localhost:8081/api'

export default {
  name: "Orders",
  components: {
    LoginPrompt,
    PaymentModal,
    ShipmentModal
  },
  data() {
    return {
      orders: [],
      userId: null,
      showLoginPrompt: false,
      activePaymentOrderId: null,
      showBuyDialog: false,
      buyQuantity: 1,
      buyAddress: '',
      selectedProduct: null,
      shipmentInfo: null,
      activeShipmentOrderId: null

    };
  },
  computed: {
    totalPrice() {
      return this.orders.reduce((sum, order) => {
        const price = Number(order.shop?.price) || 0;
        const quantity = Number(order.quantity) || 0;
        return sum + (price * quantity);
      }, 0).toFixed(2);
    }
  },
  async created() {
    try {
      const loginRes = await axios.get(`${API_BASE}/user/logged-in`);
      if (!loginRes.data.loggedIn) {
        this.showLoginPrompt = true;
        return;
      }

      const userRes = await axios.get(`${API_BASE}/user/current`);
      this.userId = userRes.data.userId;

      await this.loadOrders();
    } catch (e) {
      console.error("订单加载失败：", e);
      alert("加载订单失败，请稍后再试");
    }
  },
  methods: {
    async loadOrders() {
      try {
        const res = await axios.get(`${API_BASE}/orders/user/${this.userId}`);
        this.orders = res.data
          .map(order => ({
            orderId: order.orderId,
            name: order.shop.name,
            image: order.shop.photoUrl,
            status: order.status,
            orderTime: order.orderTime,
            quantity: order.quantity,
            shop: order.shop
          }))
          .sort((a, b) => new Date(b.orderTime) - new Date(a.orderTime));
      } catch (e) {
        console.error("订单刷新失败：", e);
      }
    },
    openPayment(orderId) {
      this.activePaymentOrderId = orderId;
    },
    reorder(order) {
      this.selectedProduct = order.shop;
      this.buyQuantity = 1;
      this.buyAddress = '';
      this.showBuyDialog = true;
    },
    async confirmReorderPurchase() {
      if (!this.selectedProduct || !this.buyAddress) {
        alert("请填写完整信息");
        return;
      }

      try {
        await axios.post(`${API_BASE}/orders`, {
          userId: this.userId,
          shopId: this.selectedProduct.shopId,
          quantity: this.buyQuantity,
          address: this.buyAddress
        });

        alert(`成功再次购买 ${this.selectedProduct.name} x${this.buyQuantity}`);
        this.showBuyDialog = false;
        this.loadOrders();
      } catch (e) {
        alert("再次购买失败，请稍后再试");
        console.error(e);
      }
    },

    async checkShipment(orderId) {
  try {
    const res = await axios.get(`${API_BASE}/shipments/${orderId}`);
    if (!res.data) {
      alert("暂无物流信息");
      return;
    }

    this.shipmentInfo = res.data;
    this.activeShipmentOrderId = orderId;
  } catch (e) {
    console.error("查询物流失败：", e);
    alert("查询物流失败，请稍后重试");
  }
},


async handleStatusUpdate({ orderId }) {
  try {
    const res = await axios.put(`${API_BASE}/orders/${orderId}/complete`);
    if (res.status === 200) {
      const order = this.orders.find(o => o.orderId === orderId);
      if (order) {
        order.status = "已完成";
      }

      alert("✅ 收货成功！");
      this.activeShipmentOrderId = null;
    }
  } catch (error) {
    console.error("确认收货失败", error);
    alert("❌ 订单确认失败");
  }
},
  }
}
</script>


<style scoped>
.orders-page {
  padding: 40px;
  background: linear-gradient(to right, #f9f9f9, #eafaf1);
  min-height: 100vh;
}

.page-title {
  text-align: center;
  font-size: 28px;
  color: #444;
  margin-bottom: 30px;
  font-weight: bold;
  border-bottom: 2px solid #c2e9e0;
  padding-bottom: 10px;
  width: fit-content;
  margin: 0 auto 30px;
}

.orders-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 24px;
  justify-content: center;
}

.order-card {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  padding: 20px;
  display: flex;
  flex-direction: column;
  width: 300px;
}

.order-img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 15px;
  object-fit: cover;
}

.order-info h3 {
  font-size: 18px;
  margin-bottom: 10px;
}

.order-info p {
  margin: 4px 0;
  font-size: 14px;
  color: #555;
}

.status {
  font-weight: bold;
  padding: 2px 6px;
  border-radius: 5px;
}

.status.已完成 {
  color: #388e3c;
  background-color: #d7f2e3;
}
.status.已发货 {
  color: #1976d2;
  background-color: #e0f0ff;
}
.status.待支付 {
  color: #e53935;
  background-color: #fbeaea;
}

.order-actions {
  margin-top: 15px;
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.btn {
  flex: 1;
  padding: 8px;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: 0.2s ease;
}

.btn.pay {
  background-color: #ff7043;
  color: white;
}
.btn.pay:hover {
  background-color: #e64a19;
}

.btn.track {
  background-color: #42a5f5;
  color: white;
}
.btn.track:hover {
  background-color: #1e88e5;
}

.btn.again {
  background-color: #ccc;
}
.btn.again:hover {
  background-color: #b0b0b0;
}

.no-orders {
  text-align: center;
  padding: 50px 20px;
  font-size: 18px;
  color: #777;
}
.no-orders a {
  color: #409EFF;
  font-weight: bold;
  text-decoration: none;
}

.total-price {
  max-width: 600px;
  margin: 0 auto 25px auto;
  padding: 15px 20px;
  background: #fff9db;
  border: 2px solid #f5c518;
  border-radius: 10px;
  box-shadow: 0 4px 8px rgb(245 197 24 / 0.3);
  font-size: 22px;
  text-align: center;
  color: #b37b00;
  font-weight: 700;
}


.modal {
  position: fixed;
  top: 50%;
  left: 50%;
  width: 320px;
  transform: translate(-50%, -50%);
  background: #ffffff;
  border: 2px solid #00796b;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
  border-radius: 16px;
  padding: 25px;
  z-index: 9999;
  font-family: 'Segoe UI', sans-serif;
}

.modal h3 {
  font-size: 1.5rem;
  color: #004d40;
  margin-bottom: 20px;
  text-align: center;
}

.modal label {
  display: block;
  margin-bottom: 12px;
  font-size: 14px;
  color: #333;
}

.modal input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 8px;
  box-sizing: border-box;
  margin-top: 4px;
}

.modal-btns {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
}

.modal-btns button {
  padding: 8px 16px;
  border: none;
  background: #00796b;
  color: white;
  border-radius: 8px;
  cursor: pointer;
  font-weight: bold;
  transition: background 0.3s;
}

.modal-btns button:hover {
  background: #004d40;
}

</style>
