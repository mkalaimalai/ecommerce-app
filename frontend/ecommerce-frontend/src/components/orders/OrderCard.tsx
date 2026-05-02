"use client";

import Link from "next/link";
import { Order } from "@/types";
import { formatCurrency, formatDate } from "@/lib/utils";

const statusColors: Record<string, string> = {
  PENDING_PAYMENT: "bg-yellow-100 text-yellow-800",
  PAYMENT_CONFIRMED: "bg-blue-100 text-blue-800",
  PROCESSING: "bg-indigo-100 text-indigo-800",
  SHIPPED: "bg-purple-100 text-purple-800",
  OUT_FOR_DELIVERY: "bg-orange-100 text-orange-800",
  DELIVERED: "bg-green-100 text-green-800",
  CANCELLED: "bg-red-100 text-red-800",
};

const statusLabels: Record<string, string> = {
  PENDING_PAYMENT: "Pending Payment",
  PAYMENT_CONFIRMED: "Payment Confirmed",
  PROCESSING: "Processing",
  SHIPPED: "Shipped",
  OUT_FOR_DELIVERY: "Out for Delivery",
  DELIVERED: "Delivered",
  CANCELLED: "Cancelled",
};

export default function OrderCard({ order }: { order: Order }) {
  const itemCount = order.items.reduce((sum, item) => sum + item.quantity, 0);

  return (
    <div className="bg-white rounded-lg border overflow-hidden">
      <div className="bg-gray-50 px-6 py-3 flex flex-wrap items-center justify-between gap-2 text-sm">
        <div className="flex gap-6">
          <div>
            <span className="text-gray-500">Order placed</span>
            <p className="font-medium">{formatDate(order.createdAt)}</p>
          </div>
          <div>
            <span className="text-gray-500">Total</span>
            <p className="font-medium">{formatCurrency(order.total)}</p>
          </div>
          <div>
            <span className="text-gray-500">Items</span>
            <p className="font-medium">{itemCount}</p>
          </div>
        </div>
        <div className="text-right">
          <span className="text-gray-500">Order #</span>
          <p className="font-mono font-medium">{order.id}</p>
        </div>
      </div>

      <div className="px-6 py-4">
        <div className="flex items-center justify-between mb-3">
          <span className={`text-xs font-medium px-2.5 py-1 rounded-full ${statusColors[order.status] || "bg-gray-100 text-gray-800"}`}>
            {statusLabels[order.status] || order.status}
          </span>
        </div>

        <div className="flex flex-wrap gap-3 mb-3">
          {order.items.slice(0, 4).map((item) => (
            <div key={item.productId} className="flex items-center gap-2 text-sm">
              <div className="w-10 h-10 bg-gray-100 rounded flex items-center justify-center flex-shrink-0">
                <svg xmlns="http://www.w3.org/2000/svg" className="h-5 w-5 text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
                </svg>
              </div>
              <span className="text-gray-700 line-clamp-1">{item.product.name}</span>
            </div>
          ))}
          {order.items.length > 4 && (
            <span className="text-sm text-gray-500">+{order.items.length - 4} more</span>
          )}
        </div>

        <Link
          href={`/orders/${order.id}`}
          className="text-sm text-blue-600 hover:underline font-medium"
        >
          View Order Details
        </Link>
      </div>
    </div>
  );
}
