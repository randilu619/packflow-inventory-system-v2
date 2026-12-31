import { post } from './http'

export const getStockMovements = (params = { page: 1, limit: 100 }) => {
  return post('/StockMovements/index', params)
}

export const addStockIn = (data) => {
  return post('/StockMovements/addStock', data)
}

export const removeStockOut = (data) => {
  return post('/StockMovements/removeStock', data)
}

export const addStockMovement = (data) => {
  return post('/StockMovements/add', data)
}