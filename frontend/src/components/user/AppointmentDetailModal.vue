<template>
  <div v-if="visible" class="modal-overlay">
    <div class="modal">
      <h3>预约详情</h3>
      <div class="info-item"><strong>服务名称：</strong>{{ appointment.service }}</div>
      <div class="info-item"><strong>服务宠物：</strong>{{ appointment.petName || '未知宠物' }}</div>
      <div class="info-item"><strong>预约时间：</strong>{{ appointment.time }}</div>
      <div class="info-item"><strong>下单时间：</strong>{{ appointment.createdTime || '无' }}</div>
      <div class="info-item"><strong>状态：</strong>{{ appointment.status }}</div>

      <div class="button-group">
        <button @click="$emit('update:visible', false)" class="close-button">关闭</button>
      </div>
    </div>
  </div>
</template>

<script>
const API_BASE = 'http://localhost:8081/api'

export default {
  
  props: {
    visible: Boolean,
    appointment: Object
  },
  data() {
    return {
      petName: ''
    }
  },
  watch: {
    'appointment.petId': {
      immediate: true,
      handler(newVal) {

        
        if(newVal) {
          this.fetchPetName(newVal)
        } else {
          this.petName = ''
        }
      }
    }
  },
  methods: {
    async fetchPetName(petId) {
      try {
        const res = await fetch(`${API_BASE}/user_pets/pet/${petId}`)
        const pet = await res.json()
        this.petName = pet.name || '未知宠物'
      } catch (e) {
        console.error('获取宠物名称失败', e)
        this.petName = '未知宠物'
      }
    }
  }
}
</script>


<style scoped>
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.4);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal {
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  width: 400px;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  font-family: 'Segoe UI', sans-serif;
}

h3 {
  font-size: 22px;
  margin-bottom: 20px;
  color: #00796b;
  text-align: center;
}

.info-item {
  margin: 10px 0;
  font-size: 15px;
  color: #333;
}

.button-group {
  margin-top: 25px;
  text-align: center;
}

.close-button {
  background-color: #00796b;
  color: #fff;
  padding: 8px 20px;
  border: none;
  border-radius: 8px;
  cursor: pointer;
}
.close-button:hover {
  background-color: #004d40;
}
</style>