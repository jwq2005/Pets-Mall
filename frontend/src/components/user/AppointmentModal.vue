<template>
  <div class="modal-overlay">
    <div class="modal">
      <h3>预约服务：{{ serviceName.name || serviceName }}</h3>

      <label>选择宠物：</label>
      <select v-model="selectedPetId">
        <option v-for="pet in pets" :key="pet.userPetId" :value="pet.userPetId">
          {{ pet.name }}
        </option>
      </select>

      <label>选择日期：</label>
      <input
        type="date"
        v-model="selectedDate"
        :min="minDate"
        :max="maxDate"
      />

      <label>选择时间：</label>
      <select v-model="selectedTime">
        <option v-for="time in timeSlots" :key="time" :value="time">{{ time }}</option>
      </select>

      <div class="buttons">
        <button @click="submitAppointment">确认预约</button>
        <button @click="$emit('close')">取消</button>
      </div>
    </div>
  </div>
</template>

<script>
const API_BASE = 'http://localhost:8081/api'

export default {
  props: {
    visible: Boolean,
    serviceName: Object,
    serviceId: Number,
    userId: {
      type: Number,
      required: true
    }
  },
  data() {
    const today = new Date()
    const minDate = today.toISOString().split('T')[0]

    const maxDateObj = new Date()
    maxDateObj.setMonth(maxDateObj.getMonth() + 3)
    const maxDate = maxDateObj.toISOString().split('T')[0]

    return {
      pets: [],
      selectedPetId: null,
      selectedDate: '',
      selectedTime: '',
      timeSlots: this.generateTimeSlots(),
      minDate,
      maxDate
    }
  },
  mounted() {
    if(this.userId) {
      this.fetchUserPets();
    }
  },
  methods: {
    async fetchUserPets() {
      const res = await fetch(`${API_BASE}/user_pets/${this.userId}`);
      this.pets = await res.json();
    },
    generateTimeSlots() {
      const slots = []
      for (let i = 9; i <= 20; i++) {
        slots.push(`${i}:00`)
        slots.push(`${i}:30`)
      }
      return slots
    },
    submitAppointment() {
      if (!this.selectedPetId || !this.selectedDate || !this.selectedTime) {
        alert('请完整选择信息')
        return
      }

      if (this.selectedDate < this.minDate || this.selectedDate > this.maxDate) {
        alert(`请选择 ${this.minDate} 至 ${this.maxDate} 之间的日期`)
        return
      }

      const appointmentData = {
        petId: this.selectedPetId,
        appointmentTime: `${this.selectedDate}T${this.selectedTime}:00`,
        status: '已预约'
      }

      this.$emit('confirm', appointmentData)
      this.$emit('close')
    }
  }
}
</script>


<style scoped>
.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex; 
  justify-content: center; 
  align-items: center;
  z-index: 1000;
  padding: 20px; 
  box-sizing: border-box;
}

.modal {
  background: #fff;
  padding: 30px 25px;
  border-radius: 12px;
  width: 350px;
  max-width: 90vw;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  font-family: "Segoe UI", Tahoma, Geneva, Verdana, sans-serif;
}

h3 {
  margin-bottom: 20px;
  font-weight: 600;
  font-size: 1.3rem;
  color: #333;
  text-align: center;
}

label {
  display: block;
  margin-bottom: 6px;
  font-weight: 500;
  color: #555;
  margin-top: 15px;
}

select,
input[type="date"] {
  width: 100%;
  padding: 8px 12px;
  border: 1.8px solid #ccc;
  border-radius: 6px;
  font-size: 1rem;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

select:focus,
input[type="date"]:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 6px #409eff44;
}

.buttons {
  margin-top: 25px;
  display: flex;
  justify-content: space-between;
  gap: 15px;
}

button {
  flex: 1;
  padding: 10px 0;
  font-size: 1rem;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-weight: 600;
  transition: background-color 0.3s ease;
}

button:first-child {
  background-color: #00796b;
  color: white;
}

button:first-child:hover {
  background-color: #00574d;
}

button:last-child {
  background-color: #e0e0e0;
  color: #333;
}

button:last-child:hover {
  background-color: #ccc;
}

</style>
