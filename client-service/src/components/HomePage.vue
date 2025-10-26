<template>
    <div class="header-buttons">
    <!-- 로그인 안 됐을 때 -->
    <div v-if="!authStore.isLoggedIn()">
      <button @click="goLogin">로그인</button>
      <button @click="goSignup">회원가입</button>
    </div>

    <!-- 로그인 되었을 때 -->
    <div v-else>
      <button @click="logout">로그아웃</button>
      <button @click="goOrder">주문</button>
    </div>
  </div>

  <div class="products-container">
    <h2>무심사</h2>
    <p>추천 상품</p>
    <div class="product-grid">
      <div 
        class="product-card" 
        v-for="product in products" 
        :key="product.productId"
        @click="goToDetail(product.productId)"
      >
        <div class="product-image">
          <img 
            :src="product.thumbnailUrl"
            class="thumbnail"
          />
        </div>
        <div class="product-name">{{ product.name }}</div>
        <div class="product-price">{{ product.price }}원</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { useAuthStore } from '../store/auth'


const router = useRouter()
const authStore = useAuthStore()
const products = ref([])

onMounted(async () => {
  const url = authStore.isLoggedIn()
    ? 'http://localhost:8001/products/lightFM/5'
    : 'http://localhost:8001/products/sgs/5'
  try {
    const res = await axios.get(url, {
      headers: authStore.isLoggedIn()
        ? { Authorization: `${authStore.token}` }
        : {}
    })
    products.value = res.data
    console.log(products.value)
  } catch (err) {
    console.error('상품 조회 실패:', err)
  }  
})

function goLogin() {
  router.push({ name: 'LoginPage' })
}

function goSignup() {
  router.push({ name: 'SignupPage' })
}

function logout() {
  authStore.clearToken()
  router.go(0)
}

// function goOrder() {
//   router.push({ name: 'OrderPage' })
// }

function goToDetail(productId) {
  router.push({ name: 'ProductDetailPage', params: { productId: productId } })
}
</script>

<style scoped>
.products-container {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  text-align: center;
}

.products-container h2 {
  font-size: 28px;
  margin-bottom: 5px;
}

.products-container p {
  font-size: 16px;
  color: #555;
  margin-bottom: 20px;
}

/* 그리드 */
.product-grid {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 20px;
}

/* 카드 */
.product-card {
  width: 150px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  padding: 10px;
  text-align: center;
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0,0,0,0.2);
}

.product-image {
  width: 100%;
  height: 100px;
  background-color: #eee;
  border-radius: 8px;
  margin-bottom: 10px;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
}

.product-image img.thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 8px;
}

/* 상품 이름 */
.product-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
}
</style>
