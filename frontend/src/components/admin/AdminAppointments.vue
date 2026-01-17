<template>
  <div class="admin-appointments">
    <h2>预约管理</h2>

    <div class="chart-container">
      <h3>预约时间分布</h3>
      <div ref="appointmentChart" class="line-chart"></div>
    </div>

    <table>
      <thead>
        <tr>
          <th>用户</th>
          <th>宠物</th>
          <th>服务</th>
          <th>预约时间</th>
          <th>状态</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in appointments" :key="item.appointmentId">
          <td>{{ item.userName }}</td>
          <td>{{ item.petName }}</td>
          <td>{{ item.serviceName }}</td>
          <td>{{ formatDate(item.appointmentTime) }}</td>
          <td>
            <select 
              v-model="item.status" 
              :disabled="item.status === '已取消'" 
            >
              <option>已预约</option>
              <option>已完成</option>
              <option disabled>已取消</option>
            </select>
          </td>
          <td>{{ formatDate(item.createdTime) }}</td>
          <td>
            <button 
              @click="updateStatus(item)" 
              :disabled="item.status === '已取消'"
            >
              保存
            </button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script>
import * as echarts from 'echarts';
const API_BASE = 'http://localhost:8081/api'

export default {
  name: "AdminAppointments",
  data() {
    return {
      appointments: [],
      appointmentChartInstance: null,
    };
  },
  methods: {
    async fetchAppointments() {
      try {
        const res = await fetch(`${API_BASE}/appointments/admin/all`);
        if (!res.ok) throw new Error("获取预约数据失败");
        this.appointments = await res.json();
      } catch (error) {
        alert(error.message);
      }
    },
    async fetchAppointmentCountByDate() {
      try {
        const res = await fetch(`${API_BASE}/appointments/admin/count-by-date`);
        if (!res.ok) throw new Error("获取预约时间分布失败");
        const data = await res.json();

        const dates = Object.keys(data).sort();
        const counts = dates.map(date => data[date]);

        this.renderAppointmentChart(dates, counts);
      } catch (error) {
        alert(error.message);
      }
    },
    renderAppointmentChart(dates, counts) {
      if (!this.appointmentChartInstance) {
        this.appointmentChartInstance = echarts.init(this.$refs.appointmentChart);
      }
      const option = {
        title: {
          text: '预约时间分布',
          left: 'center',
          textStyle: {
            color: '#cd5e7a',
            fontWeight: 'bold',
            fontSize: 18
          }
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: dates,
          axisLabel: {
            rotate: 45,
            formatter: function(value) {
              return value.slice(5);
            }
          }
        },
        yAxis: {
          type: 'value',
          name: '预约数'
        },
        series: [{
          data: counts,
          type: 'line',
          smooth: true,
          lineStyle: {
            color: '#D4748C'
          },
          itemStyle: {
            color: '#D4748C'
          },
          areaStyle: {
            color: 'rgba(212, 116, 140, 0.2)'
          }
        }]
      };
      this.appointmentChartInstance.setOption(option);
    },
    formatDate(dateStr) {
      if (!dateStr) return "";
      return new Date(dateStr).toLocaleString();
    },
    async updateStatus(item) {
      if (item.status === "已取消") {
        alert("预约已取消，无法修改状态");
        await this.fetchAppointments();
        return;
      }
      try {
        const res = await fetch(`${API_BASE}/appointments/admin/update-status/${item.appointmentId}?status=${encodeURIComponent(item.status)}`, {
          method: "PUT",
        });
        if (!res.ok) {
          const errorText = await res.text();
          throw new Error(errorText || "更新状态失败");
        }
        alert("状态更新成功");
        await this.fetchAppointments(); 
        await this.fetchAppointmentCountByDate(); 
      } catch (error) {
        alert(error.message);
        await this.fetchAppointments(); 
      }
    },
  },
  mounted() {
    this.fetchAppointments();
    this.fetchAppointmentCountByDate();
  },
};
</script>

<style scoped>
.admin-appointments {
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

.chart-container {
  background-color: #fff;
  padding: 20px;
  margin-bottom: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  width: 100%;
  height: 360px;
}

.line-chart {
  width: 100%;
  height: 100%;
}

table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0 14px;
  table-layout: fixed;
}

th, td {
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

th {
  font-weight: 700;
  background-color: #ffe3e3;
  color: #cd5e7a;
}

select {
  padding: 6px 10px;
  border-radius: 10px;
  border: 1px solid #ccc;
  font-size: 14px;
}

button {
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  font-size: 14px;
  padding: 8px 16px;
  background-color: #A1E3C7;
  color: white;
  transition: background-color 0.3s ease;
}

button:hover {
  background-color: #7ad3ae;
}

button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}
</style>
