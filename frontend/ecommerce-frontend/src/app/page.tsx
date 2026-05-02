import Link from "next/link";
import { products } from "@/lib/mock-data";
import { formatCurrency } from "@/lib/utils";
import RecommendationCarousel from "@/components/recommendations/RecommendationCarousel";

const CATEGORIES = [
  { name: "Electronics", icon: "M9.75 17L9 20l-1 1h8l-1-1-.75-3M3 13h18M5 17h14a2 2 0 002-2V5a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" },
  { name: "Books", icon: "M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.247 18 16.5 18c-1.746 0-3.332.477-4.5 1.253" },
  { name: "Home & Kitchen", icon: "M3 12l2-2m0 0l7-7 7 7M5 10v10a1 1 0 001 1h3m10-11l2 2m-2-2v10a1 1 0 01-1 1h-3m-6 0a1 1 0 001-1v-4a1 1 0 011-1h2a1 1 0 011 1v4a1 1 0 001 1m-6 0h6" },
  { name: "Clothing", icon: "M16 11V7a4 4 0 00-8 0v4M5 9h14l1 12H4L5 9z" },
  { name: "Sports", icon: "M13 10V3L4 14h7v7l9-11h-7z" },
];

export default function HomePage() {
  const featured = products.slice(0, 8);

  return (
    <div>
      {/* Hero */}
      <section className="bg-gradient-to-r from-gray-900 to-gray-700 text-white">
        <div className="max-w-7xl mx-auto px-4 py-16 md:py-24">
          <div className="max-w-2xl">
            <h1 className="text-4xl md:text-5xl font-bold mb-4">
              Welcome to <span className="text-amber-400">ShopEase</span>
            </h1>
            <p className="text-lg text-gray-300 mb-8">
              Discover amazing products at great prices. From electronics to books,
              we have everything you need.
            </p>
            <div className="flex gap-4">
              <Link
                href="/products"
                className="px-8 py-3 bg-amber-400 hover:bg-amber-500 text-gray-900 font-bold rounded-full transition text-lg"
              >
                Shop Now
              </Link>
              <Link
                href="/auth/signup"
                className="px-8 py-3 border border-white text-white hover:bg-white hover:text-gray-900 font-medium rounded-full transition text-lg"
              >
                Join Free
              </Link>
            </div>
          </div>
        </div>
      </section>

      {/* Categories */}
      <section className="max-w-7xl mx-auto px-4 py-12">
        <h2 className="text-2xl font-bold mb-6">Shop by Category</h2>
        <div className="grid grid-cols-2 sm:grid-cols-3 md:grid-cols-5 gap-4">
          {CATEGORIES.map((cat) => (
            <Link
              key={cat.name}
              href={`/products?category=${encodeURIComponent(cat.name)}`}
              className="flex flex-col items-center p-6 bg-white rounded-lg border hover:shadow-lg hover:border-amber-400 transition group"
            >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                className="h-10 w-10 text-gray-400 group-hover:text-amber-500 transition mb-3"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d={cat.icon} />
              </svg>
              <span className="text-sm font-medium text-gray-700 text-center">{cat.name}</span>
            </Link>
          ))}
        </div>
      </section>

      {/* Featured Products */}
      <section className="max-w-7xl mx-auto px-4 py-12">
        <div className="flex items-center justify-between mb-6">
          <h2 className="text-2xl font-bold">Featured Products</h2>
          <Link href="/products" className="text-blue-600 hover:underline text-sm font-medium">
            View All
          </Link>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
          {featured.map((product) => {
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
              <Link
                key={product.id}
                href={`/products/${product.id}`}
                className="group block bg-white rounded-lg border hover:shadow-lg transition p-4"
              >
                <div className="aspect-square bg-gray-100 rounded-md mb-3 flex items-center justify-center">
                  <svg xmlns="http://www.w3.org/2000/svg" className="h-20 w-20 text-gray-300" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4" />
                  </svg>
                </div>
                <h3 className="text-sm font-medium text-gray-900 line-clamp-2 group-hover:text-blue-600 mb-1">
                  {product.name}
                </h3>
                <div className="flex items-center gap-1 text-sm mb-1">
                  <div className="flex">{stars}</div>
                  <span className="text-blue-600">{product.reviewCount.toLocaleString()}</span>
                </div>
                <div>
                  {discount > 0 && (
                    <span className="text-xs bg-red-600 text-white px-1.5 py-0.5 rounded mr-2">
                      {discount}% off
                    </span>
                  )}
                  <span className="text-lg font-bold">{formatCurrency(product.price)}</span>
                  {product.originalPrice && (
                    <span className="text-sm text-gray-500 line-through ml-2">
                      {formatCurrency(product.originalPrice)}
                    </span>
                  )}
                </div>
                {product.prime && (
                  <p className="mt-1 text-xs font-bold text-blue-600">
                    Prime <span className="font-normal text-gray-600">FREE Delivery</span>
                  </p>
                )}
              </Link>
            );
          })}
        </div>
      </section>

      {/* Recommendations */}
      <section className="max-w-7xl mx-auto px-4 py-8">
        <RecommendationCarousel title="Recommended For You" />
      </section>

      {/* Promo Banner */}
      <section className="bg-amber-50 border-y">
        <div className="max-w-7xl mx-auto px-4 py-12 text-center">
          <h2 className="text-2xl font-bold mb-2">Free Delivery on Orders Over $35</h2>
          <p className="text-gray-600 mb-6">Plus, Prime members get free delivery on all eligible orders.</p>
          <Link
            href="/products"
            className="inline-block px-8 py-3 bg-amber-400 hover:bg-amber-500 text-gray-900 font-bold rounded-full transition"
          >
            Explore Deals
          </Link>
        </div>
      </section>
    </div>
  );
}
