import { productApi, cartApi, orderApi, userApi, GATEWAY_URL } from '@/lib/api-client';

// Mock global fetch
const mockFetch = jest.fn();
global.fetch = mockFetch;

beforeEach(() => {
  mockFetch.mockReset();
  mockFetch.mockResolvedValue(new Response(JSON.stringify({}), { status: 200 }));
});

describe('api-client', () => {
  describe('productApi', () => {
    it('getAll should call correct URL with pagination params', async () => {
      await productApi.getAll({ page: 1, size: 12 });

      expect(mockFetch).toHaveBeenCalledWith(
        expect.stringContaining(`${GATEWAY_URL}/api/products?`),
        expect.objectContaining({
          headers: expect.objectContaining({ 'Content-Type': 'application/json' }),
        })
      );
      const url = mockFetch.mock.calls[0][0] as string;
      expect(url).toContain('page=0'); // Spring 0-based
      expect(url).toContain('size=12');
    });

    it('getAll should include search query when provided', async () => {
      await productApi.getAll({ q: 'widget', page: 1 });

      const url = mockFetch.mock.calls[0][0] as string;
      expect(url).toContain('name=widget');
    });

    it('getById should call correct URL', async () => {
      await productApi.getById('product-123');

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/products/product-123`,
        expect.anything()
      );
    });
  });

  describe('cartApi', () => {
    const userId = 'user-123';

    it('get should call correct URL', async () => {
      await cartApi.get(userId);

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/cart/${userId}`,
        expect.anything()
      );
    });

    it('addItem should POST to correct URL', async () => {
      const item = { productId: 'p1', productName: 'Widget', quantity: 2, unitPrice: 10 };
      await cartApi.addItem(userId, item);

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/cart/${userId}/items`,
        expect.objectContaining({ method: 'POST' })
      );
    });

    it('checkout should POST to checkout URL', async () => {
      await cartApi.checkout(userId);

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/cart/${userId}/checkout`,
        expect.objectContaining({ method: 'POST' })
      );
    });
  });

  describe('orderApi', () => {
    it('create should POST order data', async () => {
      const orderData = {
        userId: 'u1',
        items: [{ productId: 'p1', productName: 'Widget', quantity: 1, unitPrice: 10 }],
        shippingAddress: '123 Main St',
      };
      await orderApi.create(orderData);

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/orders`,
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify(orderData),
        })
      );
    });

    it('cancel should POST to cancel URL', async () => {
      await orderApi.cancel('order-123');

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/orders/order-123/cancel`,
        expect.objectContaining({ method: 'POST' })
      );
    });
  });

  describe('userApi', () => {
    it('create should POST user data', async () => {
      const userData = { email: 'test@test.com', firstName: 'John', lastName: 'Doe', password: 'secret' };
      await userApi.create(userData);

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/users`,
        expect.objectContaining({ method: 'POST' })
      );
    });

    it('getByEmail should call correct URL', async () => {
      await userApi.getByEmail('john@test.com');

      expect(mockFetch).toHaveBeenCalledWith(
        `${GATEWAY_URL}/api/users/email/john@test.com`,
        expect.anything()
      );
    });
  });

  describe('timeout handling', () => {
    it('should abort request on timeout', async () => {
      mockFetch.mockImplementation((_url: string, options?: RequestInit) => {
        return new Promise((_resolve, reject) => {
          options?.signal?.addEventListener('abort', () => reject(new Error('Aborted')));
        });
      });

      await expect(productApi.getById('slow-product')).rejects.toThrow();
    }, 10000);
  });
});
