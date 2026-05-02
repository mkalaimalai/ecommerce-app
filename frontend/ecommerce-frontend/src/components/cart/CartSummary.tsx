"use client";

import Link from "next/link";
import { Cart } from "@/types";
import { formatCurrency } from "@/lib/utils";

export default function CartSummary({ cart }: { cart: Cart }) {
  const subtotal = cart.items.reduce(
    (sum, item) => sum + item.product.price * item.quantity,
    0
  );
  const itemCount = cart.items.reduce((sum, item) => sum + item.quantity, 0);

  return (
    <div className="bg-gray-50 rounded-lg border p-6">
      <h2 className="text-lg font-bold mb-4">Order Summary</h2>
      <div className="flex justify-between text-sm mb-2">
        <span>Items ({itemCount}):</span>
        <span>{formatCurrency(subtotal)}</span>
      </div>
      <div className="flex justify-between text-sm mb-2">
        <span>Shipping:</span>
        <span>{subtotal >= 35 ? "FREE" : formatCurrency(5.99)}</span>
      </div>
      <div className="border-t pt-3 mt-3 flex justify-between font-bold text-lg">
        <span>Total:</span>
        <span>{formatCurrency(subtotal + (subtotal >= 35 ? 0 : 5.99))}</span>
      </div>
      <Link
        href="/checkout"
        className="block mt-4 text-center py-2 px-4 bg-amber-400 hover:bg-amber-500 text-gray-900 font-medium rounded-full transition"
      >
        Proceed to Checkout
      </Link>
    </div>
  );
}
