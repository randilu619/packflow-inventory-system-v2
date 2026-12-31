import { post } from './http'

export const getCategories = (params = { page: 1, limit: 200 }) => {
  return post('/app/Categories/index', {
    page: params.page ?? 1,
    limit: params.limit ?? 200,
    ...(params.name ? { name: params.name } : {}),
  })
}

export const addCategory = (data) => {
  return post('/app/Categories/add', data)
}

export const updateCategory = (data) => {
  return post('/app/Categories/update', data)
}

export function deleteCategory(id) {
  return post('/app/Categories/delete', { id })
}