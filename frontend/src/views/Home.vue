<template>
  <div class="home">
    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索商品"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>

    <div class="category-section">
      <h3>商品分类</h3>
      <div class="category-list">
        <el-tag
          v-for="cat in categories"
          :key="cat.id"
          :type="selectedCategory === cat.id ? 'primary' : 'info'"
          size="large"
          class="category-tag"
          @click="selectCategory(cat.id)"
        >
          {{ cat.name }}
        </el-tag>
        <el-tag
          type="info"
          size="large"
          class="category-tag"
          @click="selectCategory(null)"
        >
          全部
        </el-tag>
      </div>
    </div>

    <div class="product-section">
      <el-row :gutter="20">
        <el-col
          v-for="product in products"
          :key="product.id"
          :xs="24"
          :sm="12"
          :md="8"
          :lg="6"
        >
          <el-card class="product-card" @click="goToDetail(product.id)">
            <img
              :src="product.mainImage || 'https://picsum.photos/seed/placeholder/300/300'"
              class="product-image"
              alt="商品图片"
              @error="handleImageError"
            />
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.description }}</p>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span v-if="product.originalPrice" class="original-price">
                  ¥{{ product.originalPrice }}
                </span>
              </div>
              <div class="product-sales">销量: {{ product.sales }}</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        :page-sizes="[12, 24, 36]"
        layout="total, sizes, prev, pager, next"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { getProductList } from '@/api/product'
import { getCategoryTree } from '@/api/category'

const router = useRouter()

const products = ref([])
const categories = ref([])
const searchKeyword = ref('')
const selectedCategory = ref(null)
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchProducts = async () => {
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      categoryId: selectedCategory.value || undefined
    }
    const data = await getProductList(params)
    products.value = data.records
    total.value = data.total
  } catch (error) {
    console.error('获取商品列表失败:', error)
  }
}

const fetchCategories = async () => {
  try {
    const data = await getCategoryTree()
    categories.value = data.filter(cat => cat.level === 1)
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const handleSearch = () => {
  currentPage.value = 1
  fetchProducts()
}

const selectCategory = (categoryId) => {
  selectedCategory.value = categoryId
  currentPage.value = 1
  fetchProducts()
}

const handleSizeChange = (size) => {
  pageSize.value = size
  fetchProducts()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  fetchProducts()
}

const goToDetail = (id) => {
  router.push(`/product/${id}`)
}

const handleImageError = (e) => {
  e.target.src = 'https://picsum.photos/seed/error/300/300'
}

onMounted(() => {
  fetchProducts()
  fetchCategories()
})
</script>

<style scoped>
.home {
  padding: 20px 0;
}

.search-bar {
  max-width: 600px;
  margin: 0 auto 30px;
}

.category-section {
  margin-bottom: 30px;
}

.category-section h3 {
  margin-bottom: 15px;
  color: #333;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.category-tag {
  cursor: pointer;
  transition: all 0.3s;
}

.category-tag:hover {
  transform: scale(1.05);
}

.product-section {
  margin-bottom: 30px;
}

.product-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.product-image {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.product-info {
  padding: 10px 0;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-desc {
  font-size: 12px;
  color: #999;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-price {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 5px;
}

.current-price {
  font-size: 18px;
  color: #f56c6c;
  font-weight: bold;
}

.original-price {
  font-size: 14px;
  color: #999;
  text-decoration: line-through;
}

.product-sales {
  font-size: 12px;
  color: #666;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
