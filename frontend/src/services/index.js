import api from './api'

export const authService = {
  register: (data) => api.post('/auth/register', data),
  login: (data) => api.post('/auth/login', data),
  getProfile: () => api.get('/auth/me'),
  updateProfile: (data) => api.put('/auth/profile', data),
  uploadProfilePicture: (file) => {
    const form = new FormData()
    form.append('file', file)
    return api.post('/auth/profile/picture', form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  changePassword: (data) => api.post('/auth/change-password', data),
  forgotPassword: (data) => api.post('/auth/forgot-password', data),
  resetPassword: (data) => api.post('/auth/reset-password', data),
}

export const categoryService = {
  getAll: () => api.get('/categories'),
  getActive: () => api.get('/categories/active'),
  getById: (id) => api.get(`/categories/${id}`),
  create: (data) => api.post('/categories', data),
  update: (id, data) => api.put(`/categories/${id}`, data),
  toggle: (id) => api.patch(`/categories/${id}/toggle`),
  delete: (id) => api.delete(`/categories/${id}`),
}

export const assetService = {
  getAll: (params) => api.get('/assets', { params }),
  search: (params) => api.get('/assets/search', { params }),
  getById: (id) => api.get(`/assets/${id}`),
  getMyAssets: (params) => api.get('/assets/my', { params }),
  getByProvider: (providerId, params) => api.get(`/assets/provider/${providerId}`, { params }),
  create: (formData) => api.post('/assets', formData, { headers: { 'Content-Type': 'multipart/form-data' } }),
  update: (id, data) => api.put(`/assets/${id}`, data),
  delete: (id) => api.delete(`/assets/${id}`),
  toggleAvailability: (id) => api.patch(`/assets/${id}/availability`),
  addImages: (id, files) => {
    const form = new FormData()
    files.forEach(f => form.append('images', f))
    return api.post(`/assets/${id}/images`, form, { headers: { 'Content-Type': 'multipart/form-data' } })
  },
  deleteImage: (assetId, imageId) => api.delete(`/assets/${assetId}/images/${imageId}`),
}

export const rentalRequestService = {
  create: (data) => api.post('/rental-requests', data),
  getById: (id) => api.get(`/rental-requests/${id}`),
  getMyRequests: (params) => api.get('/rental-requests/my', { params }),
  getProviderRequests: (params) => api.get('/rental-requests/provider', { params }),
  getAllRequests: (params) => api.get('/rental-requests', { params }),
  approve: (id, note) => api.patch(`/rental-requests/${id}/approve`, null, { params: { note } }),
  reject: (id, note) => api.patch(`/rental-requests/${id}/reject`, null, { params: { note } }),
  cancel: (id) => api.patch(`/rental-requests/${id}/cancel`),
}

export const rentalService = {
  getById: (id) => api.get(`/rentals/${id}`),
  getMyRentals: (params) => api.get('/rentals/my', { params }),
  getProviderRentals: (params) => api.get('/rentals/provider', { params }),
  getAllRentals: (params) => api.get('/rentals', { params }),
  returnAsset: (id, note) => api.patch(`/rentals/${id}/return`, null, { params: { note } }),
  confirmReturn: (id) => api.patch(`/rentals/${id}/confirm-return`),
}

export const paymentService = {
  processPayment: (data) => api.post('/payments', data),
  getByRentalId: (rentalId) => api.get(`/payments/rental/${rentalId}`),
  getMyPayments: (params) => api.get('/payments/my', { params }),
  getAllPayments: (params) => api.get('/payments', { params }),
  payPlatformFee: (providerId, billingMonth) =>
    api.post(`/payments/platform-fee/${providerId}`, null, { params: { billingMonth } }),
}

export const wishlistService = {
  getMyWishlist: () => api.get('/wishlist'),
  add: (assetId) => api.post(`/wishlist/${assetId}`),
  remove: (assetId) => api.delete(`/wishlist/${assetId}`),
  isWishlisted: (assetId) => api.get(`/wishlist/${assetId}/check`),
}

export const feedbackService = {
  create: (data) => api.post('/feedback', data),
  getByAsset: (assetId, params) => api.get(`/feedback/asset/${assetId}`, { params }),
  delete: (id) => api.delete(`/feedback/${id}`),
}

export const notificationService = {
  getMyNotifications: (params) => api.get('/notifications', { params }),
  getUnreadCount: () => api.get('/notifications/unread-count'),
  markAllAsRead: () => api.patch('/notifications/mark-all-read'),
  markAsRead: (id) => api.patch(`/notifications/${id}/read`),
}

export const adminService = {
  getDashboard: () => api.get('/admin/dashboard'),
  getAllProviders: (params) => api.get('/admin/providers', { params }),
  getProviderById: (id) => api.get(`/admin/providers/${id}`),
  getAllCustomers: (params) => api.get('/admin/customers', { params }),
  getCustomerById: (id) => api.get(`/admin/customers/${id}`),
  suspendUser: (userId) => api.patch(`/admin/users/${userId}/suspend`),
  activateUser: (userId) => api.patch(`/admin/users/${userId}/activate`),
}
