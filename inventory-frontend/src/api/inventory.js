import { post } from './http'

export const getInventoryIndex = (data = {}) => {
  return post('/app/Inventory/index', data)
}

export const evictInventoryCache = () => {
  return post('/app/Inventory/evict', {})
}