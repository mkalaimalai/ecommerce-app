import Link from "next/link";

export default function Footer() {
  return (
    <footer className="bg-gray-800 text-gray-300 mt-12">
      <div className="max-w-7xl mx-auto px-4 py-8">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-8">
          <div>
            <h3 className="text-white font-bold mb-3 text-sm">Shop</h3>
            <ul className="space-y-2 text-sm">
              <li><Link href="/products" className="hover:text-white transition">All Products</Link></li>
              <li><Link href="/products?category=Electronics" className="hover:text-white transition">Electronics</Link></li>
              <li><Link href="/products?category=Books" className="hover:text-white transition">Books</Link></li>
              <li><Link href="/products?category=Home+%26+Kitchen" className="hover:text-white transition">Home & Kitchen</Link></li>
            </ul>
          </div>
          <div>
            <h3 className="text-white font-bold mb-3 text-sm">Categories</h3>
            <ul className="space-y-2 text-sm">
              <li><Link href="/products?category=Clothing" className="hover:text-white transition">Clothing</Link></li>
              <li><Link href="/products?category=Sports" className="hover:text-white transition">Sports</Link></li>
            </ul>
          </div>
          <div>
            <h3 className="text-white font-bold mb-3 text-sm">Your Account</h3>
            <ul className="space-y-2 text-sm">
              <li><Link href="/orders" className="hover:text-white transition">Your Orders</Link></li>
              <li><Link href="/cart" className="hover:text-white transition">Cart</Link></li>
            </ul>
          </div>
          <div>
            <h3 className="text-white font-bold mb-3 text-sm">About</h3>
            <p className="text-sm">ShopEase is a demo e-commerce application built with Next.js, TypeScript, and Tailwind CSS.</p>
          </div>
        </div>
        <div className="border-t border-gray-700 mt-8 pt-6 text-center text-sm">
          <p>&copy; {new Date().getFullYear()} ShopEase. All rights reserved.</p>
        </div>
      </div>
    </footer>
  );
}
