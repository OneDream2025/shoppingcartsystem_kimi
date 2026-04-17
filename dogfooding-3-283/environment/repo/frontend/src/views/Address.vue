<template>
  <div class="address">
    <div class="header">
      <h2>收货地址管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加新地址
      </el-button>
    </div>

    <div v-if="addresses.length === 0" class="empty-address">
      <el-empty description="暂无收货地址">
        <el-button type="primary" @click="handleAdd">添加地址</el-button>
      </el-empty>
    </div>

    <div v-else class="address-list">
      <el-card
        v-for="addr in addresses"
        :key="addr.id"
        class="address-card"
        :class="{ 'default': addr.isDefault === 1 }"
      >
        <div class="address-header">
          <div class="receiver-info">
            <span class="name">{{ addr.receiverName }}</span>
            <span class="phone">{{ addr.receiverPhone }}</span>
            <el-tag v-if="addr.isDefault === 1" type="success" size="small">默认</el-tag>
          </div>
          <div class="address-actions">
            <el-button link type="primary" @click="handleEdit(addr)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(addr.id)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </div>
        </div>
        <div class="address-content">
          <p class="address-text">{{ addr.fullAddress }}</p>
          <p v-if="addr.zipCode" class="zip-code">邮编: {{ addr.zipCode }}</p>
        </div>
        <div v-if="addr.isDefault !== 1" class="address-footer">
          <el-button link @click="handleSetDefault(addr.id)">
            设为默认地址
          </el-button>
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑地址' : '添加地址'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="收货人" prop="receiverName">
          <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="receiverPhone">
          <el-input v-model="form.receiverPhone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="省/市/区" prop="region">
          <el-cascader
            v-model="form.region"
            :options="regionOptions"
            placeholder="请选择省市区"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="form.detailAddress"
            type="textarea"
            :rows="2"
            placeholder="请输入详细地址"
          />
        </el-form-item>
        <el-form-item label="邮编">
          <el-input v-model="form.zipCode" placeholder="请输入邮编（选填）" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getAddressList,
  addAddress,
  updateAddress,
  deleteAddress,
  setDefaultAddress
} from '@/api/address'

const addresses = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  receiverName: '',
  receiverPhone: '',
  region: [],
  detailAddress: '',
  zipCode: '',
  isDefault: 0
})

const rules = {
  receiverName: [
    { required: true, message: '请输入收货人姓名', trigger: 'blur' }
  ],
  receiverPhone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  region: [
    { required: true, message: '请选择省市区', trigger: 'change', type: 'array' }
  ],
  detailAddress: [
    { required: true, message: '请输入详细地址', trigger: 'blur' }
  ]
}

const regionOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '北京市',
        label: '北京市',
        children: [
          { value: '朝阳区', label: '朝阳区' },
          { value: '海淀区', label: '海淀区' },
          { value: '东城区', label: '东城区' },
          { value: '西城区', label: '西城区' }
        ]
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '上海市',
        label: '上海市',
        children: [
          { value: '浦东新区', label: '浦东新区' },
          { value: '黄浦区', label: '黄浦区' },
          { value: '静安区', label: '静安区' },
          { value: '徐汇区', label: '徐汇区' }
        ]
      }
    ]
  },
  {
    value: '广东省',
    label: '广东省',
    children: [
      {
        value: '广州市',
        label: '广州市',
        children: [
          { value: '天河区', label: '天河区' },
          { value: '越秀区', label: '越秀区' },
          { value: '海珠区', label: '海珠区' },
          { value: '白云区', label: '白云区' }
        ]
      },
      {
        value: '深圳市',
        label: '深圳市',
        children: [
          { value: '南山区', label: '南山区' },
          { value: '福田区', label: '福田区' },
          { value: '罗湖区', label: '罗湖区' },
          { value: '宝安区', label: '宝安区' }
        ]
      }
    ]
  },
  {
    value: '浙江省',
    label: '浙江省',
    children: [
      {
        value: '杭州市',
        label: '杭州市',
        children: [
          { value: '西湖区', label: '西湖区' },
          { value: '上城区', label: '上城区' },
          { value: '下城区', label: '下城区' },
          { value: '拱墅区', label: '拱墅区' }
        ]
      }
    ]
  }
]

const fetchAddresses = async () => {
  try {
    const data = await getAddressList()
    addresses.value = data
  } catch (error) {
    console.error('获取地址列表失败:', error)
  }
}

const resetForm = () => {
  form.id = null
  form.receiverName = ''
  form.receiverPhone = ''
  form.region = []
  form.detailAddress = ''
  form.zipCode = ''
  form.isDefault = 0
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (addr) => {
  isEdit.value = true
  form.id = addr.id
  form.receiverName = addr.receiverName
  form.receiverPhone = addr.receiverPhone
  form.region = [addr.province, addr.city, addr.district]
  form.detailAddress = addr.detailAddress
  form.zipCode = addr.zipCode || ''
  form.isDefault = addr.isDefault
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  try {
    const data = {
      receiverName: form.receiverName,
      receiverPhone: form.receiverPhone,
      province: form.region[0],
      city: form.region[1],
      district: form.region[2],
      detailAddress: form.detailAddress,
      zipCode: form.zipCode,
      isDefault: form.isDefault
    }

    if (isEdit.value) {
      data.id = form.id
      await updateAddress(data)
      ElMessage.success('地址修改成功')
    } else {
      await addAddress(data)
      ElMessage.success('地址添加成功')
    }

    dialogVisible.value = false
    fetchAddresses()
  } catch (error) {
    console.error('保存地址失败:', error)
  }
}

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该地址吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteAddress(id)
    ElMessage.success('删除成功')
    fetchAddresses()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除地址失败:', error)
    }
  }
}

const handleSetDefault = async (id) => {
  try {
    await setDefaultAddress(id)
    ElMessage.success('默认地址设置成功')
    fetchAddresses()
  } catch (error) {
    console.error('设置默认地址失败:', error)
  }
}

onMounted(() => {
  fetchAddresses()
})
</script>

<style scoped>
.address {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.empty-address {
  padding: 60px 0;
}

.address-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.address-card {
  position: relative;
  transition: all 0.3s;
}

.address-card.default {
  border: 2px solid #67c23a;
}

.address-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.address-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.receiver-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.receiver-info .name {
  font-weight: bold;
  font-size: 16px;
  color: #333;
}

.receiver-info .phone {
  color: #666;
}

.address-actions {
  display: flex;
  gap: 5px;
}

.address-content {
  margin-bottom: 15px;
}

.address-text {
  font-size: 14px;
  color: #333;
  line-height: 1.6;
}

.zip-code {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.address-footer {
  text-align: right;
  padding-top: 10px;
  border-top: 1px dashed #ebeef5;
}
</style>
