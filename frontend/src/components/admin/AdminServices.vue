<template>
  <div class="admin-services">
    <h1>服务管理</h1>

    <button class="btn-add" @click="showAddCategoryModal = true">添加服务类别</button>

    <div v-for="category in categories" :key="category.categoryId" class="service-category">
      <div class="category-header">
        <img :src="category.photoUrl" alt="category" width="100" />
        <div>
          <h2>{{ category.name }}</h2>
          <p>{{ category.description }}</p>
        </div>
        <div class="category-actions">
          <button class="btn-edit" @click="editCategory(category)">修改</button>
          <button class="btn-delete" @click="deleteCategory(category.categoryId)">删除</button>
          <button class="btn-toggle" @click="toggleCategory(category)">{{ category.showItems ? '折叠' : '展开' }}</button>
        </div>
      </div>

      <div v-if="category.showItems" class="service-items">
        <button class="btn-add-item" @click="openAddItemModal(category.categoryId)">添加服务</button>
        <div v-for="item in category.items" :key="item.serviceId" class="service-item">
          <img :src="item.photoUrl" alt="item" width="80" />
          <div class="item-info">
            <h3>{{ item.name }}</h3>  
            <p>编号：{{ item.serviceId }}</p>
            <p>{{ item.description }}</p>
            <p>价格：¥{{ item.price }} / 时长：{{ item.duration }} 分钟</p>
          </div>
          <div class="item-actions">
            <button class="btn-edit" @click="editItem(item)">修改</button>
            <button class="btn-delete" @click="deleteItem(item.serviceId)">删除</button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="showAddCategoryModal" class="modal-overlay" @click.self="cancelCategory">
      <div class="modal">
        <h3>{{ editingCategory ? '修改服务大类' : '添加服务大类' }}</h3>
        <input v-model="categoryForm.name" placeholder="名称" />
        <input v-model="categoryForm.description" placeholder="描述" />
        <input v-model="categoryForm.photoUrl" placeholder="图片链接" />
        <div class="modal-actions">
          <button class="btn-save" @click="submitCategory">保存</button>
          <button class="btn-cancel" @click="cancelCategory">取消</button>
        </div>
      </div>
    </div>

    <div v-if="showAddItemModal" class="modal-overlay" @click.self="cancelItem">
      <div class="modal">
        <h3>{{ editingItem ? '修改服务小类' : '添加服务小类' }}</h3>
        <input v-model="itemForm.name" placeholder="名称" />
        <input v-model.number="itemForm.serviceId" placeholder="编号" type="number" min="1" />
        <input v-model="itemForm.description" placeholder="描述" />
        <input v-model.number="itemForm.price" placeholder="价格" type="number" min="0" />
        <input v-model.number="itemForm.duration" placeholder="时长（分钟）" type="number" min="0" />
        <input v-model="itemForm.photoUrl" placeholder="图片链接" />
        <div class="modal-actions">
          <button class="btn-save" @click="submitItem">保存</button>
          <button class="btn-cancel" @click="cancelItem">取消</button>
        </div>
      </div>
    </div>

  </div>
</template>

<script>
const API_BASE = 'http://localhost:8081/api'
export default {
  name: "AdminServices",
  data() {
    return {
      categories: [],
      showAddCategoryModal: false,
      showAddItemModal: false,
      editingCategory: null,
      editingItem: null,
      selectedCategoryId: null,
      categoryForm: {
        name: '',
        description: '',
        photoUrl: ''
      },
      itemForm: {
        name: '',
        description: '',
        price: null,
        duration: null,
        photoUrl: ''
      }
    };
  },
  mounted() {
    this.fetchCategories();
  },
  methods: {
    async fetchCategories() {
      try {
        const res = await fetch(`${API_BASE}/services/categories`);
        if (!res.ok) throw new Error('获取服务大类失败');
        const data = await res.json();
        this.categories = data.map(c => ({
          ...c,
          items: [],
          showItems: false
        }));
      } catch (error) {
        alert(error.message);
      }
    },

    async toggleCategory(category) {
      category.showItems = !category.showItems;
      if (category.showItems && category.items.length === 0) {
        try {
          const res = await fetch(`${API_BASE}/services/category/${category.categoryId}/items`);
          if (!res.ok) throw new Error('获取服务小类失败');
          const data = await res.json();
          category.items = data;
        } catch (error) {
          alert(error.message);
        }
      }
    },

    editCategory(category) {
      this.editingCategory = category;
      this.categoryForm = { 
        name: category.name, 
        description: category.description, 
        photoUrl: category.photoUrl 
      };
      this.showAddCategoryModal = true;
    },
    cancelCategory() {
      this.showAddCategoryModal = false;
      this.editingCategory = null;
      this.categoryForm = { name: '', description: '', photoUrl: '' };
    },
    async submitCategory() {
      const url = this.editingCategory
        ? `${API_BASE}/services/category/${this.editingCategory.categoryId}`
        : `${API_BASE}/services/category/add`;

      const method = this.editingCategory ? "PUT" : "POST";

      try {
        const res = await fetch(url, {
          method,
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(this.categoryForm)
        });
        if (!res.ok) throw new Error('保存失败');
        await this.fetchCategories();
        this.cancelCategory();
      } catch (error) {
        alert(error.message);
      }
    },

    async deleteCategory(id) {
      if (!confirm("确定要删除这个服务分类吗？该分类下所有服务项也会被删除")) return;

      try {
        const res = await fetch(`${API_BASE}/services/category/${id}`, { method: "DELETE" });
        if (!res.ok) throw new Error('删除失败');
        await this.fetchCategories();
      } catch (error) {
        alert(error.message);
      }
    },

    openAddItemModal(categoryId) {
      this.selectedCategoryId = categoryId;
      this.editingItem = null;
      this.itemForm = { name: '', description: '', price: null, duration: null, photoUrl: '' };
      this.showAddItemModal = true;
    },
    editItem(item) {
  this.selectedCategoryId = item.category ? item.category.categoryId : item.categoryId || null;
  this.editingItem = item;
  this.itemForm = { 
    name: item.name, 
    description: item.description, 
    price: item.price, 
    duration: item.duration, 
    photoUrl: item.photoUrl 
  };
  this.showAddItemModal = true;
},

    cancelItem() {
      this.showAddItemModal = false;
      this.editingItem = null;
    },
    async submitItem() {
      const isEdit = !!this.editingItem;
      const url = isEdit
        ? `${API_BASE}/services/item/${this.editingItem.serviceId}`
        : `${API_BASE}/services/item/add`;

      const method = isEdit ? "PUT" : "POST";

      const payload = {
  ...this.itemForm
};

if (!this.editingItem) {
  payload.category = { categoryId: this.selectedCategoryId };
}

      try {
        const res = await fetch(url, {
          method,
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payload)
        });
        if (!res.ok) throw new Error('保存失败');
        await this.fetchCategories();
        this.cancelItem();
      } catch (error) {
        alert(error.message);
      }
    },
    async deleteItem(id) {
      if (!confirm("确定要删除这个服务小类吗？")) return;

      try {
        const res = await fetch(`${API_BASE}/services/item/${id}`, { method: "DELETE" });
        if (!res.ok) throw new Error('删除失败');
        await this.fetchCategories();
      } catch (error) {
        alert(error.message);
      }
    }
  }
};
</script>

<style scoped>
.admin-services {
  padding: 30px 40px;
  background-color: #FFF9F5;
  max-width: 1080px;
  margin: 30px auto;
  border-radius: 16px;
  box-shadow: 0 8px 24px rgba(163, 181, 201, 0.25);
  font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

h1, h2, h3 {
  text-align: center;
  color: #D4748C;
  margin-bottom: 24px;
  font-weight: 700;
  font-size: 2rem;
  letter-spacing: 1px;
}

.btn-add, .btn-add-item,
.btn-edit, .btn-delete,
.btn-save, .btn-cancel,
.btn-toggle {
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.3s ease;
  font-size: 14px;
}

.btn-add, .btn-add-item {
  background-color: #ffe3e3;
  color: #35424A;
  padding: 12px 26px;
  margin-bottom: 20px;
}

.btn-add:hover, .btn-add-item:hover {
  background-color: #f2bfc6;
}

.btn-toggle {
  background-color: #ffe3e3;
  color: #35424A;
  padding: 8px 14px;
}

.btn-toggle:hover {
  background-color: #f2bfc6;
}

.service-category {
  border: 1.5px solid #A1E3C7;
  border-radius: 16px;
  padding: 20px 24px;
  margin-bottom: 25px;
  background-color: #F5FFFB;
  box-shadow: 0 6px 12px rgba(161, 227, 199, 0.2);
}

.category-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.category-header img {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(161, 227, 199, 0.4);
  width: 100px;
  height: 80px;
  object-fit: cover;
}

.category-header h2 {
  margin: 0 0 6px;
  color: #cd5e7a;
}

.category-header p {
  margin: 0;
  color: #666;
}

.category-actions {
  margin-left: auto;
  display: flex;
  gap: 12px;
}

.service-items {
  margin-left: 40px;
  margin-top: 15px;
}

.service-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 12px 0;
  border-bottom: 1px solid #ddd;
}

.service-item img {
  width: 80px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 2px 6px rgba(161, 227, 199, 0.3);
}

.item-info h3 {
  margin: 0 0 6px;
  color: #D4748C;
}

.item-info p {
  margin: 0;
  color: #555;
  font-size: 0.9rem;
}

.item-actions button {
  margin-left: 8px;
  padding: 8px 14px;
  font-weight: 600;
  border-radius: 10px;
  font-size: 14px;
}

.btn-edit {
  background-color: #A1E3C7;
  color: #fff;
}

.btn-edit:hover {
  background-color: #7ad3ae;
}

.btn-delete {
  background-color: #fabbbb;
  color: white;
}

.btn-delete:hover {
  background-color: #dd7474;
}

.modal-overlay {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.2);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
}

.modal {
  background: #FFF9F5;
  padding: 30px 35px;
  border-radius: 16px;
  width: 420px;
  max-width: 90%;
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.15);
  color: #35424A;
}

.modal h3 {
  margin-bottom: 20px;
  text-align: center;
  color: #D4748C;
  font-size: 1.6rem;
  font-weight: 700;
}

.modal input {
  width: 100%;
  padding: 10px 14px;
  margin-bottom: 18px;
  border-radius: 10px;
  border: 1.6px solid #A1E3C7;
  font-size: 15px;
  color: #35424A;
  box-sizing: border-box;
  transition: border-color 0.3s ease;
}

.modal input:focus {
  border-color: #7ad3ae;
  outline: none;
}

.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 12px;
}

.btn-save {
  background-color: #A1E3C7;
  color: white;
  padding: 10px 20px;
}

.btn-save:hover {
  background-color: #7ad3ae;
}

.btn-cancel {
  background-color: #F9D6DA;
  color: #35424A;
  padding: 10px 20px;
}

.btn-cancel:hover {
  background-color: #f2bfc6;
}

</style>
