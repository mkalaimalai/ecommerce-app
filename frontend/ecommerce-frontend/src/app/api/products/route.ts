import { NextResponse } from "next/server";
import { products } from "@/lib/mock-data";
import { productApi } from "@/lib/api-client";

export async function GET(request: Request) {
  const { searchParams } = new URL(request.url);
  const query = searchParams.get("q")?.toLowerCase() || "";
  const category = searchParams.get("category") || "";
  const page = parseInt(searchParams.get("page") || "1", 10);
  const limit = parseInt(searchParams.get("limit") || "12", 10);

  // Try backend first - unified endpoint supports name & category params
  try {
    const res = await productApi.getAll({ q: query, category, page, size: limit });
    if (res.ok) {
      const data = await res.json();
      const backendProducts = data.content || data;
      return NextResponse.json({
        products: Array.isArray(backendProducts) ? backendProducts.map(transformProduct) : [],
        total: data.totalElements || 0,
        page,
        totalPages: data.totalPages || 1,
      });
    }
  } catch {
    // Backend unavailable, fall through to mock data
  }

  // Fallback to mock data
  let filtered = [...products];
  if (query) {
    filtered = filtered.filter(
      (p) =>
        p.name.toLowerCase().includes(query) ||
        p.description.toLowerCase().includes(query) ||
        p.category.toLowerCase().includes(query)
    );
  }
  if (category) {
    filtered = filtered.filter(
      (p) => p.category.toLowerCase() === category.toLowerCase()
    );
  }

  const total = filtered.length;
  const totalPages = Math.ceil(total / limit);
  const start = (page - 1) * limit;
  const paginated = filtered.slice(start, start + limit);

  return NextResponse.json({ products: paginated, total, page, totalPages });
}

// Transform backend product to frontend Product format
function transformProduct(p: Record<string, unknown>) {
  return {
    id: p.id,
    name: p.name,
    description: p.description,
    price: p.price,
    originalPrice: p.originalPrice || undefined,
    currency: "USD",
    images: p.imageUrl ? [p.imageUrl as string] : ["/products/placeholder.jpg"],
    category: (p.categoryName as string) || "General",
    rating: (p.rating as number) || 4.0,
    reviewCount: (p.reviewCount as number) || 0,
    inStock: p.active !== false,
    stockCount: (p.stockCount as number) || 100,
    seller: (p.seller as string) || "ShopEase",
    features: (p.features as string[]) || [],
    prime: false,
  };
}
