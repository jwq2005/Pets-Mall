<template>
  <div class="modal-overlay" v-if="visible">
    <div class="modal-content animate">
      <button class="close-icon" @click="$emit('close')">×</button>
      <h2 class="modal-title">🚚 物流详情</h2>
      
      <div class="info-line">
        <span>📦 当前状态：</span>
        <span class="status">{{ shipment.status }}</span>
      </div>
      <div class="info-line">
        <span>🏢 快递公司：</span>
        <span>{{ shipment.carrier }}</span>
      </div>
      <div class="info-li  ne">
        <span>🔢 运单号：</span>
        <span>{{ shipment.trackingNumber }}</span>
      </div>

      <div class="details">
        <p class="details-title">📍 轨迹详情：</p>
        <div class="details-box">
          <div v-for="(line, index) in parsedDetails" :key="index" class="detail-line">
            {{ line }}
          </div>
        </div>
      </div>


<button
  class="confirm-btn"
  v-if="shipment.status === '待取件'"
  @click="confirmReceipt"
>
  确认收货
</button>

      <button class="confirm-btn" @click="$emit('close')">关闭</button>
    </div>
  </div>
</template>

<script>
export default {
  name: "ShipmentModal",
  props: {
    visible: Boolean,
    shipment: Object
  },
  computed: {
    parsedDetails() {
      return this.shipment?.details?.split('\n') || [];
    }
  },
  methods: {
    confirmReceipt() { 
      this.$emit("update-status", {
        orderId: this.shipment.orderId,
        newStatus: "已完成"
      });
    }
  }
};
</script>


<style scoped>
.modal-overlay {
  position: fixed;
  top: 0; left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  backdrop-filter: blur(2px);
}

.modal-content {
  background: #fff;
  border-radius: 20px;
  padding: 30px 25px;
  width: 450px;
  max-width: 90%;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.25);
  position: relative;
  font-family: 'Segoe UI', sans-serif;
  color: #333;
  animation: fadeIn 0.3s ease-out;
}

.modal-content.animate {
  transform: scale(1);
  opacity: 1;
}

@keyframes fadeIn {
  from {
    transform: scale(0.95);
    opacity: 0;
  }
  to {
    transform: scale(1);
    opacity: 1;
  }
}

.close-icon {
  position: absolute;
  top: 12px;
  right: 16px;
  font-size: 20px;
  border: none;
  background: transparent;
  cursor: pointer;
  color: #999;
}
.close-icon:hover {
  color: #ff5c5c;
}

.modal-title {
  font-size: 22px;
  margin-bottom: 20px;
  text-align: center;
  color: #409EFF;
}

.info-line {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  border-bottom: 1px solid #eee;
  font-size: 15px;
}

.status {
  font-weight: bold;
  color: #67C23A;
}

.details {
  margin-top: 20px;
}
.details-title {
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.details-box {
  background: #f9f9f9;
  padding: 10px 15px;
  border-radius: 10px;
  max-height: 180px;
  overflow-y: auto;
  font-size: 14px;
  line-height: 1.5;
  color: #555;
}

.detail-line {
  padding: 3px 0;
  border-bottom: 1px dashed #ddd;
}
.detail-line:last-child {
  border-bottom: none;
}

.confirm-btn {
  margin-top: 20px;
  width: 100%;
  padding: 10px;
  background-color: #409EFF;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 16px;
  cursor: pointer;
}
.confirm-btn:hover {
  background-color: #337ecc;
}
</style>
