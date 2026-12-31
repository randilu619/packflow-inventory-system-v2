import { post } from './http';

export const getProducts = (params = { page: 1, limit: 100 }) => {
  return post('/Products/index', params);
};

export const getProductDetail = (id) => {
  return post('/Products/detail', { id });
};

export const addProduct = (data) => {
  return post('/Products/add', data);
};

export const updateProduct = (data) => {
  return post('/Products/update', data);
};

export const deleteProduct = (id) => {
  return post('/Products/delete', { id });
};