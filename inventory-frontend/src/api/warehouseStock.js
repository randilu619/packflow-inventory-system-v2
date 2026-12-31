import { post } from './http'

export const getWarehouseStock = (params = { page: 1, limit: 100 }) => {
  return post('/WarehouseStock/index', params)
}

export const addWarehouseStock = (data) => {
  return post('/WarehouseStock/add', data)
}

export const updateWarehouseStock = (data) => {
  return post('/WarehouseStock/update', data)
}

export const deleteWarehouseStock = (id) => {
  return post('/WarehouseStock/delete', { id })
}