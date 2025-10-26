<template>
  <div class="login-container">
    <div class="login-card">
      <h1>로그인</h1>
      <form @submit.prevent="login">
        <input type="text" placeholder="아이디" v-model="loginId" />
        <input type="password" placeholder="비밀번호" v-model="password" />
        <button type="submit">로그인</button>
      </form>
    </div>
  </div>
</template>

<script setup>
import axios from 'axios'
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'

const router = useRouter()
const authStore = useAuthStore() 

const loginId = ref('')
const password = ref('')

async function login() {
  try{
    const res = await axios.post(
      'http://localhost:8001/users/login',
      {
        loginId: loginId.value,
        password: password.value
      },
      {
        headers: {
          'Content-Type': 'application/json'
        }
      }
    )

    authStore.setToken(res.data.token)
    
    router.push({name: 'HomePage'})
    
  } catch (error){
    console.error('로그인 실패: ',error)
    alert('아이디 또는 비밀번호를 확인해주세요')
  } 

}
</script>


<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh; /* 화면 중앙 */
  background: #f0f2f5;
}

.login-card {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(0,0,0,0.1);
  width: 320px;
  text-align: center;
}

.login-card h1 {
  margin-bottom: 30px;
  color: #333;
}

.login-card form {
  display: flex;
  flex-direction: column;
}

.login-card input {
  padding: 12px 15px;
  margin-bottom: 15px;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 16px;
}

.login-card input:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 5px rgba(0,123,255,0.3);
}

.login-card button {
  padding: 12px;
  border: none;
  border-radius: 8px;
  background-color: #007bff;
  color: white;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.3s;
}

.login-card button:hover {
  background-color: #0056b3;
}
</style>