"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import Link from "next/link";
import { Product } from "@/types";
import { formatCurrency } from "@/lib/utils";
import { useCart } from "@/context/CartContext";
import ReviewList from "@/components/reviews/ReviewList";

export default function ProductDetailPage() {
  const params = useParams();
  const { addToCart } = useCart();
  const [product, setProduct] = useState<Product | null>(null);
  const [loading, setLoading] = useState(true);
  const [quantity, setQuantity] = useState(1);
  const [added, setAdded] = useState(false);

  useEffect(() => {
    const fetchProduct = async () => {
      const res = await fetch(`/api/products/${params.id}`);
      if (res.ok) {
        setProduct(await res.json());
      }
      setLoading(false);
    };
    fetchProduct();
  }, [params.id]);

  const handleAddToCart = async () => {
    if (!product) return;
    await addToCart(product.id, quantity);
    setAdded(true);
    setTimeout(() => setAdded(false), 2000);
  };

  if (loading) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-8">
        <div className="animate-pulse grid md:grid-cols-2 gap-8">
          <div className="aspect-square bg-gray-200 rounded-lg" />
          <div className="space-y-4">
            <div className="h-8 bg-gray-200 rounded w-3/4" />
            <div className="h-4 bg-gray-200 rounded w-1/2" />
            <div className="h-6 bg-gray-200 rounded w-1/4" />
          </div>
        </div>
      </div>
    );
  }

  if (!product) {
    return (
      <div className="max-w-6xl mx-auto px-4 py-16 text-center">
        <h1 className="text-2xl font-bold mb-4">Product Not Found</h1>
        <Link href="/products" className="text-blue-600 hover:underline">
          Back to products
        </Link>
      </div>
    );
  }

  const discount = product.originalPrice
    ? Math.round(((product.originalPrice - product.price) / product.originalPrice) * 100)
    : 0;

  const stars = [];
  for (let i = 1; i <= 5; i++) {
    stars.push(
      <span key={i} className={i <= Math.round(product.rating) ? "text-amber-400" : "text-gray-300"}>
        &#9733;
      </span>
    );
  }

  return (
    <div className="max-w-6xl mx-auto px-4 py-8">
      <nav className="text-sm text-gray-500 mb-6">
        <Link href="/products" className="hover:text-blue-600">
          Products
        </Link>
        <span className="mx-2">/</span>
        <Link href={`/products?category=${encodeURIComponent(product.category)}`} className="hover:text-blue-600">
          {product.category}
        </Link>
        <span className="mx-2">/</span>
        <span className="text-gray-900">{product.name}</span>
      </nav>

      <div className="grid md:grid-cols-2 gap-8">
        {/* Product Image */}
        <div className="aspect-square bg-gray-100 rounded-lg flex items-center justify-center">
          <svg xmlns="http://www.w3.org/2000/svg" className="h-32 w-32 text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
          </svg>
        </div>

        {/* Product Info */}
        <div>
          <h1 className="text-2xl font-bold text-gray-900 mb-2">{product.name}</h1>

          <div className="flex items-center gap-2 mb-3">
            <div className="flex text-lg">{stars}</div>
            <span className="text-sm text-blue-600">
              {product.reviewCount.toLocaleString()} ratings
            </span>
          </div>

          <div className="border-t border-b py-3 mb-4">
            {discount > 0 && (
              <div className="flex items-center gap-2 mb-1">
                <span className="text-sm bg-red-600 text-white px-2 py-0.5 rounded">
                  {discount}% off
                </span>
                <span className="text-sm text-gray-500">
                  List Price: <span className="line-through">{formatCurrency(product.originalPrice!)}</span>
                </span>
              </div>
            )}
            <div className="text-3xl font-bold text-gray-900">
              {formatCurrency(product.price)}
            </div>
            {product.prime && (
              <div className="mt-1 text-sm">
                <span className="font-bold text-blue-600">Prime</span>
                <span className="text-gray-600 ml-1">FREE Delivery</span>
              </div>
            )}
          </div>

          <p className="text-gray-700 mb-4">{product.description}</p>

          <div className="mb-4">
            <h3 className="font-medium text-gray-900 mb-2">About this item</h3>
            <ul className="list-disc list-inside space-y-1 text-sm text-gray-700">
              {product.features.map((feature, i) => (
                <li key={i}>{feature}</li>
              ))}
            </ul>
          </div>

          <div className="bg-gray-50 rounded-lg p-4 border">
            <div className="mb-3">
              {product.inStock ? (
                <span className="text-green-700 font-medium">In Stock</span>
              ) : (
                <span className="text-red-600 font-medium">Out of Stock</span>
              )}
              {product.inStock && (
                <span className="text-sm text-gray-500 ml-2">
                  ({product.stockCount} available)
                </span>
              )}
            </div>

            <div className="flex items-center gap-3 mb-3">
              <label htmlFor="quantity" className="text-sm font-medium">
                Qty:
              </label>
              <select
                id="quantity"
                value={quantity}
                onChange={(e) => setQuantity(parseInt(e.target.value))}
                className="border rounded px-2 py-1"
                disabled={!product.inStock}
              >
                {Array.from({ length: Math.min(10, product.stockCount) }).map((_, i) => (
                  <option key={i + 1} value={i + 1}>
                    {i + 1}
                  </option>
                ))}
              </select>
            </div>

            <button
              onClick={handleAddToCart}
              disabled={!product.inStock}
              className="w-full py-2 px-4 bg-amber-400 hover:bg-amber-500 text-gray-900 font-medium rounded-full transition disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {added ? "Added to Cart!" : "Add to Cart"}
            </button>
          </div>

          <p className="text-sm text-gray-500 mt-3">
            Sold by <span className="text-gray-700">{product.seller}</span>
          </p>
        </div>
      </div>

      {/* Reviews Section */}
      <div className="mt-12 border-t pt-8">
        <ReviewList productId={product.id} />
      </div>
    </div>
  );
}
