<template>
  <div class="shipment-admin admin-section">
    <h2>订单与物流管理</h2>

    <div class="chart-container">
      <h3>热销商品排行</h3>
      <div ref="hotProductChart" class="bar-chart"></div>
    </div>

    <div class="table-container">
      <table>
        <thead>
          <tr>
            <th>顾客</th>
            <th>订单时间</th>
            <th>订单状态</th>
            <th>商品</th>
            <th>数量</th>
            <th>总价</th>
            <th>地址</th>
            <th>物流状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <template v-for="item in orderShipments" :key="item.orderId">
            <tr>
              <td>{{ item.userName }}</td>
              <td>{{ formatDate(item.orderTime) }}</td>
              <td>
                <select v-model="item.orderStatus" @change="updateOrderStatus(item)">
                  <option value="待发货">待发货</option>
                  <option value="已发货">已发货</option>
                  <option value="已完成">已完成</option>
                </select>
              </td>
              <td>{{ item.shopName }}</td>
              <td>{{ item.quantity }}</td>
              <td>￥{{ item.totalPrice }}</td>
              <td>{{ item.address }}</td>
              <td>
                <select v-model="item.shipmentStatus">
                  <option value="揽件中">揽件中</option>
                  <option value="运输中">运输中</option>
                  <option value="派送中">派送中</option>
                  <option value="待取件">待取件</option>
                </select>
              </td>
              <td>
                <button class="btn-toggle" @click="toggleDetails(item.orderId)">
                  {{ openedDetails === item.orderId ? '收起物流详情' : '查看物流详情' }}
                </button>
              </td>
            </tr>
            <tr v-if="openedDetails === item.orderId" class="shipment-details-row">
              <td colspan="9">
                <div class="shipment-details">
                  <div class="field-group">
                    <label>快递公司：</label>
                    <input v-model="item.carrier" placeholder="快递公司" />
                  </div>
                  <div class="field-group">
                    <label>运单号：</label>
                    <input v-model="item.trackingNumber" placeholder="运单号" />
                  </div>
                  <div class="field-group">
                    <label>物流详情：</label>
                    <textarea v-model="item.details" placeholder="物流详情"></textarea>
                  </div>
                  <button class="btn-save" @click="updateShipment(item)">保存物流</button>
                </div>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
import * as echarts from 'echarts';
const API_BASE = 'http://localhost:8081/api';

export default {
  data() {
    return {
      orderShipments: [],
      openedDetails: null,
      hotProductChartInstance: null,
    };
  },
  methods: {
    async fetchData() {
      try {
        const res = await fetch(`${API_BASE}/orders/with-shipments`);
        if (!res.ok) throw new Error("获取数据失败");
        this.orderShipments = await res.json();
      } catch (error) {
        alert("加载订单物流失败: " + error.message);
      }
    },
    async updateOrderStatus(item) {
      try {
        const res = await fetch(
          `${API_BASE}/orders/${item.orderId}/status?status=${item.orderStatus}`,
          { method: "PUT" }
        );
        if (!res.ok) throw new Error("更新订单状态失败");
        alert("订单状态已更新");
        await this.fetchData();
      } catch (error) {
        alert(error.message);
      }
    },
    async updateShipment(item) {
      try {
        const res = await fetch(`${API_BASE}/shipments/order/${item.orderId}`, {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            status: item.shipmentStatus,
            carrier: item.carrier,
            trackingNumber: item.trackingNumber,
            details: item.details,
          }),
        });
        if (!res.ok) throw new Error("更新物流信息失败");
        alert("物流信息已保存");
        await this.fetchData();
      } catch (error) {
        alert(error.message);
      }
    },
    formatDate(dateStr) {
      const date = new Date(dateStr);
      return date.toLocaleString();
    },
    toggleDetails(orderId) {
      this.openedDetails = this.openedDetails === orderId ? null : orderId;
    },
    async fetchHotProducts() {
      try {
        const res = await fetch(`${API_BASE}/orders/hot`); 
        if (!res.ok) throw new Error("获取热销商品失败");
        const data = await res.json();

        const productNames = data.map(item => item.productName);
        const sales = data.map(item => item.totalSold);
        this.renderHotProductChart(productNames, sales);
      } catch (error) {
        alert("热销商品加载失败：" + error.message);
      }
    },
    renderHotProductChart(names, values) {
      if (!this.hotProductChartInstance) {
        this.hotProductChartInstance = echarts.init(this.$refs.hotProductChart);
      }
      const option = {
        title: {
          text: '商品销量排行',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: names,
          axisLabel: {
            rotate: 30,
            interval: 0
          }
        },
        yAxis: {
          type: 'value'
        },
        series: [{
          name: '销量',
          type: 'bar',
          data: values,
          itemStyle: {
            color: '#D4748C',
            borderRadius: [6, 6, 0, 0]
          }
        }]
      };
      this.hotProductChartInstance.setOption(option);
    },
  },
  mounted() {
    this.fetchData();
    this.fetchHotProducts();
  }
};
</script>

<style scoped>
.admin-section {
  padding: 30px 40px;
  background-color: #FFF9F5;
  max-width: 1400px;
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

.table-container {
  max-width: 100%;
  overflow-x: visible;
  margin: 0 auto;
}

table {
  border-collapse: separate;
  border-spacing: 0 14px;
  table-layout: fixed;
  margin: 0 auto;
  width: 1300px;
}

th, td {
  background: white;
  padding: 14px 12px;
  text-align: center;
  vertical-align: middle;
  border-radius: 12px;
  font-size: 14px;
  color: #35424A;
  overflow: visible;
  white-space: normal;
  min-width: 130px;
  max-width: 300px;
}

th {
  font-weight: 700;
  background-color: #ffe3e3;
  color: #cd5e7a;
}

.shipment-details-row td {
  padding: 10px 20px;
  background-color: #fdf0f0;
}

.shipment-details {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  align-items: flex-start;
}

.field-group {
  flex: 1 1 300px;
  display: flex;
  flex-direction: column;
}

.field-group label {
  font-weight: 600;
  margin-bottom: 6px;
  color: #cd5e7a;
}

input,
select,
textarea {
  width: 100%;
  max-width: 100%;
  box-sizing: border-box;
  padding: 6px;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 14px;
  white-space: normal;
}

textarea {
  resize: vertical;
  min-height: 60px;
}

.btn-save {
  background-color: #A1E3C7;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 10px;
  cursor: pointer;
  transition: 0.3s;
  font-weight: bold;
  align-self: flex-start;
  margin-top: 24px;
}

.btn-save:hover {
  background-color: #7ad3ae;
}

.btn-toggle {
  background-color: #ffe3e3;
  border: none;
  border-radius: 12px;
  padding: 6px 12px;
  cursor: pointer;
  font-weight: 600;
  transition: background-color 0.3s ease;
  color: #cd5e7a;
}

.btn-toggle:hover {
  background-color: #f2bfc6;
}

.chart-container {
  background-color: #fff;
  padding: 20px;
  margin-bottom: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.bar-chart {
  width: 100%;
  height: 400px;
  margin-top: 20px;
}
</style>
