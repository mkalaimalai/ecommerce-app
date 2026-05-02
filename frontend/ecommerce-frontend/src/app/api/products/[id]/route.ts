import { NextResponse } from "next/server";
import { products } from "@/lib/mock-data";
import { productApi } from "@/lib/api-client";

export async function GET(
  _request: Request,
  { params }: { params: { id: string } }
) {
  // Try backend first
  try {
    const res = await productApi.getById(params.id);
    if (res.ok) {
      const p = await res.json();
      return NextResponse.json({
        id: p.id,
        name: p.name,
        description: p.description,
        price: p.price,
        originalPrice: p.originalPrice || undefined,
        currency: "USD",
        images: p.imageUrl ? [p.imageUrl] : ["/products/placeholder.jpg"],
        category: p.categoryName || "General",
        rating: p.rating || 4.0,
        reviewCount: p.reviewCount || 0,
        inStock: p.active !== false,
        stockCount: p.stockCount || 100,
        seller: p.seller || "ShopEase",
        features: p.features || [],
        prime: false,
      });
    }
  } catch {
    // Backend unavailable, fall through to mock data
  }

  // Fallback to mock data
  const product = products.find((p) => p.id === params.id);
  if (!product) {
    return NextResponse.json({ error: "Product not found" }, { status: 404 });
  }
  return NextResponse.json(product);
}
