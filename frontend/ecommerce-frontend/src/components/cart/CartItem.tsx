"use client";

import Link from "next/link";
import { CartItem as CartItemType } from "@/types";
import { formatCurrency } from "@/lib/utils";
import { useCart } from "@/context/CartContext";

export default function CartItem({ item }: { item: CartItemType }) {
  const { updateQuantity, removeFromCart } = useCart();

  return (
    <div className="flex gap-4 py-4 border-b">
      <Link
        href={`/products/${item.productId}`}
        className="w-24 h-24 bg-gray-100 rounded flex-shrink-0 flex items-center justify-center"
      >
        <svg xmlns="http://www.w3.org/2000/svg" className="h-12 w-12 text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
        </svg>
      </Link>

      <div className="flex-1 min-w-0">
        <Link
          href={`/products/${item.productId}`}
          className="text-sm font-medium text-gray-900 hover:text-blue-600 line-clamp-2"
        >
          {item.product.name}
        </Link>

        {item.product.inStock ? (
          <p className="text-xs text-green-700 mt-1">In Stock</p>
        ) : (
          <p className="text-xs text-red-600 mt-1">Out of Stock</p>
        )}

        <div className="flex items-center gap-3 mt-2">
          <div className="flex items-center border rounded">
            <button
              onClick={() => updateQuantity(item.productId, item.quantity - 1)}
              className="px-2 py-1 text-gray-600 hover:bg-gray-100"
            >
              -
            </button>
            <span className="px-3 py-1 text-sm font-medium border-x">
              {item.quantity}
            </span>
            <button
              onClick={() => updateQuantity(item.productId, item.quantity + 1)}
              className="px-2 py-1 text-gray-600 hover:bg-gray-100"
            >
              +
            </button>
          </div>

          <button
            onClick={() => removeFromCart(item.productId)}
            className="text-sm text-red-600 hover:text-red-800"
          >
            Remove
          </button>
        </div>
      </div>

      <div className="text-right flex-shrink-0">
        <p className="font-bold text-gray-900">
          {formatCurrency(item.product.price * item.quantity)}
        </p>
        {item.quantity > 1 && (
          <p className="text-xs text-gray-500">
            {formatCurrency(item.product.price)} each
          </p>
        )}
      </div>
    </div>
  );
}
