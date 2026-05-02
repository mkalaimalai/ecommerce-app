"use client";

import { useState } from "react";

interface PaymentFormProps {
  onSubmit: (payment: { cardNumber: string; expiry: string; cvv: string; nameOnCard: string }) => void;
  disabled?: boolean;
  loading?: boolean;
}

export default function PaymentForm({ onSubmit, disabled, loading }: PaymentFormProps) {
  const [cardNumber, setCardNumber] = useState("4111 1111 1111 1111");
  const [expiry, setExpiry] = useState("12/28");
  const [cvv, setCvv] = useState("123");
  const [nameOnCard, setNameOnCard] = useState("");

  const formatCardNumber = (value: string) => {
    const digits = value.replace(/\D/g, "").slice(0, 16);
    return digits.replace(/(\d{4})(?=\d)/g, "$1 ");
  };

  const formatExpiry = (value: string) => {
    const digits = value.replace(/\D/g, "").slice(0, 4);
    if (digits.length >= 3) {
      return `${digits.slice(0, 2)}/${digits.slice(2)}`;
    }
    return digits;
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit({ cardNumber, expiry, cvv, nameOnCard });
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h2 className="text-lg font-bold">Payment Details</h2>

      <div className="p-3 bg-blue-50 border border-blue-200 rounded text-sm text-blue-700">
        Test mode — use the pre-filled card or any number. Cards ending in 0000 will be declined.
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Name on Card</label>
        <input
          value={nameOnCard}
          onChange={(e) => setNameOnCard(e.target.value)}
          required
          disabled={disabled}
          className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
        />
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Card Number</label>
        <input
          value={cardNumber}
          onChange={(e) => setCardNumber(formatCardNumber(e.target.value))}
          required
          disabled={disabled}
          placeholder="4111 1111 1111 1111"
          maxLength={19}
          className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100 font-mono"
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Expiry (MM/YY)</label>
          <input
            value={expiry}
            onChange={(e) => setExpiry(formatExpiry(e.target.value))}
            required
            disabled={disabled}
            placeholder="MM/YY"
            maxLength={5}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100 font-mono"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">CVV</label>
          <input
            value={cvv}
            onChange={(e) => setCvv(e.target.value.replace(/\D/g, "").slice(0, 4))}
            required
            disabled={disabled}
            placeholder="123"
            maxLength={4}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100 font-mono"
          />
        </div>
      </div>

      <button
        type="submit"
        disabled={disabled || loading}
        className="w-full py-3 px-4 bg-amber-400 hover:bg-amber-500 text-gray-900 font-bold rounded-full text-lg transition disabled:opacity-50"
      >
        {loading ? "Processing Payment..." : "Place Order & Pay"}
      </button>
    </form>
  );
}
