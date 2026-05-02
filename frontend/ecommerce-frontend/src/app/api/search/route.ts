import { NextRequest, NextResponse } from "next/server";
import { searchApi } from "@/lib/api-client";

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);
  const query = searchParams.get("query") || "";
  const category = searchParams.get("category") || "";
  const minPrice = searchParams.get("minPrice");
  const maxPrice = searchParams.get("maxPrice");
  const page = parseInt(searchParams.get("page") || "0", 10);
  const size = parseInt(searchParams.get("size") || "12", 10);

  try {
    const res = await searchApi.search({
      query: query || undefined,
      category: category || undefined,
      minPrice: minPrice ? parseFloat(minPrice) : undefined,
      maxPrice: maxPrice ? parseFloat(maxPrice) : undefined,
      page,
      size,
    });

    if (!res.ok) {
      return NextResponse.json(
        { products: [], total: 0, totalPages: 0 },
        { status: 200 }
      );
    }

    const data = await res.json();
    return NextResponse.json(data);
  } catch {
    return NextResponse.json(
      { products: [], total: 0, totalPages: 0 },
      { status: 200 }
    );
  }
}
