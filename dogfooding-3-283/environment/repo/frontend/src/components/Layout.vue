<template>
  <div class="layout">
    <el-header class="header">
      <div class="header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon size="32"><ShoppingBag /></el-icon>
          <span>购物商城</span>
        </div>
        <div class="nav">
          <el-menu
            :default-active="activeMenu"
            mode="horizontal"
            router
            background-color="#409eff"
            text-color="#fff"
            active-text-color="#ffd04b"
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/cart">
              <el-icon><ShoppingCart /></el-icon>
              购物车
              <el-badge v-if="cartCount > 0" :value="cartCount" class="cart-badge" />
            </el-menu-item>
            <el-menu-item index="/order">
              <el-icon><Document /></el-icon>
              我的订单
            </el-menu-item>
            <el-menu-item index="/address">
              <el-icon><Location /></el-icon>
              收货地址
            </el-menu-item>
          </el-menu>
        </div>
      </div>
    </el-header>
    
    <el-main class="main">
      <router-view />
    </el-main>
    
    <el-footer class="footer">
      <p>© 2024 电商购物车系统 - 前后端分离架构</p>
    </el-footer>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useCartStore } from '@/store/cart'

const route = useRoute()
const cartStore = useCartStore()

const activeMenu = computed(() => route.path)
const cartCount = computed(() => cartStore.totalCount)

onMounted(() => {
  cartStore.fetchCartList()
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #409eff;
  padding: 0;
  position: fixed;
  width: 100%;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  color: #fff;
  font-size: 20px;
  font-weight: bold;
  cursor: pointer;
}

.logo .el-icon {
  margin-right: 10px;
}

.nav .el-menu {
  border-bottom: none;
}

.cart-badge {
  margin-left: 5px;
}

.main {
  margin-top: 60px;
  flex: 1;
  padding: 20px;
  max-width: 1200px;
  width: 100%;
  margin-left: auto;
  margin-right: auto;
}

.footer {
  background-color: #333;
  color: #fff;
  text-align: center;
  padding: 20px;
}
</style>
