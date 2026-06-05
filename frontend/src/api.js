import axios from 'axios'

let authToken = ''

export const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  if (authToken) {
    config.headers.Authorization = `Bearer ${authToken}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload && typeof payload.code !== 'undefined' && payload.code !== 200) {
      const error = new Error(payload.message || '请求失败')
      error.response = { ...response, data: payload }
      throw error
    }
    return response
  },
  (error) => Promise.reject(error)
)

export function setAuthToken(token) {
  authToken = token || ''
}

export function clearAuth() {
  authToken = ''
}

export function assetUrl(path) {
  if (!path) return ''
  if (path.startsWith('http://') || path.startsWith('https://')) return path
  if (path.startsWith('/uploads')) return `/api${path}`
  return path
}

export async function login(form) {
  const { data } = await request.post('/auth/login', form)
  return data.data
}

export async function fetchSecurePing() {
  const { data } = await request.get('/secure/ping')
  return data
}

export async function fetchAdminDashboard(params = {}) {
  const page = params.page || 1
  const size = params.size || 8
  const [users, memberCards, transactions, coaches, courseTypes, courses, goods, wiki] = await Promise.all([
    request.get('/users'),
    request.get('/member-cards'),
    request.get('/member-card-transactions'),
    request.get('/coaches', { params: { page: params.coachPage || page, size } }),
    request.get('/course-types'),
    request.get('/courses'),
    request.get('/goods'),
    request.get('/wiki', { params: { page: params.wikiPage || page, size } })
  ])

  return {
    users: users.data.data || [],
    memberCards: memberCards.data.data || [],
    transactions: transactions.data.data || [],
    coaches: coaches.data.data?.records || [],
    coachPage: coaches.data.data,
    courseTypes: courseTypes.data.data || [],
    courses: courses.data.data || [],
    goods: goods.data.data || [],
    wiki: wiki.data.data?.records || [],
    wikiPage: wiki.data.data
  }
}

export async function fetchMemberDashboard(params = {}) {
  const page = params.page || 1
  const size = params.size || 8
  const [profile, card, transactions, coaches, courseTypes, courses, goods, wiki, courseBookings, goodsOrders, cartItems] = await Promise.all([
    request.get('/users/me'),
    request.get('/member-cards/me'),
    request.get('/member-card-transactions/me'),
    request.get('/coaches', { params: { page: params.coachPage || page, size } }),
    request.get('/course-types'),
    request.get('/courses'),
    request.get('/goods'),
    request.get('/wiki', { params: { page: params.wikiPage || page, size } }),
    request.get('/member-actions/course-bookings'),
    request.get('/member-actions/goods-orders'),
    request.get('/cart/items')
  ])

  return {
    profile: profile.data.data,
    card: card.data.data,
    transactions: transactions.data.data || [],
    coaches: coaches.data.data?.records || [],
    coachPage: coaches.data.data,
    courseTypes: courseTypes.data.data || [],
    courses: courses.data.data || [],
    goods: goods.data.data || [],
    wiki: wiki.data.data?.records || [],
    wikiPage: wiki.data.data,
    courseBookings: courseBookings.data.data || [],
    goodsOrders: goodsOrders.data.data || [],
    cartItems: cartItems.data.data || []
  }
}

export async function createResource(path, payload) {
  const { data } = await request.post(path, payload)
  if (data.data === false) {
    const error = new Error(data.message || '创建失败')
    error.response = { data }
    throw error
  }
  return data
}

export async function updateResource(path, id, payload) {
  const { data } = await request.put(`${path}/${id}`, payload)
  if (data.data === false) {
    const error = new Error(data.message || '更新失败')
    error.response = { data }
    throw error
  }
  return data
}

export async function deleteResource(path, id) {
  const { data } = await request.delete(`${path}/${id}`)
  if (data.data === false) {
    const error = new Error(data.message || '删除失败')
    error.response = { data }
    throw error
  }
  return data
}

export async function deductGoodsStock(id, quantity) {
  const { data } = await request.post(`/goods/${id}/deduct-stock`, null, {
    params: { quantity }
  })
  return data
}

export async function uploadFile(file, module) {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('module', module)
  const { data } = await request.post('/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  return data.data
}

export async function migratePasswords() {
  const { data } = await request.post('/admin/maintenance/migrate-passwords')
  return data.data
}

export async function bookCourse(courseId) {
  const { data } = await request.post(`/member-actions/courses/${courseId}/book`)
  return data.data
}

export async function buyGoods(goodsId, quantity) {
  const { data } = await request.post(`/member-actions/goods/${goodsId}/buy`, null, {
    params: { quantity }
  })
  return data.data
}

export async function addToCart(goodsId, quantity) {
  const { data } = await request.post('/cart/items', null, {
    params: { goodsId, quantity }
  })
  return data.data
}

export async function removeCartItem(goodsId) {
  const { data } = await request.delete(`/cart/items/${goodsId}`)
  return data.data
}

export async function checkoutCart() {
  const { data } = await request.post('/cart/checkout')
  return data.data
}

export async function updateCourseStatus(id, status) {
  const { data } = await request.post(`/courses/${id}/status`, null, {
    params: { status }
  })
  if (data.data === false) {
    const error = new Error(data.message || '课程状态更新失败')
    error.response = { data }
    throw error
  }
  return data
}

export async function rechargeMemberCard(id, payload) {
  const { data } = await request.post(`/member-cards/${id}/recharge`, payload)
  if (data.data === false) {
    const error = new Error(data.message || '充值失败')
    error.response = { data }
    throw error
  }
  return data
}
