const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || 'http://localhost:8080';

interface FetchOptions extends RequestInit {
  timeout?: number;
}

async function backendFetch(path: string, options: FetchOptions = {}): Promise<Response> {
  const { timeout = 5000, ...fetchOptions } = options;
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), timeout);

  try {
    const response = await fetch(`${GATEWAY_URL}${path}`, {
      ...fetchOptions,
      signal: controller.signal,
      headers: {
        'Content-Type': 'application/json',
        ...fetchOptions.headers,
      },
    });
    return response;
  } finally {
    clearTimeout(timeoutId);
  }
}

export const productApi = {
  getAll: (params: { q?: string; category?: string; page?: number; size?: number }) => {
    const searchParams = new URLSearchParams();
    if (params.q) searchParams.set('name', params.q);
    if (params.category) searchParams.set('category', params.category);
    searchParams.set('page', String((params.page || 1) - 1)); // Spring uses 0-based pages
    searchParams.set('size', String(params.size || 12));
    return backendFetch(`/api/products?${searchParams.toString()}`);
  },
  getById: (id: string) => backendFetch(`/api/products/${id}`),
  search: (query: string, page: number = 0, size: number = 12) =>
    backendFetch(`/api/products/search?name=${encodeURIComponent(query)}&page=${page}&size=${size}`),
};

export const userApi = {
  create: (data: { email: string; firstName: string; lastName: string; password: string }) =>
    backendFetch('/api/users', { method: 'POST', body: JSON.stringify(data) }),
  getByEmail: (email: string) => backendFetch(`/api/users/email/${email}`),
  getById: (id: string) => backendFetch(`/api/users/${id}`),
};

export const cartApi = {
  get: (userId: string) => backendFetch(`/api/cart/${userId}`),
  addItem: (userId: string, item: { productId: string; productName: string; quantity: number; unitPrice: number }) =>
    backendFetch(`/api/cart/${userId}/items`, { method: 'POST', body: JSON.stringify(item) }),
  updateItem: (userId: string, itemId: string, quantity: number) =>
    backendFetch(`/api/cart/${userId}/items/${itemId}`, { method: 'PUT', body: JSON.stringify({ quantity }) }),
  removeItem: (userId: string, itemId: string) =>
    backendFetch(`/api/cart/${userId}/items/${itemId}`, { method: 'DELETE' }),
  clear: (userId: string) =>
    backendFetch(`/api/cart/${userId}`, { method: 'DELETE' }),
  checkout: (userId: string) =>
    backendFetch(`/api/cart/${userId}/checkout`, { method: 'POST' }),
};

export const orderApi = {
  create: (data: { userId: string; items: Array<{ productId: string; productName: string; quantity: number; unitPrice: number }>; shippingAddress: string; notes?: string }) =>
    backendFetch('/api/orders', { method: 'POST', body: JSON.stringify(data) }),
  getById: (id: string) => backendFetch(`/api/orders/${id}`),
  getByUser: (userId: string, page: number = 0, size: number = 20) =>
    backendFetch(`/api/orders/user/${userId}?page=${page}&size=${size}`),
  updateStatus: (id: string, status: string) =>
    backendFetch(`/api/orders/${id}/status`, { method: 'PUT', body: JSON.stringify({ status }) }),
  cancel: (id: string) =>
    backendFetch(`/api/orders/${id}/cancel`, { method: 'POST' }),
};

export const paymentApi = {
  process: (data: { orderId: string; userId: string; amount: number; currency?: string; paymentMethod: string }) =>
    backendFetch('/api/payments/process', { method: 'POST', body: JSON.stringify(data) }),
  getById: (id: string) => backendFetch(`/api/payments/${id}`),
  getByOrderId: (orderId: string) => backendFetch(`/api/payments/order/${orderId}`),
};

export const shippingApi = {
  create: (data: { orderId: string; carrier: string; shippingMethod: string; originAddress: string; destinationAddress: string; shippingCost: number }) =>
    backendFetch('/api/shipping', { method: 'POST', body: JSON.stringify(data) }),
  getByOrderId: (orderId: string) => backendFetch(`/api/shipping/order/${orderId}`),
  getByTrackingNumber: (trackingNumber: string) => backendFetch(`/api/shipping/tracking/${trackingNumber}`),
};

export const reviewApi = {
  getByProduct: (productId: string, page: number = 0, size: number = 10) =>
    backendFetch(`/api/reviews/product/${productId}?page=${page}&size=${size}`),
  getProductRating: (productId: string) => backendFetch(`/api/reviews/product/${productId}/rating`),
  create: (data: { productId: string; userId: string; rating: number; title: string; comment: string }) =>
    backendFetch('/api/reviews', { method: 'POST', body: JSON.stringify(data) }),
};

export const inventoryApi = {
  getByProduct: (productId: string) => backendFetch(`/api/inventory/${productId}`),
  checkAvailability: (productId: string, quantity: number) =>
    backendFetch(`/api/inventory/${productId}/availability?quantity=${quantity}`),
};

export const searchApi = {
  search: (params: { query?: string; category?: string; minPrice?: number; maxPrice?: number; page?: number; size?: number }) => {
    const searchParams = new URLSearchParams();
    if (params.query) searchParams.set('query', params.query);
    if (params.category) searchParams.set('category', params.category);
    if (params.minPrice !== undefined) searchParams.set('minPrice', String(params.minPrice));
    if (params.maxPrice !== undefined) searchParams.set('maxPrice', String(params.maxPrice));
    searchParams.set('page', String(params.page || 0));
    searchParams.set('size', String(params.size || 12));
    return backendFetch(`/api/search/products?${searchParams.toString()}`);
  },
};

export const recommendationApi = {
  getPopular: (limit: number = 8) => backendFetch(`/api/recommendations/popular?limit=${limit}`),
  getForUser: (userId: string, limit: number = 8) => backendFetch(`/api/recommendations/user/${userId}?limit=${limit}`),
  trackView: (productId: string, userId: string) =>
    backendFetch('/api/recommendations/track/view', { method: 'POST', body: JSON.stringify({ productId, userId }) }),
};

export const notificationApi = {
  getForUser: (userId: string, page: number = 0, size: number = 20) =>
    backendFetch(`/api/notifications/user/${userId}?page=${page}&size=${size}`),
};

export { backendFetch, GATEWAY_URL };
