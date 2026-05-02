export interface User {
  id: string;
  name: string;
  email: string;
  password: string;
}

export interface Product {
  id: string;
  name: string;
  description: string;
  price: number;
  originalPrice?: number;
  currency: string;
  images: string[];
  category: string;
  rating: number;
  reviewCount: number;
  inStock: boolean;
  stockCount: number;
  seller: string;
  features: string[];
  prime: boolean;
}

export interface CartItem {
  productId: string;
  product: Product;
  quantity: number;
}

export interface Cart {
  userId: string;
  items: CartItem[];
  updatedAt: string;
}

export interface Address {
  fullName: string;
  line1: string;
  line2?: string;
  city: string;
  state: string;
  zipCode: string;
  country: string;
}

export type OrderStatus =
  | "PENDING_PAYMENT"
  | "PAYMENT_CONFIRMED"
  | "PROCESSING"
  | "SHIPPED"
  | "OUT_FOR_DELIVERY"
  | "DELIVERED"
  | "CANCELLED";

export interface TrackingEvent {
  status: OrderStatus;
  timestamp: string;
  description: string;
}

export interface Order {
  id: string;
  userId: string;
  items: CartItem[];
  shippingAddress: Address;
  status: OrderStatus;
  paymentId: string | null;
  subtotal: number;
  shipping: number;
  tax: number;
  total: number;
  createdAt: string;
  updatedAt: string;
  trackingEvents: TrackingEvent[];
}

export interface Payment {
  id: string;
  orderId: string;
  amount: number;
  method: "CREDIT_CARD" | "DEBIT_CARD";
  status: "SUCCESS" | "FAILED" | "PENDING";
  last4: string;
  processedAt: string;
}

export interface Review {
  id: string;
  productId: string;
  userId: string;
  rating: number;
  title: string;
  comment: string;
  verified: boolean;
  helpful: number;
  createdAt: string;
}

export interface ProductRating {
  productId: string;
  averageRating: number;
  totalReviews: number;
}

export interface Notification {
  id: string;
  userId: string;
  type: string;
  channel: string;
  subject: string;
  message: string;
  status: string;
  sentAt: string;
}

export interface Recommendation {
  productId: string;
  productName: string;
  categoryName: string;
  score: number;
}
