<template>
  <div class="cart">
    <h2>我的购物车</h2>

    <div v-if="cartStore.cartItems.length === 0" class="empty-cart">
      <el-empty description="购物车是空的">
        <el-button type="primary" @click="$router.push('/')">去购物</el-button>
      </el-empty>
    </div>

    <div v-else class="cart-content">
      <div class="cart-header">
        <el-checkbox
          v-model="isAllSelected"
          @change="handleSelectAll"
        >
          全选
        </el-checkbox>
        <span class="header-product">商品信息</span>
        <span class="header-price">单价</span>
        <span class="header-quantity">数量</span>
        <span class="header-total">小计</span>
        <span class="header-action">操作</span>
      </div>

      <div class="cart-items">
        <div
          v-for="item in cartStore.cartItems"
          :key="item.id"
          class="cart-item"
        >
          <el-checkbox
            v-model="item.selected"
            :true-label="1"
            :false-label="0"
            @change="(val) => handleItemSelect(item.id, val)"
          />
          
          <div class="item-product">
            <img
              :src="item.productImage || 'https://picsum.photos/seed/placeholder/100/100'"
              class="item-image"
              alt="商品图片"
              @error="handleImageError"
            />
            <div class="item-info">
              <h4 class="item-name">{{ item.productName }}</h4>
              <p v-if="item.specifications" class="item-spec">
                {{ formatSpecs(item.specifications) }}
              </p>
            </div>
          </div>

          <div class="item-price">¥{{ item.productPrice }}</div>

          <div class="item-quantity">
            <el-input-number
              v-model="item.quantity"
              :min="1"
              :max="item.stock"
              size="small"
              @change="(val) => handleQuantityChange(item.id, val)"
            />
          </div>

          <div class="item-total">¥{{ item.totalPrice }}</div>

          <div class="item-action">
            <el-button
              type="danger"
              link
              @click="handleDelete(item.id)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>

      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox
            v-model="isAllSelected"
            @change="handleSelectAll"
          >
            全选
          </el-checkbox>
          <el-button link @click="handleDeleteSelected">
            删除选中商品
          </el-button>
        </div>
        <div class="footer-right">
          <div class="summary">
            <span>已选择 {{ cartStore.selectedCount }} 件商品</span>
            <span class="total-price">
              合计: <strong>¥{{ cartStore.selectedAmount.toFixed(2) }}</strong>
            </span>
          </div>
          <el-button
            type="danger"
            size="large"
            :disabled="cartStore.selectedCount === 0"
            @click="handleCheckout"
          >
            去结算
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useCartStore } from '@/store/cart'

const router = useRouter()
const cartStore = useCartStore()

const isAllSelected = computed({
  get: () => cartStore.allSelected,
  set: (val) => {}
})

const formatSpecs = (specs) => {
  if (!specs) return ''
  return Object.entries(specs).map(([key, value]) => `${key}: ${value}`).join('; ')
}

const handleSelectAll = async (val) => {
  try {
    await cartStore.toggleSelectAll(val ? 1 : 0)
  } catch (error) {
    console.error('全选失败:', error)
  }
}

const handleItemSelect = async (cartId, selected) => {
  try {
    await cartStore.toggleItemSelected(cartId, selected)
  } catch (error) {
    console.error('选择商品失败:', error)
  }
}

const handleQuantityChange = async (cartId, quantity) => {
  try {
    await cartStore.updateItemQuantity(cartId, quantity)
  } catch (error) {
    console.error('更新数量失败:', error)
  }
}

const handleDelete = async (cartId) => {
  try {
    await ElMessageBox.confirm('确定要删除该商品吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await cartStore.removeCartItem(cartId)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleDeleteSelected = async () => {
  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请先选择要删除的商品')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${cartStore.selectedCount} 件商品吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const selectedItems = cartStore.cartItems.filter(item => item.selected === 1)
    for (const item of selectedItems) {
      await cartStore.removeCartItem(item.id)
    }
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleCheckout = () => {
  if (cartStore.selectedCount === 0) {
    ElMessage.warning('请先选择要结算的商品')
    return
  }
  router.push('/checkout')
}

const handleImageError = (e) => {
  e.target.src = 'https://picsum.photos/seed/error/100/100'
}
</script>

<style scoped>
.cart {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.cart h2 {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.empty-cart {
  padding: 60px 0;
}

.cart-header {
  display: grid;
  grid-template-columns: 60px 2fr 120px 150px 120px 100px;
  align-items: center;
  padding: 15px 20px;
  background: #f5f5f5;
  border-radius: 4px;
  font-weight: bold;
  color: #666;
}

.cart-items {
  margin-top: 10px;
}

.cart-item {
  display: grid;
  grid-template-columns: 60px 2fr 120px 150px 120px 100px;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #ebeef5;
  transition: background 0.3s;
}

.cart-item:hover {
  background: #f5f5f5;
}

.item-product {
  display: flex;
  align-items: center;
  gap: 15px;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.item-info {
  flex: 1;
}

.item-name {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 5px;
  color: #333;
}

.item-spec {
  font-size: 12px;
  color: #999;
}

.item-price {
  color: #666;
}

.item-total {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}

.cart-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 4px;
}

.footer-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.footer-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.summary {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #666;
}

.total-price {
  font-size: 18px;
}

.total-price strong {
  color: #f56c6c;
  font-size: 24px;
}
</style>
