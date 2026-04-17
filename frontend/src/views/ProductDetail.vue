<template>
  <div class="product-detail">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
      <el-breadcrumb-item>商品详情</el-breadcrumb-item>
    </el-breadcrumb>

    <el-row :gutter="40" v-if="product">
      <el-col :span="12">
        <div class="product-gallery">
          <img
            :src="product.mainImage || 'https://picsum.photos/seed/placeholder/500/500'"
            class="main-image"
            alt="商品主图"
            @error="handleImageError"
          />
          <div class="image-list" v-if="product.images && product.images.length > 0">
            <img
              v-for="(img, index) in product.images"
              :key="index"
              :src="img"
              class="thumbnail"
              alt="商品图片"
              @error="handleImageError"
            />
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="product-info">
          <h1 class="product-title">{{ product.name }}</h1>
          <p class="product-desc">{{ product.description }}</p>
          
          <div class="price-section">
            <div class="price-row">
              <span class="price-label">价格</span>
              <span class="current-price">¥{{ product.price }}</span>
              <span v-if="product.originalPrice" class="original-price">
                ¥{{ product.originalPrice }}
              </span>
            </div>
            <div class="price-row">
              <span class="price-label">销量</span>
              <span>{{ product.sales }}件</span>
            </div>
            <div class="price-row">
              <span class="price-label">库存</span>
              <span :class="{ 'low-stock': product.stock < 10 }">
                {{ product.stock }}件
              </span>
            </div>
          </div>

          <div class="spec-section" v-if="product.specifications">
            <div
              v-for="spec in product.specifications"
              :key="spec.name"
              class="spec-item"
            >
              <span class="spec-label">{{ spec.name }}</span>
              <div class="spec-options">
                <el-radio-group v-model="selectedSpecs[spec.name]">
                  <el-radio-button
                    v-for="option in spec.options"
                    :key="option"
                    :label="option"
                  >
                    {{ option }}
                  </el-radio-button>
                </el-radio-group>
              </div>
            </div>
          </div>

          <div class="quantity-section">
            <span class="quantity-label">数量</span>
            <el-input-number
              v-model="quantity"
              :min="1"
              :max="product.stock"
              size="large"
            />
          </div>

          <div class="action-section">
            <el-button
              type="primary"
              size="large"
              :disabled="product.stock === 0"
              @click="addToCart"
            >
              <el-icon><ShoppingCart /></el-icon>
              加入购物车
            </el-button>
            <el-button
              type="danger"
              size="large"
              :disabled="product.stock === 0"
              @click="buyNow"
            >
              立即购买
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { useCartStore } from '@/store/cart'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const product = ref(null)
const quantity = ref(1)
const selectedSpecs = reactive({})

const fetchProductDetail = async () => {
  try {
    const id = route.params.id
    const data = await getProductDetail(id)
    product.value = data
    
    if (data.specifications) {
      data.specifications.forEach(spec => {
        if (spec.options && spec.options.length > 0) {
          selectedSpecs[spec.name] = spec.options[0]
        }
      })
    }
  } catch (error) {
    console.error('获取商品详情失败:', error)
    ElMessage.error('商品不存在')
    router.push('/')
  }
}

const addToCart = async () => {
  try {
    await cartStore.addCartItem(
      product.value.id,
      quantity.value,
      selectedSpecs
    )
    ElMessage.success('已加入购物车')
  } catch (error) {
    console.error('加入购物车失败:', error)
  }
}

const buyNow = async () => {
  try {
    await cartStore.addCartItem(
      product.value.id,
      quantity.value,
      selectedSpecs
    )
    router.push('/cart')
  } catch (error) {
    console.error('购买失败:', error)
  }
}

const handleImageError = (e) => {
  e.target.src = 'https://picsum.photos/seed/error/300/300'
}

onMounted(() => {
  fetchProductDetail()
})
</script>

<style scoped>
.product-detail {
  padding: 20px;
}

.breadcrumb {
  margin-bottom: 20px;
}

.product-gallery {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.main-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 15px;
}

.image-list {
  display: flex;
  gap: 10px;
  overflow-x: auto;
}

.thumbnail {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  border: 2px solid transparent;
}

.thumbnail:hover {
  border-color: #409eff;
}

.product-info {
  background: #fff;
  padding: 20px;
  border-radius: 8px;
}

.product-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 15px;
  color: #333;
}

.product-desc {
  font-size: 14px;
  color: #666;
  margin-bottom: 20px;
  line-height: 1.6;
}

.price-section {
  background: #f5f5f5;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.price-row {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.price-row:last-child {
  margin-bottom: 0;
}

.price-label {
  width: 60px;
  color: #666;
}

.current-price {
  font-size: 28px;
  color: #f56c6c;
  font-weight: bold;
  margin-right: 10px;
}

.original-price {
  font-size: 16px;
  color: #999;
  text-decoration: line-through;
}

.low-stock {
  color: #f56c6c;
  font-weight: bold;
}

.spec-section {
  margin-bottom: 20px;
}

.spec-item {
  margin-bottom: 15px;
}

.spec-label {
  display: block;
  margin-bottom: 10px;
  font-weight: bold;
  color: #333;
}

.quantity-section {
  display: flex;
  align-items: center;
  margin-bottom: 30px;
}

.quantity-label {
  margin-right: 20px;
  font-weight: bold;
}

.action-section {
  display: flex;
  gap: 15px;
}

.action-section .el-button {
  flex: 1;
  height: 50px;
  font-size: 16px;
}
</style>
