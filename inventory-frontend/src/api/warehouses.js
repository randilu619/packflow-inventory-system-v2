import { post } from './http'

export const getWarehouses = (params = { page: 1, limit: 100 }) => {
  return post('/app/Warehouses/index', {
    page: params.page ?? 1,
    limit: params.limit ?? 100,
    ...(params.code ? { code: params.code } : {}),
    ...(params.name ? { name: params.name } : {}),
  })
}

export const addWarehouse = (data) => {
  return post('/app/Warehouses/add', data)
}

export const updateWarehouse = (data) => {
  return post('/app/Warehouses/update', data)
}

export const deleteWarehouse = (id) => {
  return post('/app/Warehouses/delete', { id })
}