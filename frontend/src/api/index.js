import axios from 'axios'
import { ElMessage } from 'element-plus'

const instance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
instance.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    const message = error.response?.data?.message || '网络错误'
    ElMessage.error(message)
    
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }
    
    return Promise.reject(error)
  }
)

const api = {
  // 用户相关
  login: (data) => instance.post('/user/login', data),
  register: (data) => instance.post('/user/register', data),
  getUserInfo: () => instance.get('/user/info'),
  updateUserInfo: (data) => instance.put('/user/info', data),
  recharge: (amount) => instance.post(`/user/recharge?amount=${amount}`),
  changePassword: (oldPassword, newPassword) => 
    instance.post(`/user/password?oldPassword=${oldPassword}&newPassword=${newPassword}`),

  // 道具相关
  getItems: (params) => instance.get('/item/list', { params }),
  getItemDetail: (id) => instance.get(`/item/detail/${id}`),
  getHotItems: (limit = 10) => instance.get(`/item/hot?limit=${limit}`),
  publishItem: (data) => instance.post('/item/publish', data),
  updateItem: (data) => instance.put('/item/update', data),
  deleteItem: (id) => instance.delete(`/item/${id}`),
  onShelf: (id) => instance.post(`/item/on-shelf/${id}`),
  offShelf: (id) => instance.post(`/item/off-shelf/${id}`),
  getMyItems: (params) => instance.get('/item/my', { params }),

  // 分类相关
  getCategories: () => instance.get('/category/list'),

  // 购物车相关
  getCart: () => instance.get('/cart/list'),
  addToCart: (data) => instance.post('/cart/add', data),
  updateCartQuantity: (id, quantity) => instance.put(`/cart/quantity/${id}?quantity=${quantity}`),
  removeFromCart: (id) => instance.delete(`/cart/${id}`),
  clearCart: () => instance.delete('/cart/clear'),

  // 订单相关
  createOrder: (data) => instance.post('/order/create', data),
  payOrder: (id) => instance.post(`/order/pay/${id}`),
  cancelOrder: (id) => instance.post(`/order/cancel/${id}`),
  confirmOrder: (id) => instance.post(`/order/confirm/${id}`),
  deliverOrder: (id) => instance.post(`/order/deliver/${id}`),
  getBuyerOrders: (params) => instance.get('/order/buy', { params }),
  getSellerOrders: (params) => instance.get('/order/sell', { params }),
  getOrderDetail: (id) => instance.get(`/order/detail/${id}`),

  // 文件上传
  uploadFile: (file) => {
    const formData = new FormData()
    formData.append('file', file)
    return instance.post('/file/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 支付相关
  balancePay: (orderId) => instance.post(`/payment/balance/${orderId}`),
  createAlipay: (orderId) => instance.post(`/payment/alipay/${orderId}`),
  createWechatPay: (orderId) => instance.post(`/payment/wechat/${orderId}`),
  mockPaySuccess: (paymentNo) => instance.post(`/payment/mock/${paymentNo}/success`),
  getPaymentStatus: (paymentNo) => instance.get(`/payment/status/${paymentNo}`),

  // 消息相关
  getMessages: (params) => instance.get('/message/list', { params }),
  getUnreadCount: () => instance.get('/message/unread-count'),
  markAsRead: (id) => instance.post(`/message/read/${id}`),
  markAllAsRead: () => instance.post('/message/read-all'),

  // 评价相关
  createReview: (data) => instance.post('/review/create', data),
  replyReview: (id, reply) => instance.post(`/review/reply/${id}?reply=${encodeURIComponent(reply)}`),
  getItemReviews: (itemId, params) => instance.get(`/review/item/${itemId}`, { params }),
  getItemRating: (itemId) => instance.get(`/review/item/${itemId}/rating`),
  getSellerReviews: (sellerId, params) => instance.get(`/review/seller/${sellerId}`, { params }),
  getSellerRating: (sellerId) => instance.get(`/review/seller/${sellerId}/rating`),
  getMyReviews: (params) => instance.get('/review/my', { params }),
  getReceivedReviews: (params) => instance.get('/review/received', { params }),
  checkReviewed: (orderId) => instance.get(`/review/check/${orderId}`),

  // 统计报表
  getPlatformOverview: () => instance.get('/statistics/overview'),
  getSalesTrend: (days = 7) => instance.get(`/statistics/sales-trend?days=${days}`),
  getHotGames: (limit = 10) => instance.get(`/statistics/hot-games?limit=${limit}`),
  getHotItemsRanking: (limit = 10) => instance.get(`/statistics/hot-items?limit=${limit}`),
  getTopSellers: (limit = 10) => instance.get(`/statistics/top-sellers?limit=${limit}`),
  getUserGrowth: (days = 7) => instance.get(`/statistics/user-growth?days=${days}`),
  getOrderStatusDist: () => instance.get('/statistics/order-status'),
  getSellerStats: () => instance.get('/statistics/seller'),

  // 管理后台
  adminGetUsers: (params) => instance.get('/admin/users', { params }),
  adminDisableUser: (id) => instance.post(`/admin/users/${id}/disable`),
  adminEnableUser: (id) => instance.post(`/admin/users/${id}/enable`),
  adminGetItems: (params) => instance.get('/admin/items', { params }),
  adminOffShelfItem: (id) => instance.post(`/admin/items/${id}/off-shelf`),
  adminDeleteItem: (id) => instance.delete(`/admin/items/${id}`),
  adminGetOrders: (params) => instance.get('/admin/orders', { params }),
  adminAddCategory: (data) => instance.post('/admin/categories', data),
  adminUpdateCategory: (id, data) => instance.put(`/admin/categories/${id}`, data),
  adminDeleteCategory: (id) => instance.delete(`/admin/categories/${id}`),
  adminBroadcast: (title, content) => 
    instance.post(`/admin/broadcast?title=${encodeURIComponent(title)}&content=${encodeURIComponent(content)}`),
  adminNotifyUser: (userId, title, content) =>
    instance.post(`/admin/notify/${userId}?title=${encodeURIComponent(title)}&content=${encodeURIComponent(content)}`)
}

export default api
