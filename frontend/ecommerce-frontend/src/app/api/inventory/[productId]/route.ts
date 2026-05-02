import { NextRequest, NextResponse } from "next/server";
import { inventoryApi } from "@/lib/api-client";

export async function GET(
  request: NextRequest,
  { params }: { params: { productId: string } }
) {
  try {
    const res = await inventoryApi.getByProduct(params.productId);
    if (!res.ok) {
      return NextResponse.json(
        { available: true, quantity: 0 },
        { status: 200 }
      );
    }
    const data = await res.json();
    return NextResponse.json(data);
  } catch {
    return NextResponse.json(
      { available: true, quantity: 0 },
      { status: 200 }
    );
  }
}
