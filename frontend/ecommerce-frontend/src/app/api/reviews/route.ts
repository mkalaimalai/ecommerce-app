import { NextRequest, NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { reviewApi } from "@/lib/api-client";

export async function GET(request: NextRequest) {
  const { searchParams } = new URL(request.url);
  const productId = searchParams.get("productId");

  if (!productId) {
    return NextResponse.json(
      { error: "productId is required" },
      { status: 400 }
    );
  }

  try {
    const [reviews, rating] = await Promise.all([
      reviewApi.getByProduct(productId).catch(() => []),
      reviewApi
        .getProductRating(productId)
        .catch(() => ({ averageRating: 0, totalReviews: 0 })),
    ]);

    return NextResponse.json({ reviews, rating });
  } catch {
    return NextResponse.json(
      { reviews: [], rating: { averageRating: 0, totalReviews: 0 } },
      { status: 200 }
    );
  }
}

export async function POST(request: NextRequest) {
  const session = await getServerSession(authOptions);

  if (!session?.user) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  try {
    const body = await request.json();
    const { productId, rating, title, comment } = body;

    if (!productId || !rating || !title || !comment) {
      return NextResponse.json(
        { error: "productId, rating, title, and comment are required" },
        { status: 400 }
      );
    }

    const review = await reviewApi.create({
      productId,
      userId: (session.user as { id: string }).id,
      rating,
      title,
      comment,
    });

    return NextResponse.json(review, { status: 201 });
  } catch (error: unknown) {
    const message =
      error instanceof Error ? error.message : "Failed to create review";
    return NextResponse.json({ error: message }, { status: 500 });
  }
}
