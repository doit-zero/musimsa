<template>
  <div class="signup-container">
    <div class="signup-card">
      <h1>회원가입</h1>
      <form @submit.prevent="signup">
        <input type="text" placeholder="아이디" v-model="loginId" />
        <input type="password" placeholder="비밀번호" v-model="password" />
        <input type="text" placeholder="주소" v-model="address" />
        <button type="submit">회원가입</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useAuthStore } from '../store/auth'
import axios from 'axios'
import { useRouter } from 'vue-router'

const router = useRouter()
const authStore = useAuthStore() 

const loginId = ref('')
const address = ref('')
const password = ref('')

async function signup() {
  const res = await axios.post(
      'http://localhost:8001/users',
      {
        loginId: loginId.value,
        password: password.value,
        address : address.value
      },
      {
        headers: {
          'Content-Type': 'application/json'
        }
      }    
  )
  authStore.setToken(res.data.token)
  
  router.push({name: 'HomePage'})
}
</script>


<style scoped>
.signup-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh; /* 화면 중앙 */
  background: #f0f2f5;
}

.signup-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(0,0,0,0.1);
  width: 320px;
  text-align: center;
}

.signup-card h1 {
  margin-bottom: 30px;
  color: #333;
}

.signup-card form {
  display: flex;
  flex-direction: column;
}

.signup-card input {
  padding: 12px 15px;
  margin-bottom: 15px;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 16px;
}

.signup-card input:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 5px rgba(0,123,255,0.3);
}

.signup-card button {
  padding: 12px;
  border: none;
  border-radius: 8px;
  background-color: #007bff;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.signup-card button:hover {
  background-color: #0056b3;
}
</style>