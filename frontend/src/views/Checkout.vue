<template>
  <div class="checkout">
    <h2>确认订单</h2>

    <div class="section">
      <h3>收货地址</h3>
      <div v-if="addresses.length === 0" class="no-address">
        <p>暂无收货地址，请先添加</p>
        <el-button type="primary" @click="$router.push('/address')">
          去添加地址
        </el-button>
      </div>
      <div v-else class="address-list">
        <el-radio-group v-model="selectedAddressId">
          <el-radio
            v-for="addr in addresses"
            :key="addr.id"
            :label="addr.id"
            class="address-item"
          >
            <div class="address-info">
              <div class="address-header">
                <span class="name">{{ addr.receiverName }}</span>
                <span class="phone">{{ addr.receiverPhone }}</span>
                <el-tag v-if="addr.isDefault === 1" type="success" size="small">默认</el-tag>
              </div>
              <p class="address-detail">{{ addr.fullAddress }}</p>
            </div>
          </el-radio>
        </el-radio-group>
      </div>
    </div>

    <div class="section">
      <h3>商品信息</h3>
      <div class="product-list">
        <div
          v-for="item in cartItems"
          :key="item.id"
          class="product-item"
        >
          <img
            :src="item.productImage || 'https://picsum.photos/seed/placeholder/80/80'"
            class="product-image"
            alt="商品图片"
            @error="handleImageError"
          />
          <div class="product-info">
            <h4>{{ item.productName }}</h4>
            <p v-if="item.specifications" class="spec">
              {{ formatSpecs(item.specifications) }}
            </p>
          </div>
          <div class="product-price">¥{{ item.productPrice }}</div>
          <div class="product-quantity">x{{ item.quantity }}</div>
          <div class="product-total">¥{{ item.totalPrice }}</div>
        </div>
      </div>
    </div>

    <div class="section">
      <h3>支付方式</h3>
      <el-radio-group v-model="payType">
        <el-radio :label="1">
          <el-icon><Wallet /></el-icon>
          支付宝
        </el-radio>
        <el-radio :label="2">
          <el-icon><ChatDotRound /></el-icon>
          微信支付
        </el-radio>
        <el-radio :label="3">
          <el-icon><CreditCard /></el-icon>
          银行卡
        </el-radio>
      </el-radio-group>
    </div>

    <div class="section">
      <h3>订单备注</h3>
      <el-input
        v-model="remark"
        type="textarea"
        :rows="3"
        placeholder="请输入订单备注（选填）"
        maxlength="200"
        show-word-limit
      />
    </div>

    <div class="order-summary">
      <div class="summary-row">
        <span>商品总额:</span>
        <span>¥{{ totalAmount.toFixed(2) }}</span>
      </div>
      <div class="summary-row">
        <span>运费:</span>
        <span>¥0.00</span>
      </div>
      <div class="summary-row total">
        <span>应付总额:</span>
        <span class="total-price">¥{{ totalAmount.toFixed(2) }}</span>
      </div>
      <el-button
        type="danger"
        size="large"
        class="submit-btn"
        :loading="submitting"
        :disabled="!canSubmit"
        @click="handleSubmit"
      >
        提交订单
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useCartStore } from '@/store/cart'
import { getAddressList } from '@/api/address'
import { createOrder } from '@/api/order'

const router = useRouter()
const cartStore = useCartStore()

const addresses = ref([])
const selectedAddressId = ref(null)
const payType = ref(1)
const remark = ref('')
const submitting = ref(false)

const cartItems = computed(() => {
  return cartStore.cartItems.filter(item => item.selected === 1)
})

const totalAmount = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + parseFloat(item.totalPrice || 0), 0)
})

const canSubmit = computed(() => {
  return selectedAddressId.value && cartItems.value.length > 0
})

const fetchAddresses = async () => {
  try {
    const data = await getAddressList()
    addresses.value = data
    const defaultAddr = data.find(addr => addr.isDefault === 1)
    if (defaultAddr) {
      selectedAddressId.value = defaultAddr.id
    } else if (data.length > 0) {
      selectedAddressId.value = data[0].id
    }
  } catch (error) {
    console.error('获取地址失败:', error)
  }
}

const formatSpecs = (specs) => {
  if (!specs) return ''
  return Object.entries(specs).map(([key, value]) => `${key}: ${value}`).join('; ')
}

const handleImageError = (e) => {
  e.target.src = 'https://picsum.photos/seed/error/80/80'
}

const handleSubmit = async () => {
  if (!selectedAddressId.value) {
    ElMessage.warning('请选择收货地址')
    return
  }
  if (cartItems.value.length === 0) {
    ElMessage.warning('购物车中没有选中的商品')
    return
  }

  submitting.value = true
  try {
    const orderNo = await createOrder({
      addressId: selectedAddressId.value,
      payType: payType.value,
      remark: remark.value
    })
    ElMessage.success('订单创建成功')
    await cartStore.fetchCartList()
    router.push(`/order/${orderNo}`)
  } catch (error) {
    console.error('创建订单失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (cartItems.value.length === 0) {
    ElMessage.warning('请先选择要购买的商品')
    router.push('/cart')
    return
  }
  fetchAddresses()
})
</script>

<style scoped>
.checkout {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.checkout h2 {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.section {
  margin-bottom: 30px;
}

.section h3 {
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

.no-address {
  text-align: center;
  padding: 40px;
  background: #f5f5f5;
  border-radius: 4px;
}

.no-address p {
  margin-bottom: 15px;
  color: #666;
}

.address-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.address-item {
  display: flex;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  transition: all 0.3s;
}

.address-item:hover {
  border-color: #409eff;
}

.address-info {
  margin-left: 10px;
}

.address-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 5px;
}

.address-header .name {
  font-weight: bold;
  color: #333;
}

.address-header .phone {
  color: #666;
}

.address-detail {
  color: #999;
  font-size: 14px;
}

.product-list {
  border: 1px solid #ebeef5;
  border-radius: 4px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15px;
  border-bottom: 1px solid #ebeef5;
}

.product-item:last-child {
  border-bottom: none;
}

.product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.product-info {
  flex: 1;
}

.product-info h4 {
  font-size: 14px;
  margin-bottom: 5px;
}

.product-info .spec {
  font-size: 12px;
  color: #999;
}

.product-price {
  width: 100px;
  text-align: center;
  color: #666;
}

.product-quantity {
  width: 80px;
  text-align: center;
  color: #666;
}

.product-total {
  width: 100px;
  text-align: center;
  color: #f56c6c;
  font-weight: bold;
}

.order-summary {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  border-top: 1px solid #ebeef5;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.1);
}

.summary-row {
  display: flex;
  justify-content: space-between;
  width: 300px;
  color: #666;
}

.summary-row.total {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.total-price {
  color: #f56c6c;
  font-size: 24px;
}

.submit-btn {
  width: 200px;
  height: 50px;
  font-size: 18px;
}
</style>
