import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { carts, products } from "@/lib/mock-data";
import { Cart } from "@/types";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || 'http://localhost:8080';

async function getUserId(): Promise<string | null> {
  const session = await getServerSession(authOptions);
  return (session?.user as { id?: string })?.id || null;
}

function getOrCreateCart(userId: string): Cart {
  let cart = carts.get(userId);
  if (!cart) {
    cart = { userId, items: [], updatedAt: new Date().toISOString() };
    carts.set(userId, cart);
  }
  return cart;
}

// Transform backend cart response to frontend Cart format
function transformBackendCart(backendCart: Record<string, unknown>): Cart {
  const items = (backendCart.items as Array<Record<string, unknown>>) || [];
  return {
    userId: backendCart.userId as string,
    items: items.map((item) => ({
      productId: item.productId as string,
      product: {
        id: item.productId as string,
        name: (item.productName as string) || "Product",
        description: "",
        price: item.unitPrice as number,
        currency: "USD",
        images: ["/products/placeholder.jpg"],
        category: "General",
        rating: 4.0,
        reviewCount: 0,
        inStock: true,
        stockCount: 100,
        seller: "ShopEase",
        features: [],
        prime: false,
      },
      quantity: item.quantity as number,
    })),
    updatedAt: (backendCart.updatedAt as string) || new Date().toISOString(),
  };
}

export async function GET() {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  // Try backend first
  try {
    const res = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
      headers: { 'Content-Type': 'application/json' },
      signal: AbortSignal.timeout(5000),
    });
    if (res.ok) {
      const backendCart = await res.json();
      return NextResponse.json(transformBackendCart(backendCart));
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  const cart = getOrCreateCart(userId);
  return NextResponse.json(cart);
}

export async function POST(request: Request) {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const { productId, quantity = 1 } = await request.json();

  // Look up product info for the backend request
  const product = products.find((p) => p.id === productId);

  // Try backend first
  try {
    const res = await fetch(`${GATEWAY_URL}/api/cart/${userId}/items`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        productId,
        productName: product?.name || "Product",
        quantity,
        unitPrice: product?.price || 0,
      }),
      signal: AbortSignal.timeout(5000),
    });
    if (res.ok) {
      // Fetch updated cart
      const cartRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
        headers: { 'Content-Type': 'application/json' },
        signal: AbortSignal.timeout(5000),
      });
      if (cartRes.ok) {
        const backendCart = await cartRes.json();
        return NextResponse.json(transformBackendCart(backendCart));
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  if (!product) {
    return NextResponse.json({ error: "Product not found" }, { status: 404 });
  }

  const cart = getOrCreateCart(userId);
  const existingItem = cart.items.find((item) => item.productId === productId);

  if (existingItem) {
    existingItem.quantity += quantity;
  } else {
    cart.items.push({ productId, product, quantity });
  }

  cart.updatedAt = new Date().toISOString();
  return NextResponse.json(cart);
}

export async function PUT(request: Request) {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const { productId, quantity } = await request.json();

  // Try backend first - we need to find the item ID from the cart
  try {
    const cartRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
      headers: { 'Content-Type': 'application/json' },
      signal: AbortSignal.timeout(5000),
    });
    if (cartRes.ok) {
      const backendCart = await cartRes.json();
      const items = (backendCart.items as Array<Record<string, unknown>>) || [];
      const item = items.find((i) => i.productId === productId);

      if (item && quantity <= 0) {
        // Remove item
        await fetch(`${GATEWAY_URL}/api/cart/${userId}/items/${item.id}`, {
          method: 'DELETE',
          signal: AbortSignal.timeout(5000),
        });
      } else if (item) {
        // Update quantity
        await fetch(`${GATEWAY_URL}/api/cart/${userId}/items/${item.id}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ quantity }),
          signal: AbortSignal.timeout(5000),
        });
      }

      // Fetch updated cart
      const updatedRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
        headers: { 'Content-Type': 'application/json' },
        signal: AbortSignal.timeout(5000),
      });
      if (updatedRes.ok) {
        const updatedCart = await updatedRes.json();
        return NextResponse.json(transformBackendCart(updatedCart));
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  const cart = getOrCreateCart(userId);
  if (quantity <= 0) {
    cart.items = cart.items.filter((item) => item.productId !== productId);
  } else {
    const item = cart.items.find((item) => item.productId === productId);
    if (item) {
      item.quantity = quantity;
    }
  }

  cart.updatedAt = new Date().toISOString();
  return NextResponse.json(cart);
}

export async function DELETE(request: Request) {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const { productId } = await request.json();

  // Try backend first
  try {
    const cartRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
      headers: { 'Content-Type': 'application/json' },
      signal: AbortSignal.timeout(5000),
    });
    if (cartRes.ok) {
      const backendCart = await cartRes.json();
      const items = (backendCart.items as Array<Record<string, unknown>>) || [];
      const item = items.find((i) => i.productId === productId);

      if (item) {
        await fetch(`${GATEWAY_URL}/api/cart/${userId}/items/${item.id}`, {
          method: 'DELETE',
          signal: AbortSignal.timeout(5000),
        });
      }

      const updatedRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
        headers: { 'Content-Type': 'application/json' },
        signal: AbortSignal.timeout(5000),
      });
      if (updatedRes.ok) {
        const updatedCart = await updatedRes.json();
        return NextResponse.json(transformBackendCart(updatedCart));
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  const cart = getOrCreateCart(userId);
  cart.items = cart.items.filter((item) => item.productId !== productId);
  cart.updatedAt = new Date().toISOString();

  return NextResponse.json(cart);
}
