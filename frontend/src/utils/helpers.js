export const formatCurrency = (amount) =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(amount)

export const formatDate = (date) =>
  date ? new Date(date).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '-'

export const formatDateTime = (date) =>
  date ? new Date(date).toLocaleString('en-IN') : '-'

export const getStatusBadgeClass = (status) => {
  const map = {
    PENDING: 'bg-warning text-dark',
    APPROVED: 'bg-success',
    REJECTED: 'bg-danger',
    ACTIVE: 'bg-primary',
    COMPLETED: 'bg-secondary',
    CANCELLED: 'bg-dark',
    RETURNED: 'bg-info text-dark',
  }
  return map[status] || 'bg-secondary'
}

export const getImageUrl = (url) => url || '/placeholder.jpg'

export const truncate = (str, n = 80) =>
  str && str.length > n ? str.substring(0, n) + '...' : str

export const renderStars = (rating) => {
  return Array.from({ length: 5 }, (_, i) => (i < Math.round(rating) ? '★' : '☆')).join('')
}
