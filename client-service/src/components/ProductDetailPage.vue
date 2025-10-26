<template>
  <div class="product-detail-container">
    <h1>상품 상세</h1>
    <div v-if="htmlContent" v-html="htmlContent"></div>
    <p v-else>로딩 중...</p>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const productId = route.params.productId
console.log(productId)
const htmlContent = ref('')

onMounted(async () => {
  try {
    const res = await axios.get(`http://localhost:8001/products/${productId}`)
    htmlContent.value = res.data.htmlContent  // 서버에서 HTML 반환
  } catch (err) {
    console.error('상품 상세 불러오기 실패:', err)
  }
})
</script>

<style scoped>
.product-detail-container {
  max-width: 800px;
  margin: 20px auto;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(0,0,0,0.1);
}
</style>
