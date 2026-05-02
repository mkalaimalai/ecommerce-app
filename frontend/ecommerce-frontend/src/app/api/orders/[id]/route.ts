import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { orders } from "@/lib/mock-data";
import { Address } from "@/types";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || "http://localhost:8080";

function parseShippingAddress(addrStr: string): Address {
  try {
    if (addrStr && addrStr.startsWith("{")) {
      return JSON.parse(addrStr);
    }
  } catch {
    // ignore
  }
  return {
    fullName: "",
    line1: addrStr || "",
    city: "",
    state: "",
    zipCode: "",
    country: "",
  };
}

export async function GET(
  _request: Request,
  { params }: { params: { id: string } }
) {
  const session = await getServerSession(authOptions);
  const userId = (session?.user as { id?: string })?.id;

  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  // Try backend first
  try {
    const res = await fetch(`${GATEWAY_URL}/api/orders/${params.id}`, {
      headers: { "Content-Type": "application/json" },
      signal: AbortSignal.timeout(5000),
    });
    if (res.ok) {
      const o = await res.json();
      if (o.userId === userId) {
        const items = (o.items as Array<Record<string, unknown>>) || [];
        const createdAt = o.createdAt || new Date().toISOString();
        const subtotal = items.reduce(
          (sum: number, item: Record<string, unknown>) =>
            sum +
            ((item.unitPrice as number) || 0) *
              ((item.quantity as number) || 0),
          0
        );
        const shipping = subtotal >= 35 ? 0 : 5.99;
        const tax = Math.round(subtotal * 0.08 * 100) / 100;

        const statusMap: Record<string, string> = {
          PENDING: "PENDING_PAYMENT",
          CONFIRMED: "PAYMENT_CONFIRMED",
          PAYMENT_PENDING: "PENDING_PAYMENT",
          PAID: "PAYMENT_CONFIRMED",
          PROCESSING: "PROCESSING",
          SHIPPED: "SHIPPED",
          DELIVERED: "DELIVERED",
          CANCELLED: "CANCELLED",
        };
        const frontendStatus = statusMap[o.status] || "PENDING_PAYMENT";

        return NextResponse.json({
          id: o.id || o.orderNumber,
          userId: o.userId,
          items: items.map((item: Record<string, unknown>) => ({
            productId: item.productId,
            product: {
              id: item.productId,
              name: item.productName || "Product",
              description: "",
              price: item.unitPrice,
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
            quantity: item.quantity,
          })),
          shippingAddress: parseShippingAddress(o.shippingAddress),
          status: frontendStatus,
          paymentId: o.paymentId || null,
          subtotal,
          shipping,
          tax,
          total:
            o.totalAmount ||
            Math.round((subtotal + shipping + tax) * 100) / 100,
          createdAt,
          updatedAt: o.updatedAt || createdAt,
          trackingEvents: [
            {
              status: frontendStatus,
              timestamp: createdAt,
              description: `Order ${frontendStatus.toLowerCase().replace(/_/g, " ")}`,
            },
          ],
        });
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  const order = orders.find((o) => o.id === params.id && o.userId === userId);

  if (!order) {
    return NextResponse.json({ error: "Order not found" }, { status: 404 });
  }

  return NextResponse.json(order);
}
