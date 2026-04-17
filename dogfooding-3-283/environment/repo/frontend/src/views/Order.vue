<template>
  <div class="order">
    <h2>我的订单</h2>

    <div class="order-tabs">
      <el-radio-group v-model="currentStatus" @change="handleStatusChange">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="0">待支付</el-radio-button>
        <el-radio-button :label="1">已支付</el-radio-button>
        <el-radio-button :label="2">待发货</el-radio-button>
        <el-radio-button :label="3">已发货</el-radio-button>
        <el-radio-button :label="4">已完成</el-radio-button>
        <el-radio-button :label="5">已取消</el-radio-button>
      </el-radio-group>
    </div>

    <div v-if="orders.length === 0" class="empty-order">
      <el-empty description="暂无订单" />
    </div>

    <div v-else class="order-list">
      <div
        v-for="order in orders"
        :key="order.id"
        class="order-card"
      >
        <div class="order-header">
          <div class="order-info">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-time">{{ order.createTime }}</span>
          </div>
          <el-tag :type="getStatusType(order.status)">
            {{ order.statusText }}
          </el-tag>
        </div>

        <div class="order-items">
          <div
            v-for="item in order.items"
            :key="item.id"
            class="order-item"
            @click="goToDetail(order.orderNo)"
          >
            <img
              :src="item.productImage || 'https://via.placeholder.com/80x80?text=No+Image'"
              class="item-image"
              alt="商品图片"
            />
            <div class="item-info">
              <h4>{{ item.productName }}</h4>
              <p v-if="item.specifications" class="item-spec">
                {{ formatSpecs(item.specifications) }}
              </p>
            </div>
            <div class="item-price">
              <p>¥{{ item.productPrice }}</p>
              <p class="item-quantity">x{{ item.quantity }}</p>
            </div>
          </div>
        </div>

        <div class="order-footer">
          <div class="order-total">
            <span>共 {{ order.items.length }} 件商品</span>
            <span class="total-amount">
              实付: <strong>¥{{ order.payAmount }}</strong>
            </span>
          </div>
          <div class="order-actions">
            <el-button
              v-if="order.status === 0"
              type="primary"
              @click="handlePay(order)"
            >
              立即支付
            </el-button>
            <el-button
              v-if="order.status === 0"
              @click="handleCancel(order)"
            >
              取消订单
            </el-button>
            <el-button @click="goToDetail(order.orderNo)">
              查看详情
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />
    </div>

    <el-dialog
      v-model="payDialogVisible"
      title="订单支付"
      width="400px"
    >
      <div class="pay-dialog">
        <p>订单号: {{ currentOrder?.orderNo }}</p>
        <p class="pay-amount">支付金额: <strong>¥{{ currentOrder?.payAmount }}</strong></p>
        <el-radio-group v-model="payType">
          <el-radio :label="1">支付宝</el-radio>
          <el-radio :label="2">微信支付</el-radio>
          <el-radio :label="3">银行卡</el-radio>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="cancelDialogVisible"
      title="取消订单"
      width="400px"
    >
      <el-input
        v-model="cancelReason"
        type="textarea"
        placeholder="请输入取消原因（选填）"
        :rows="3"
      />
      <template #footer>
        <el-button @click="cancelDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmCancel">确认取消</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderList, payOrder, cancelOrder } from '@/api/order'

const router = useRouter()

const orders = ref([])
const currentStatus = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const payDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const currentOrder = ref(null)
const payType = ref(1)
const cancelReason = ref('')

const fetchOrders = async () => {
  try {
    const params = {
      current: currentPage.value,
      size: pageSize.value,
      status: currentStatus.value
    }
    const data = await getOrderList(params)
    orders.value = data.records
    total.value = data.total
  } catch (error) {
    console.error('获取订单失败:', error)
  }
}

const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'primary',
    4: 'success',
    5: 'info'
  }
  return types[status] || 'info'
}

const formatSpecs = (specs) => {
  if (!specs) return ''
  return Object.entries(specs).map(([key, value]) => `${key}: ${value}`).join('; ')
}

const handleStatusChange = () => {
  currentPage.value = 1
  fetchOrders()
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchOrders()
}

const goToDetail = (orderNo) => {
  router.push(`/order/${orderNo}`)
}

const handlePay = (order) => {
  currentOrder.value = order
  payType.value = 1
  payDialogVisible.value = true
}

const confirmPay = async () => {
  try {
    await payOrder({
      orderNo: currentOrder.value.orderNo,
      payType: payType.value
    })
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    fetchOrders()
  } catch (error) {
    console.error('支付失败:', error)
  }
}

const handleCancel = (order) => {
  currentOrder.value = order
  cancelReason.value = ''
  cancelDialogVisible.value = true
}

const confirmCancel = async () => {
  try {
    await cancelOrder(currentOrder.value.orderNo, { reason: cancelReason.value })
    ElMessage.success('订单已取消')
    cancelDialogVisible.value = false
    fetchOrders()
  } catch (error) {
    console.error('取消订单失败:', error)
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.order {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.order h2 {
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.order-tabs {
  margin-bottom: 20px;
}

.empty-order {
  padding: 60px 0;
}

.order-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f5f5f5;
}

.order-info {
  display: flex;
  gap: 20px;
  color: #666;
  font-size: 14px;
}

.order-no {
  font-weight: bold;
}

.order-items {
  padding: 20px;
}

.order-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
}

.order-item:last-child {
  border-bottom: none;
}

.item-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.item-info {
  flex: 1;
}

.item-info h4 {
  font-size: 14px;
  margin-bottom: 5px;
}

.item-spec {
  font-size: 12px;
  color: #999;
}

.item-price {
  text-align: right;
  width: 100px;
}

.item-quantity {
  color: #999;
  font-size: 12px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
}

.order-total {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #666;
}

.total-amount {
  font-size: 16px;
}

.total-amount strong {
  color: #f56c6c;
  font-size: 20px;
}

.order-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.pay-dialog {
  text-align: center;
}

.pay-dialog p {
  margin-bottom: 15px;
}

.pay-amount {
  font-size: 18px;
  color: #f56c6c;
}

.pay-amount strong {
  font-size: 24px;
}
</style>
