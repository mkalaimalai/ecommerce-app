"use client";

import Link from "next/link";
import { Product } from "@/types";
import { formatCurrency } from "@/lib/utils";
import { useCart } from "@/context/CartContext";
import { useState } from "react";

function StarRating({ rating, count }: { rating: number; count: number }) {
  const stars = [];
  for (let i = 1; i <= 5; i++) {
    if (i <= Math.floor(rating)) {
      stars.push(<span key={i} className="text-amber-400">&#9733;</span>);
    } else if (i - rating < 1) {
      stars.push(<span key={i} className="text-amber-400">&#9733;</span>);
    } else {
      stars.push(<span key={i} className="text-gray-300">&#9733;</span>);
    }
  }
  return (
    <div className="flex items-center gap-1 text-sm">
      <div className="flex">{stars}</div>
      <span className="text-blue-600">{count.toLocaleString()}</span>
    </div>
  );
}

export default function ProductCard({ product }: { product: Product }) {
  const { addToCart } = useCart();
  const [added, setAdded] = useState(false);

  const handleAddToCart = async (e: React.MouseEvent) => {
    e.preventDefault();
    await addToCart(product.id, 1);
    setAdded(true);
    setTimeout(() => setAdded(false), 1500);
  };

  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  return (
    <Link
      href={`/products/${product.id}`}
      className="group block bg-white rounded-lg border hover:shadow-lg transition p-4"
    >
      <div className="aspect-square bg-gray-100 rounded-md mb-3 flex items-center justify-center overflow-hidden">
        <div className="text-6xl text-gray-300">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-20 w-20" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
          </svg>
        </div>
      </div>

      <h3 className="text-sm font-medium text-gray-900 line-clamp-2 group-hover:text-blue-600 mb-1">
        {product.name}
      </h3>

      <StarRating rating={product.rating} count={product.reviewCount} />

      <div className="mt-1">
        {discount > 0 && (
          <span className="text-xs bg-red-600 text-white px-1.5 py-0.5 rounded mr-2">
            {discount}% off
          </span>
        )}
        <span className="text-lg font-bold text-gray-900">
          {formatCurrency(product.price)}
        </span>
        {product.originalPrice && (
          <span className="text-sm text-gray-500 line-through ml-2">
            {formatCurrency(product.originalPrice)}
          </span>
        )}
      </div>

      {product.prime && (
        <div className="mt-1 text-xs font-bold text-blue-600">
          Prime
          <span className="font-normal text-gray-600 ml-1">FREE Delivery</span>
        </div>
      )}

      {product.inStock ? (
        <p className="text-xs text-green-700 mt-1">In Stock</p>
      ) : (
        <p className="text-xs text-red-600 mt-1">Out of Stock</p>
      )}

      <button
        onClick={handleAddToCart}
        disabled={!product.inStock}
        className="mt-2 w-full py-1.5 px-3 bg-amber-400 hover:bg-amber-500 text-gray-900 text-sm font-medium rounded transition disabled:opacity-50 disabled:cursor-not-allowed"
      >
        {added ? "Added!" : "Add to Cart"}
      </button>
    </Link>
  );
}
