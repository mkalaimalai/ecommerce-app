"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useSession } from "next-auth/react";
import Link from "next/link";
import { useCart } from "@/context/CartContext";
import { formatCurrency } from "@/lib/utils";
import { Address } from "@/types";
import AddressForm from "@/components/checkout/AddressForm";
import PaymentForm from "@/components/checkout/PaymentForm";

export default function CheckoutPage() {
  const router = useRouter();
  const { data: session } = useSession();
  const { cart, clearCart, refreshCart } = useCart();
  const [step, setStep] = useState<"address" | "payment">("address");
  const [address, setAddress] = useState<Address | null>(null);
  const [error, setError] = useState("");
  const [processing, setProcessing] = useState(false);

  if (!session) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 className="text-2xl font-bold mb-4">Checkout</h1>
        <p className="text-gray-600 mb-4">Please sign in to continue.</p>
        <Link
          href="/auth/signin?callbackUrl=/checkout"
          className="inline-block px-6 py-2 bg-amber-400 hover:bg-amber-500 text-gray-900 font-medium rounded-full transition"
        >
          Sign In
        </Link>
      </div>
    );
  }

  if (!cart || cart.items.length === 0) {
    return (
      <div className="max-w-4xl mx-auto px-4 py-16 text-center">
        <h1 className="text-2xl font-bold mb-4">Your Cart is Empty</h1>
        <Link
          href="/products"
          className="inline-block px-6 py-2 bg-amber-400 hover:bg-amber-500 text-gray-900 font-medium rounded-full transition"
        >
          Continue Shopping
        </Link>
      </div>
    );
  }

  const subtotal = cart.items.reduce(
    (sum, item) => sum + item.product.price * item.quantity,
    0
  );
  const shipping = subtotal >= 35 ? 0 : 5.99;
  const tax = Math.round(subtotal * 0.08 * 100) / 100;
  const total = Math.round((subtotal + shipping + tax) * 100) / 100;

  const handleAddressSubmit = (addr: Address) => {
    setError("");
    setAddress(addr);
    setStep("payment");
  };

  const handlePaymentSubmit = async (payment: { cardNumber: string; expiry: string; cvv: string; nameOnCard: string }) => {
    if (!address) return;
    setError("");
    setProcessing(true);

    try {
      // Step 1: Create order
      const orderRes = await fetch("/api/orders", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ shippingAddress: address }),
      });

      if (!orderRes.ok) {
        const data = await orderRes.json();
        setError(data.error || "Failed to create order");
        setProcessing(false);
        return;
      }

      const order = await orderRes.json();

      // Step 2: Process payment
      const payRes = await fetch("/api/payments", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ orderId: order.id, ...payment }),
      });

      if (!payRes.ok) {
        const data = await payRes.json();
        setError(data.error || "Payment failed. Please try again.");
        setProcessing(false);
        return;
      }

      // Success — refresh cart (now empty on server) and navigate
      clearCart();
      await refreshCart();
      router.push(`/orders/${order.id}?success=true`);
    } catch {
      setError("Something went wrong. Please try again.");
      setProcessing(false);
    }
  };

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <h1 className="text-2xl font-bold mb-6">Checkout</h1>

      {/* Progress Steps */}
      <div className="flex items-center gap-4 mb-8">
        <div className={`flex items-center gap-2 ${step === "address" ? "text-amber-600 font-medium" : "text-green-600"}`}>
          <span className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold ${step === "address" ? "bg-amber-400 text-gray-900" : "bg-green-500 text-white"}`}>
            {step === "payment" ? "\u2713" : "1"}
          </span>
          Shipping
        </div>
        <div className="flex-1 h-px bg-gray-300" />
        <div className={`flex items-center gap-2 ${step === "payment" ? "text-amber-600 font-medium" : "text-gray-400"}`}>
          <span className={`w-8 h-8 rounded-full flex items-center justify-center text-sm font-bold ${step === "payment" ? "bg-amber-400 text-gray-900" : "bg-gray-200 text-gray-500"}`}>
            2
          </span>
          Payment
        </div>
      </div>

      {error && (
        <div className="mb-6 p-3 bg-red-50 border border-red-200 text-red-700 rounded text-sm">
          {error}
        </div>
      )}

      <div className="grid lg:grid-cols-3 gap-8">
        {/* Form */}
        <div className="lg:col-span-2">
          {step === "address" && (
            <AddressForm onSubmit={handleAddressSubmit} />
          )}
          {step === "payment" && (
            <div>
              {address && (
                <div className="mb-6 p-4 bg-gray-50 rounded border">
                  <div className="flex justify-between items-start">
                    <div>
                      <h3 className="text-sm font-medium text-gray-500">Shipping to:</h3>
                      <p className="text-sm mt-1">
                        {address.fullName}<br />
                        {address.line1}{address.line2 && `, ${address.line2}`}<br />
                        {address.city}, {address.state} {address.zipCode}<br />
                        {address.country}
                      </p>
                    </div>
                    <button
                      onClick={() => setStep("address")}
                      className="text-sm text-blue-600 hover:underline"
                    >
                      Change
                    </button>
                  </div>
                </div>
              )}
              <PaymentForm
                onSubmit={handlePaymentSubmit}
                loading={processing}
                disabled={processing}
              />
            </div>
          )}
        </div>

        {/* Order Summary */}
        <div>
          <div className="bg-gray-50 rounded-lg border p-6 sticky top-24">
            <h2 className="text-lg font-bold mb-4">Order Summary</h2>
            <div className="space-y-2 mb-4">
              {cart.items.map((item) => (
                <div key={item.productId} className="flex justify-between text-sm">
                  <span className="text-gray-600 line-clamp-1 flex-1 mr-2">
                    {item.product.name} x{item.quantity}
                  </span>
                  <span className="font-medium">
                    {formatCurrency(item.product.price * item.quantity)}
                  </span>
                </div>
              ))}
            </div>
            <div className="border-t pt-3 space-y-2 text-sm">
              <div className="flex justify-between">
                <span>Subtotal:</span>
                <span>{formatCurrency(subtotal)}</span>
              </div>
              <div className="flex justify-between">
                <span>Shipping:</span>
                <span>{shipping === 0 ? "FREE" : formatCurrency(shipping)}</span>
              </div>
              <div className="flex justify-between">
                <span>Tax (8%):</span>
                <span>{formatCurrency(tax)}</span>
              </div>
              <div className="flex justify-between font-bold text-lg border-t pt-2">
                <span>Total:</span>
                <span>{formatCurrency(total)}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
