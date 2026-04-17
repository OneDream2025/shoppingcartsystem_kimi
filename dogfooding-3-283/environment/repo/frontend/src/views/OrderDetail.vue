<template>
  <div class="order-detail">
    <el-breadcrumb separator="/" class="breadcrumb">
      <el-breadcrumb-item :to="{ path: '/order' }">我的订单</el-breadcrumb-item>
      <el-breadcrumb-item>订单详情</el-breadcrumb-item>
    </el-breadcrumb>

    <div v-if="order" class="detail-content">
      <div class="status-section">
        <div class="status-header">
          <h2>订单{{ order.statusText }}</h2>
          <p v-if="order.status === 0" class="status-tip">
            请在30分钟内完成支付，超时订单将自动取消
          </p>
        </div>
        <div class="status-actions">
          <el-button
            v-if="order.status === 0"
            type="primary"
            size="large"
            @click="handlePay"
          >
            立即支付
          </el-button>
          <el-button
            v-if="order.status === 0"
            size="large"
            @click="handleCancel"
          >
            取消订单
          </el-button>
        </div>
      </div>

      <div class="info-section">
        <h3>订单信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">订单编号:</span>
            <span>{{ order.orderNo }}</span>
          </div>
          <div class="info-item">
            <span class="label">创建时间:</span>
            <span>{{ order.createTime }}</span>
          </div>
          <div class="info-item" v-if="order.payTime">
            <span class="label">支付时间:</span>
            <span>{{ order.payTime }}</span>
          </div>
          <div class="info-item" v-if="order.payTypeText">
            <span class="label">支付方式:</span>
            <span>{{ order.payTypeText }}</span>
          </div>
          <div class="info-item" v-if="order.deliveryTime">
            <span class="label">发货时间:</span>
            <span>{{ order.deliveryTime }}</span>
          </div>
          <div class="info-item" v-if="order.receiveTime">
            <span class="label">收货时间:</span>
            <span>{{ order.receiveTime }}</span>
          </div>
          <div class="info-item" v-if="order.cancelTime">
            <span class="label">取消时间:</span>
            <span>{{ order.cancelTime }}</span>
          </div>
          <div class="info-item" v-if="order.cancelReason">
            <span class="label">取消原因:</span>
            <span>{{ order.cancelReason }}</span>
          </div>
        </div>
      </div>

      <div class="info-section">
        <h3>收货信息</h3>
        <div class="address-info">
          <p><strong>收货人:</strong> {{ order.receiverName }}</p>
          <p><strong>手机号:</strong> {{ order.receiverPhone }}</p>
          <p><strong>收货地址:</strong> {{ order.receiverAddress }}</p>
        </div>
      </div>

      <div class="info-section">
        <h3>商品信息</h3>
        <div class="product-list">
          <div
            v-for="item in order.items"
            :key="item.id"
            class="product-item"
          >
            <img
              :src="item.productImage || 'https://via.placeholder.com/100x100?text=No+Image'"
              class="product-image"
              alt="商品图片"
            />
            <div class="product-info">
              <h4>{{ item.productName }}</h4>
              <p v-if="item.specifications" class="product-spec">
                {{ formatSpecs(item.specifications) }}
              </p>
            </div>
            <div class="product-price">
              <p>¥{{ item.productPrice }}</p>
              <p class="product-quantity">x{{ item.quantity }}</p>
            </div>
            <div class="product-total">
              ¥{{ item.totalAmount }}
            </div>
          </div>
        </div>
      </div>

      <div class="info-section">
        <h3>费用明细</h3>
        <div class="fee-list">
          <div class="fee-item">
            <span>商品总额</span>
            <span>¥{{ order.totalAmount }}</span>
          </div>
          <div class="fee-item">
            <span>运费</span>
            <span>¥{{ order.freightAmount }}</span>
          </div>
          <div class="fee-item">
            <span>优惠金额</span>
            <span>-¥{{ order.discountAmount }}</span>
          </div>
          <div class="fee-item total">
            <span>实付金额</span>
            <span class="total-amount">¥{{ order.payAmount }}</span>
          </div>
        </div>
      </div>

      <div v-if="order.remark" class="info-section">
        <h3>订单备注</h3>
        <p>{{ order.remark }}</p>
      </div>
    </div>

    <el-dialog
      v-model="payDialogVisible"
      title="订单支付"
      width="400px"
    >
      <div class="pay-dialog">
        <p>订单号: {{ order?.orderNo }}</p>
        <p class="pay-amount">支付金额: <strong>¥{{ order?.payAmount }}</strong></p>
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
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderDetail, payOrder, cancelOrder } from '@/api/order'

const route = useRoute()
const router = useRouter()

const order = ref(null)
const payDialogVisible = ref(false)
const cancelDialogVisible = ref(false)
const payType = ref(1)
const cancelReason = ref('')

const fetchOrderDetail = async () => {
  try {
    const orderNo = route.params.orderNo
    const data = await getOrderDetail(orderNo)
    order.value = data
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('订单不存在')
    router.push('/order')
  }
}

const formatSpecs = (specs) => {
  if (!specs) return ''
  return Object.entries(specs).map(([key, value]) => `${key}: ${value}`).join('; ')
}

const handlePay = () => {
  payType.value = 1
  payDialogVisible.value = true
}

const confirmPay = async () => {
  try {
    await payOrder({
      orderNo: order.value.orderNo,
      payType: payType.value
    })
    ElMessage.success('支付成功')
    payDialogVisible.value = false
    fetchOrderDetail()
  } catch (error) {
    console.error('支付失败:', error)
  }
}

const handleCancel = () => {
  cancelReason.value = ''
  cancelDialogVisible.value = true
}

const confirmCancel = async () => {
  try {
    await cancelOrder(order.value.orderNo, { reason: cancelReason.value })
    ElMessage.success('订单已取消')
    cancelDialogVisible.value = false
    fetchOrderDetail()
  } catch (error) {
    console.error('取消订单失败:', error)
  }
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped>
.order-detail {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.breadcrumb {
  margin-bottom: 20px;
}

.status-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: #fff;
  margin-bottom: 30px;
}

.status-header h2 {
  font-size: 24px;
  margin-bottom: 10px;
}

.status-tip {
  font-size: 14px;
  opacity: 0.9;
}

.status-actions {
  display: flex;
  gap: 15px;
}

.info-section {
  margin-bottom: 30px;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
}

.info-section h3 {
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
  color: #333;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  gap: 10px;
}

.info-item .label {
  color: #666;
  min-width: 80px;
}

.address-info p {
  margin-bottom: 10px;
  line-height: 1.6;
}

.product-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.product-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 4px;
}

.product-image {
  width: 100px;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
  margin-right: 15px;
}

.product-info {
  flex: 1;
}

.product-info h4 {
  font-size: 16px;
  margin-bottom: 5px;
}

.product-spec {
  font-size: 14px;
  color: #999;
}

.product-price {
  width: 120px;
  text-align: center;
}

.product-quantity {
  color: #999;
  font-size: 14px;
}

.product-total {
  width: 120px;
  text-align: right;
  font-size: 18px;
  font-weight: bold;
  color: #f56c6c;
}

.fee-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  color: #666;
}

.fee-item.total {
  padding-top: 15px;
  border-top: 1px solid #ebeef5;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.total-amount {
  color: #f56c6c;
  font-size: 24px;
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
