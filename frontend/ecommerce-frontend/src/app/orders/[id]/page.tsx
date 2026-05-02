"use client";

import { Suspense, useEffect, useState } from "react";
import { useParams, useSearchParams } from "next/navigation";
import { useSession } from "next-auth/react";
import Link from "next/link";
import { Order } from "@/types";
import { formatCurrency, formatDate } from "@/lib/utils";
import OrderTracker from "@/components/orders/OrderTracker";

export default function OrderDetailPage() {
  return (
    <Suspense fallback={<div className="max-w-4xl mx-auto px-4 py-8 animate-pulse"><div className="h-8 bg-gray-200 rounded w-1/3 mb-6" /></div>}>
      <OrderDetailContent />
    </Suspense>
  );
}

function OrderDetailContent() {
  const params = useParams();
  const searchParams = useSearchParams();
  const { data: session } = useSession();
  const [order, setOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState(true);
  const isSuccess = searchParams.get("success") === "true";

  useEffect(() => {
    if (!session) {
      setLoading(false);
      return;
    }

    const fetchOrder = async () => {
      const res = await fetch(`/api/orders/${params.id}`);
      if (res.ok) {
        setOrder(await res.json());
      }
      setLoading(false);
    };
    fetchOrder();
  }, [session, params.id]);

  if (!session) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16 text-center">
        <p className="text-gray-600">Please sign in to view this order.</p>
        <Link href="/auth/signin" className="text-blue-600 hover:underline mt-2 inline-block">
          Sign In
        </Link>
      </div>
    );
  }

  if (loading) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-8 animate-pulse">
        <div className="h-8 bg-gray-200 rounded w-1/3 mb-6" />
        <div className="h-24 bg-gray-200 rounded mb-6" />
        <div className="h-40 bg-gray-200 rounded" />
      </div>
    );
  }

  if (!order) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 className="text-2xl font-bold mb-4">Order Not Found</h1>
        <Link href="/orders" className="text-blue-600 hover:underline">
          Back to Orders
        </Link>
      </div>
    );
  }

  return (
    <div className="max-w-4xl mx-auto px-4 py-8">
      {isSuccess && (
        <div className="mb-6 p-4 bg-green-50 border border-green-200 text-green-800 rounded-lg">
          <p className="font-medium">Order placed successfully!</p>
          <p className="text-sm mt-1">Thank you for your purchase. Your order is being processed.</p>
        </div>
      )}

      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold">Order {order.id}</h1>
          <p className="text-sm text-gray-500">Placed on {formatDate(order.createdAt)}</p>
        </div>
        <Link href="/orders" className="text-sm text-blue-600 hover:underline">
          Back to Orders
        </Link>
      </div>

      {/* Order Tracking */}
      <div className="bg-white rounded-lg border p-6 mb-6">
        <h2 className="text-lg font-bold mb-4">Order Tracking</h2>
        <OrderTracker
          currentStatus={order.status}
          trackingEvents={order.trackingEvents}
        />
      </div>

      {/* Items */}
      <div className="bg-white rounded-lg border p-6 mb-6">
        <h2 className="text-lg font-bold mb-4">Items</h2>
        <div className="space-y-3">
          {order.items.map((item) => (
            <div key={item.productId} className="flex items-center justify-between py-2 border-b last:border-0">
              <div className="flex items-center gap-3">
                <div className="w-12 h-12 bg-gray-100 rounded flex items-center justify-center flex-shrink-0">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-6 w-6 text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
                  </svg>
                </div>
                <div>
                  <Link href={`/products/${item.productId}`} className="text-sm font-medium hover:text-blue-600">
                    {item.product.name}
                  </Link>
                  <p className="text-xs text-gray-500">Qty: {item.quantity}</p>
                </div>
              </div>
              <span className="font-medium text-sm">
                {formatCurrency(item.product.price * item.quantity)}
              </span>
            </div>
          ))}
        </div>
      </div>

      <div className="grid md:grid-cols-2 gap-6">
        {/* Shipping Address */}
        <div className="bg-white rounded-lg border p-6">
          <h2 className="text-lg font-bold mb-3">Shipping Address</h2>
          <p className="text-sm text-gray-700">
            {order.shippingAddress.fullName}<br />
            {order.shippingAddress.line1}<br />
            {order.shippingAddress.line2 && <>{order.shippingAddress.line2}<br /></>}
            {order.shippingAddress.city}, {order.shippingAddress.state} {order.shippingAddress.zipCode}<br />
            {order.shippingAddress.country}
          </p>
        </div>

        {/* Payment Summary */}
        <div className="bg-white rounded-lg border p-6">
          <h2 className="text-lg font-bold mb-3">Payment Summary</h2>
          <div className="space-y-2 text-sm">
            <div className="flex justify-between">
              <span className="text-gray-600">Subtotal:</span>
              <span>{formatCurrency(order.subtotal)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Shipping:</span>
              <span>{order.shipping === 0 ? "FREE" : formatCurrency(order.shipping)}</span>
            </div>
            <div className="flex justify-between">
              <span className="text-gray-600">Tax:</span>
              <span>{formatCurrency(order.tax)}</span>
            </div>
            <div className="flex justify-between font-bold text-base border-t pt-2">
              <span>Total:</span>
              <span>{formatCurrency(order.total)}</span>
            </div>
            {order.paymentId && (
              <p className="text-xs text-gray-500 mt-2">Payment ID: {order.paymentId}</p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
