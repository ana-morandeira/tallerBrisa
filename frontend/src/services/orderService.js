import { apiRequest } from './apiClient';

export function placeOrder(customer, items) {
  return apiRequest('/orders', {
    method: 'POST',
    body: JSON.stringify({
      customerName: customer.name,
      customerEmail: customer.email,
      items: items.map(({ product, quantity }) => ({ slug: product.slug, quantity }))
    })
  });
}
