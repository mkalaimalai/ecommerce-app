import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { orders, carts } from "@/lib/mock-data";
import { generateId } from "@/lib/utils";
import { Address } from "@/types";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || "http://localhost:8080";

async function getUserId(): Promise<string | null> {
  const session = await getServerSession(authOptions);
  return (session?.user as { id?: string })?.id || null;
}

function transformBackendOrder(o: Record<string, unknown>) {
  const items = (o.items as Array<Record<string, unknown>>) || [];
  const createdAt = (o.createdAt as string) || new Date().toISOString();

  let shippingAddress: Address;
  try {
    const addrStr = o.shippingAddress as string;
    if (addrStr && addrStr.startsWith("{")) {
      shippingAddress = JSON.parse(addrStr);
    } else {
      shippingAddress = {
        fullName: "",
        line1: addrStr || "",
        city: "",
        state: "",
        zipCode: "",
        country: "",
      };
    }
  } catch {
    shippingAddress = {
      fullName: "",
      line1: (o.shippingAddress as string) || "",
      city: "",
      state: "",
      zipCode: "",
      country: "",
    };
  }

  const subtotal = items.reduce(
    (sum, item) =>
      sum +
      ((item.unitPrice as number) || 0) * ((item.quantity as number) || 0),
    0
  );
  const shipping = subtotal >= 35 ? 0 : 5.99;
  const tax = Math.round(subtotal * 0.08 * 100) / 100;
  const total =
    (o.totalAmount as number) ||
    Math.round((subtotal + shipping + tax) * 100) / 100;

  const statusMap: Record<string, string> = {
    PENDING: "PENDING_PAYMENT",
    CONFIRMED: "PAYMENT_CONFIRMED",
    PAYMENT_PENDING: "PENDING_PAYMENT",
    PAID: "PAYMENT_CONFIRMED",
    PROCESSING: "PROCESSING",
    SHIPPED: "SHIPPED",
    DELIVERED: "DELIVERED",
    CANCELLED: "CANCELLED",
    REFUNDED: "CANCELLED",
  };

  const backendStatus = o.status as string;
  const frontendStatus = statusMap[backendStatus] || "PENDING_PAYMENT";

  return {
    id: o.id || o.orderNumber,
    userId: o.userId,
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
    shippingAddress,
    status: frontendStatus,
    paymentId: (o.paymentId as string) || null,
    subtotal,
    shipping,
    tax,
    total,
    createdAt,
    updatedAt: (o.updatedAt as string) || createdAt,
    trackingEvents: [
      {
        status: frontendStatus,
        timestamp: createdAt,
        description: `Order ${frontendStatus.toLowerCase().replace(/_/g, " ")}`,
      },
    ],
  };
}

export async function GET() {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  // Try backend first
  try {
    const res = await fetch(
      `${GATEWAY_URL}/api/orders/user/${userId}?page=0&size=50`,
      {
        headers: { "Content-Type": "application/json" },
        signal: AbortSignal.timeout(5000),
      }
    );
    if (res.ok) {
      const data = await res.json();
      const backendOrders = data.content || data;
      if (Array.isArray(backendOrders)) {
        return NextResponse.json(backendOrders.map(transformBackendOrder));
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  const userOrders = orders
    .filter((o) => o.userId === userId)
    .sort(
      (a, b) =>
        new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );

  return NextResponse.json(userOrders);
}

export async function POST(request: Request) {
  const userId = await getUserId();
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const { shippingAddress }: { shippingAddress: Address } =
    await request.json();

  if (
    !shippingAddress ||
    !shippingAddress.fullName ||
    !shippingAddress.line1 ||
    !shippingAddress.city ||
    !shippingAddress.state ||
    !shippingAddress.zipCode ||
    !shippingAddress.country
  ) {
    return NextResponse.json(
      { error: "Complete shipping address is required" },
      { status: 400 }
    );
  }

  // Get cart items (try backend first, then mock)
  let cartItems: Array<{
    productId: string;
    productName: string;
    quantity: number;
    unitPrice: number;
  }> = [];
  let cartFromBackend = false;

  try {
    const cartRes = await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
      headers: { "Content-Type": "application/json" },
      signal: AbortSignal.timeout(5000),
    });
    if (cartRes.ok) {
      const backendCart = await cartRes.json();
      const items =
        (backendCart.items as Array<Record<string, unknown>>) || [];
      if (items.length > 0) {
        cartItems = items.map((item) => ({
          productId: item.productId as string,
          productName: (item.productName as string) || "Product",
          quantity: item.quantity as number,
          unitPrice: item.unitPrice as number,
        }));
        cartFromBackend = true;
      }
    }
  } catch {
    // fall through
  }

  if (cartItems.length === 0) {
    const cart = carts.get(userId);
    if (!cart || cart.items.length === 0) {
      return NextResponse.json({ error: "Cart is empty" }, { status: 400 });
    }
    cartItems = cart.items.map((item) => ({
      productId: item.productId,
      productName: item.product.name,
      quantity: item.quantity,
      unitPrice: item.product.price,
    }));
  }

  // Try backend order-service first
  try {
    const res = await fetch(`${GATEWAY_URL}/api/orders`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        userId,
        items: cartItems,
        shippingAddress: JSON.stringify(shippingAddress),
        notes: "",
      }),
      signal: AbortSignal.timeout(5000),
    });
    if (res.ok) {
      const backendOrder = await res.json();
      const transformedOrder = transformBackendOrder(backendOrder);

      if (cartFromBackend) {
        try {
          await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
            method: "DELETE",
            signal: AbortSignal.timeout(5000),
          });
        } catch {
          /* ignore */
        }
      }

      return NextResponse.json(transformedOrder, { status: 201 });
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  const cart = carts.get(userId);
  if (!cart || cart.items.length === 0) {
    return NextResponse.json({ error: "Cart is empty" }, { status: 400 });
  }

  const subtotal = cart.items.reduce(
    (sum, item) => sum + item.product.price * item.quantity,
    0
  );
  const shipping = subtotal >= 35 ? 0 : 5.99;
  const tax = Math.round(subtotal * 0.08 * 100) / 100;
  const total = Math.round((subtotal + shipping + tax) * 100) / 100;

  const now = new Date().toISOString();
  const order = {
    id: `ORD-${generateId().slice(0, 8).toUpperCase()}`,
    userId,
    items: [...cart.items],
    shippingAddress,
    status: "PENDING_PAYMENT" as const,
    paymentId: null,
    subtotal,
    shipping,
    tax,
    total,
    createdAt: now,
    updatedAt: now,
    trackingEvents: [
      {
        status: "PENDING_PAYMENT" as const,
        timestamp: now,
        description: "Order placed, awaiting payment",
      },
    ],
  };

  orders.push(order);
  return NextResponse.json(order, { status: 201 });
}
