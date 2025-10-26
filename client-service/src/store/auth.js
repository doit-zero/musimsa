import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAuthStore = defineStore('auth',() => {
    // 토큰 상태
    const token = ref(localStorage.getItem('jwtToken') || '')

    // 토큰 저장
    function setToken(newToken){
        token.value = newToken
        localStorage.setItem('jwtToken',newToken)
    }

    // 로그아웃
    function clearToken() {
        token.value = ''
        localStorage.removeItem('jwtToken')
    }

    // 로그인 여부 체크
    function isLoggedIn() {
        return !!token.value
    }

    return { token , setToken ,clearToken , isLoggedIn }
})