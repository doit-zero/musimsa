import { createRouter, createWebHistory } from 'vue-router'
import ProductRegistPage from '../components/ProductRegistPage.vue'
import HomePage from '../components/HomePage.vue'
import SignupPage from '../components/SignupPage.vue'
import LoginPage from '../components/LoginPage.vue'
import ProductDetailPage from '../components/ProductDetailPage.vue'

const routes = [
  { path: '/', name: 'HomePage',component: HomePage },
  { path: '/signup', name: 'SignupPage', component: SignupPage },
  { path: '/login', name: 'LoginPage' , component: LoginPage },
  { path: '/products/:productId', name: 'ProductDetailPage', component: ProductDetailPage },
  { path: '/editor', component: ProductRegistPage },  

]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router