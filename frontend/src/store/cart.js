import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getCartList, addToCart, updateCartItem, deleteCartItem, updateSelected, selectAll } from '@/api/cart'

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])
  const totalCount = computed(() => cartItems.value.length)
  const selectedCount = computed(() => cartItems.value.filter(item => item.selected === 1).length)
  const selectedAmount = computed(() => {
    return cartItems.value
      .filter(item => item.selected === 1)
      .reduce((sum, item) => sum + parseFloat(item.totalPrice || 0), 0)
  })
  const allSelected = computed(() => {
    return cartItems.value.length > 0 && cartItems.value.every(item => item.selected === 1)
  })

  const fetchCartList = async () => {
    try {
      const data = await getCartList()
      cartItems.value = data.cartItems || []
    } catch (error) {
      console.error('获取购物车失败:', error)
    }
  }

  const addCartItem = async (productId, quantity, specifications) => {
    await addToCart({ productId, quantity, specifications })
    await fetchCartList()
  }

  const updateItemQuantity = async (cartId, quantity) => {
    await updateCartItem({ cartId, quantity })
    await fetchCartList()
  }

  const removeCartItem = async (cartId) => {
    await deleteCartItem(cartId)
    await fetchCartList()
  }

  const toggleItemSelected = async (cartId, selected) => {
    await updateSelected({ cartId, selected })
    await fetchCartList()
  }

  const toggleSelectAll = async (selected) => {
    await selectAll(selected)
    await fetchCartList()
  }

  return {
    cartItems,
    totalCount,
    selectedCount,
    selectedAmount,
    allSelected,
    fetchCartList,
    addCartItem,
    updateItemQuantity,
    removeCartItem,
    toggleItemSelected,
    toggleSelectAll
  }
})
