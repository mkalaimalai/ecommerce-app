"use client";

import { useState } from "react";
import { Address } from "@/types";

interface AddressFormProps {
  onSubmit: (address: Address) => void;
  disabled?: boolean;
}

export default function AddressForm({ onSubmit, disabled }: AddressFormProps) {
  const [address, setAddress] = useState<Address>({
    fullName: "",
    line1: "",
    line2: "",
    city: "",
    state: "",
    zipCode: "",
    country: "United States",
  });

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    setAddress({ ...address, [e.target.name]: e.target.value });
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSubmit(address);
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4">
      <h2 className="text-lg font-bold">Shipping Address</h2>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Full Name</label>
        <input
          name="fullName"
          value={address.fullName}
          onChange={handleChange}
          required
          disabled={disabled}
          className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
        />
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Address Line 1</label>
        <input
          name="line1"
          value={address.line1}
          onChange={handleChange}
          required
          disabled={disabled}
          placeholder="Street address, P.O. box"
          className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
        />
      </div>

      <div>
        <label className="block text-sm font-medium text-gray-700 mb-1">Address Line 2 (Optional)</label>
        <input
          name="line2"
          value={address.line2}
          onChange={handleChange}
          disabled={disabled}
          placeholder="Apt, suite, unit"
          className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">City</label>
          <input
            name="city"
            value={address.city}
            onChange={handleChange}
            required
            disabled={disabled}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">State</label>
          <input
            name="state"
            value={address.state}
            onChange={handleChange}
            required
            disabled={disabled}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
          />
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4">
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">ZIP Code</label>
          <input
            name="zipCode"
            value={address.zipCode}
            onChange={handleChange}
            required
            disabled={disabled}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
          />
        </div>
        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Country</label>
          <select
            name="country"
            value={address.country}
            onChange={handleChange}
            disabled={disabled}
            className="w-full px-3 py-2 border rounded-md focus:outline-none focus:ring-2 focus:ring-amber-400 disabled:bg-gray-100"
          >
            <option>United States</option>
            <option>Canada</option>
            <option>United Kingdom</option>
          </select>
        </div>
      </div>

      <button
        type="submit"
        disabled={disabled}
        className="w-full py-2 px-4 bg-amber-400 hover:bg-amber-500 text-gray-900 font-medium rounded-md transition disabled:opacity-50"
      >
        Continue to Payment
      </button>
    </form>
  );
}
