<template>
  <div v-if="visible" class="modal-mask">
    <div class="modal-wrapper" @click.self="close">
      <div class="modal-container">
        <h3>需支付金额：¥{{ formattedAmount }}</h3>
        <h3>请选择支付方式</h3>

        <div class="payment-options">
          <label>
            <input type="radio" value="wechat" v-model="selectedMethod" /> 微信支付
          </label>
          <label>
            <input type="radio" value="alipay" v-model="selectedMethod" /> 支付宝支付
          </label>
        </div>

        <div class="payment-image" v-if="selectedMethod">
          <img
            :src="selectedMethod === 'wechat' ? wechatImg : alipayImg"
            alt="支付二维码"
            class="pay-img"
          />
        </div>

        <div class="actions">
          <button class="confirm-btn" @click="confirmPay" :disabled="!selectedMethod">确认支付</button>
          <button class="cancel-btn" @click="close">取消</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios'

const wechatImg = require('@/assets/wechat.png')
const alipayImg = require('@/assets/zhifubao.jpg')

const API_BASE = 'http://localhost:8081/api'

export default {
  name: 'PaymentModal',
  props: {
    visible: Boolean,
    orderId: [Number, String], 
  },
  data() {
    return {
      selectedMethod: null,
      amount: 0,  
    }
  },
  watch: {
    visible(newVal) {
      if (newVal && this.orderId) {
        this.fetchOrderAmount()
      }
      if (!newVal) {
        this.selectedMethod = null
        this.amount = 0
      }
    },
    orderId(newVal) {
      if (this.visible && newVal) {
        this.fetchOrderAmount()
      }
    }
  },
  computed: {
    formattedAmount() {
      return this.amount.toFixed(2)
    },
    wechatImg() {
      return wechatImg
    },
    alipayImg() {
      return alipayImg
    }
  },
  methods: {
    close() {
      this.$emit('close')
    },
    async fetchOrderAmount() {
      try {
        const res = await axios.get(`${API_BASE}/orders/${this.orderId}`)
        this.amount = res.data.totalPrice ? Number(res.data.totalPrice) : 0

      } catch (e) {
        console.error('获取订单金额失败', e)
        this.amount = 0
      }
    },
    async confirmPay() {
      if (!this.selectedMethod) {
        alert('请选择支付方式')
        return
      }
      try {
        await axios.post(`${API_BASE}/orders/${this.orderId}/pay`, {
          method: this.selectedMethod
        })
        alert('支付成功')
        this.$emit('paid')
        this.close()
      } catch (error) {
        alert(error.response?.data || '支付失败，请稍后再试')
      }
    }
  }
}
</script>

<style scoped>
.modal-mask {
  position: fixed;
  z-index: 9998;
  top: 0; left: 0; right: 0; bottom: 0;
  background-color: rgba(0, 0, 0, 0.55);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from {opacity: 0;}
  to {opacity: 1;}
}

.modal-wrapper {
  width: 360px;
  background: #fff;
  border-radius: 12px;
  padding: 25px 30px;
  box-shadow: 0 10px 35px rgba(0,0,0,0.15);
  transition: transform 0.3s ease;
}

.modal-wrapper:hover {
  transform: scale(1.02);
}

.modal-container h3 {
  margin-bottom: 20px;
  font-weight: 700;
  font-size: 22px;
  color: #333;
  text-align: center;
}

.payment-options {
  display: flex;
  justify-content: space-around;
  margin-bottom: 25px;
}

.payment-options label {
  font-size: 18px;
  cursor: pointer;
  user-select: none;
  display: flex;
  align-items: center;
  gap: 8px;
  color: #555;
  transition: color 0.2s ease;
}

.payment-options input[type="radio"] {
  width: 18px;
  height: 18px;
  cursor: pointer;
  accent-color: #42b983;
}

.payment-options label:hover {
  color: #42b983;
}

.payment-image {
  margin-bottom: 25px;
  text-align: center;
}

.pay-img {
  width: 200px;
  height: 200px;
  object-fit: contain;
  border-radius: 10px;
  box-shadow: 0 4px 15px rgba(66,185,131,0.3);
}

.actions {
  display: flex;
  justify-content: center;
  gap: 20px;
}

.actions button {
  padding: 10px 28px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  transition: background-color 0.25s ease;
  min-width: 110px;
}

.confirm-btn {
  background-color: #42b983;
  color: white;
}

.confirm-btn:disabled {
  background-color: #a5d6a7;
  cursor: not-allowed;
}

.confirm-btn:not(:disabled):hover {
  background-color: #369b6d;
}

.cancel-btn {
  background-color: #eee;
  color: #666;
}

.cancel-btn:hover {
  background-color: #ccc;
}
</style>
