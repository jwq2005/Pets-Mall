<template>
  <div v-if="visible" class="overlay" @click.self="handleCancel">
    <div class="dialog">
      <h3>服务评价</h3>

      <div class="rating" role="radiogroup" aria-label="评分">
        <span
          v-for="star in 5"
          :key="star"
          class="star"
          :class="{ filled: star <= (hoverStar || localReview.rating) }"
          @click="!readonly && setRating(star)"
          @mouseover="!readonly && (hoverStar = star)"
          @mouseleave="!readonly && (hoverStar = 0)"
          :aria-checked="star === localReview.rating"
          role="radio"
          tabindex="0"
          @keydown.enter.prevent="!readonly && setRating(star)"
          @keydown.space.prevent="!readonly && setRating(star)"
        >★</span>
      </div>

      <textarea
        v-model="localReview.comment"
        placeholder="请留下你的建议或感受"
        rows="5"
        class="comment-box"
        :readonly="readonly"
      ></textarea>

      <div class="dialog-footer">
        <button class="btn cancel-btn" @click="handleCancel">关闭</button>

        <button
          v-if="!readonly"
          class="btn submit-btn"
          @click="handleSubmit"
          :disabled="localReview.rating === 0"
          :aria-disabled="localReview.rating === 0"
        >
          提交
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
const API_BASE = 'http://localhost:8081/api';

export default {
  name: "ReviewDialog",
  props: {
    visible: {
      type: Boolean,
      required: true,
    },
    appointmentId: {
      type: Number,
      required: true,
    },
    userId: {
      type: Number,
      required: true,
    },
    readonly: {
      type: Boolean,
      default: false, 
    },
  },
  data() {
    return {
      localReview: {
        rating: 0,
        comment: '',
      },
      hoverStar: 0,
    };
  },
  watch: {
    visible: {
      handler() {
        this.checkFetchReview();
      },
      immediate: true
    },
    readonly: {
      handler() {
        this.checkFetchReview();
      },
      immediate: true
    },
    appointmentId: {
      handler() {
        this.checkFetchReview();
      },
      immediate: true
    },
  },
  methods: {
    checkFetchReview() {
      if (this.visible && this.readonly && this.appointmentId) {
        this.fetchReview();
        this.hoverStar = 0;
      } else if (!this.readonly) {
        this.localReview.rating = 0;
        this.localReview.comment = '';
      }
    },
    setRating(star) {
      this.localReview.rating = star;
    },
    handleCancel() {
      this.$emit('update:visible', false);
    },
    async handleSubmit() {
      if (this.localReview.rating === 0) {
        alert('请先评分！');
        return;
      }
      try {
        const payload = {
          appointmentId: this.appointmentId,
          userId: this.userId,
          rating: this.localReview.rating,
          comment: this.localReview.comment,
        };
        await axios.post(`${API_BASE}/reviews`, payload);
        alert('评价提交成功！');
        this.$emit('submitted');
        this.$emit('update:visible', false);
      } catch (err) {
        console.error('提交评价失败', err);
        alert('提交失败，请稍后重试');
      }
    },
    async fetchReview() {
      console.log("[fetchReview] 执行了");
      if (this.readonly) {
        console.log("fetchReview: appointmentId=", this.appointmentId, "userId=", this.userId);
        try {
          const res = await axios.get(`${API_BASE}/reviews/${this.appointmentId}/${this.userId}`);
          console.log("fetchReview response:", res.data);
          const review = res.data;
          this.localReview.rating = review.rating;
          this.localReview.comment = review.comment;
        } catch (err) {
          console.error("获取评价失败", err);
        }
      }
    }
  }
};
</script>




<style scoped>
.overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.dialog {
  background: #fff;
  padding: 32px 36px 28px;
  width: 440px;
  border-radius: 16px;
  box-sizing: border-box;
  box-shadow: 0 20px 45px rgba(0, 0, 0, 0.15);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  transition: transform 0.25s ease;
}

.dialog:hover {
  transform: translateY(-4px);
}

h3 {
  margin: 0 0 22px 0;
  font-weight: 700;
  font-size: 24px;
  color: #222;
  text-align: center;
  letter-spacing: 0.02em;
  user-select: none;
}

.rating {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
  font-size: 38px;
  color: #ddd;
  user-select: none;
  gap: 14px;
}

.star {
  cursor: pointer;
  transition: color 0.25s ease, transform 0.2s ease;
  color: #ddd;
  transform: scale(1);
  filter: drop-shadow(0 0 1px rgba(0,0,0,0.05));
}

.star.filled,
.star:hover,
.star:hover ~ .star {
  color: #ffb347;
}

.star:hover,
.star:focus {
  transform: scale(1.35);
  color: #ffb347;
  filter: drop-shadow(0 0 4px #ffb347aa);
}

.comment-box {
  width: 100%;
  resize: vertical;
  font-size: 16px;
  padding: 14px 18px;
  border: 1.6px solid #ccc;
  border-radius: 10px;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  transition: border-color 0.3s ease, box-shadow 0.3s ease;
  min-height: 120px;
  color: #444;
  line-height: 1.5;
  background-color: #fafafa;
}

.comment-box::placeholder {
  color: #bbb;
  font-style: italic;
}

.comment-box:focus {
  outline: none;
  border-color: #ffb347;
  box-shadow: 0 0 12px rgba(255, 179, 71, 0.5);
  background-color: #fffef9;
}

.dialog-footer {
  margin-top: 28px;
  text-align: center;
}

.btn {
  min-width: 120px;
  padding: 12px 0;
  border-radius: 30px;
  font-size: 17px;
  font-weight: 700;
  cursor: pointer;
  border: none;
  transition: all 0.35s ease;
  user-select: none;
  margin: 0 18px;
  box-shadow: 0 6px 15px rgba(0, 0, 0, 0.12);
  letter-spacing: 0.04em;
}

.cancel-btn {
  background: #f0f0f0;
  color: #666;
  box-shadow: none;
}

.cancel-btn:hover {
  background: #dcdcdc;
  color: #333;
}

.submit-btn {
  background: linear-gradient(135deg, #ffb347 0%, #ffcc70 100%);
  color: #fff;
  box-shadow: 0 10px 18px rgba(255, 179, 71, 0.7);
}

.submit-btn:hover {
  background: linear-gradient(135deg, #ffcc70 0%, #ffb347 100%);
  box-shadow: 0 12px 22px rgba(255, 179, 71, 0.85);
}

.submit-btn:disabled {
  background: #ffd9a8;
  box-shadow: none;
  cursor: not-allowed;
  color: #fff9f7;
}
</style>
