"use client";

import { Suspense, useEffect, useState } from "react";
import { useSearchParams, useRouter } from "next/navigation";
import { Product } from "@/types";
import ProductGrid from "@/components/products/ProductGrid";
import SearchBar from "@/components/products/SearchBar";

const CATEGORIES = [
  "All",
  "Electronics",
  "Clothing",
  "Books",
  "Home & Kitchen",
  "Sports",
];

export default function ProductsPage() {
  return (
    <Suspense fallback={<div className="max-w-7xl mx-auto px-4 py-8 text-center">Loading products...</div>}>
      <ProductsContent />
    </Suspense>
  );
}

function ProductsContent() {
  const searchParams = useSearchParams();
  const router = useRouter();
  const query = searchParams.get("q") || "";
  const category = searchParams.get("category") || "";
  const page = parseInt(searchParams.get("page") || "1", 10);

  const [products, setProducts] = useState<Product[]>([]);
  const [total, setTotal] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchProducts = async () => {
      setLoading(true);
      const params = new URLSearchParams();
      if (query) params.set("q", query);
      if (category) params.set("category", category);
      params.set("page", page.toString());
      params.set("limit", "12");

      const res = await fetch(`/api/products?${params.toString()}`);
      const data = await res.json();
      setProducts(data.products);
      setTotal(data.total);
      setTotalPages(data.totalPages);
      setLoading(false);
    };

    fetchProducts();
  }, [query, category, page]);

  const handleCategoryClick = (cat: string) => {
    const params = new URLSearchParams();
    if (query) params.set("q", query);
    if (cat !== "All") params.set("category", cat);
    router.push(`/products?${params.toString()}`);
  };

  return (
    <div className="max-w-7xl mx-auto px-4 py-6">
      <div className="mb-6 flex justify-center">
        <SearchBar defaultValue={query} />
      </div>

      <div className="flex gap-6">
        {/* Category Sidebar */}
        <aside className="hidden md:block w-48 flex-shrink-0">
          <h2 className="font-bold text-sm text-gray-900 mb-3 uppercase">Category</h2>
          <ul className="space-y-1">
            {CATEGORIES.map((cat) => (
              <li key={cat}>
                <button
                  onClick={() => handleCategoryClick(cat)}
                  className={`text-sm w-full text-left px-2 py-1 rounded ${
                    (cat === "All" && !category) || cat === category
                      ? "bg-amber-100 text-amber-800 font-medium"
                      : "text-gray-700 hover:bg-gray-100"
                  }`}
                >
                  {cat}
                </button>
              </li>
            ))}
          </ul>
        </aside>

        {/* Products */}
        <div className="flex-1">
          <div className="flex items-center justify-between mb-4">
            <p className="text-sm text-gray-600">
              {loading ? "Searching..." : `${total} result${total !== 1 ? "s" : ""}`}
              {query && <span className="font-medium"> for &ldquo;{query}&rdquo;</span>}
            </p>

            {/* Mobile category select */}
            <select
              value={category || "All"}
              onChange={(e) => handleCategoryClick(e.target.value)}
              className="md:hidden border rounded px-2 py-1 text-sm"
            >
              {CATEGORIES.map((cat) => (
                <option key={cat} value={cat}>
                  {cat}
                </option>
              ))}
            </select>
          </div>

          {loading ? (
            <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
              {Array.from({ length: 8 }).map((_, i) => (
                <div key={i} className="bg-white rounded-lg border p-4 animate-pulse">
                  <div className="aspect-square bg-gray-200 rounded-md mb-3" />
                  <div className="h-4 bg-gray-200 rounded mb-2" />
                  <div className="h-4 bg-gray-200 rounded w-2/3" />
                </div>
              ))}
            </div>
          ) : (
            <ProductGrid products={products} />
          )}

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex justify-center gap-2 mt-8">
              {Array.from({ length: totalPages }).map((_, i) => (
                <button
                  key={i}
                  onClick={() => {
                    const params = new URLSearchParams();
                    if (query) params.set("q", query);
                    if (category) params.set("category", category);
                    params.set("page", (i + 1).toString());
                    router.push(`/products?${params.toString()}`);
                  }}
                  className={`px-3 py-1 rounded border text-sm ${
                    page === i + 1
                      ? "bg-amber-400 border-amber-400 font-medium"
                      : "bg-white hover:bg-gray-50"
                  }`}
                >
                  {i + 1}
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
