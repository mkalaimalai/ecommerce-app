import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { orders, payments, carts } from "@/lib/mock-data";
import { generateId } from "@/lib/utils";
import { OrderStatus } from "@/types";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || "http://localhost:8080";

export async function POST(request: Request) {
  const session = await getServerSession(authOptions);
  const userId = (session?.user as { id?: string })?.id;

  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const { orderId, cardNumber, expiry, cvv, nameOnCard } =
    await request.json();

  if (!orderId || !cardNumber || !expiry || !cvv || !nameOnCard) {
    return NextResponse.json(
      { error: "All payment fields are required" },
      { status: 400 }
    );
  }

  // Simulate payment failure for cards ending in 0000
  const cleanCard = cardNumber.replace(/\s/g, "");
  if (cleanCard.endsWith("0000")) {
    return NextResponse.json({ error: "Payment declined" }, { status: 402 });
  }

  // Try backend payment-service first
  try {
    // Get order total from backend
    let orderAmount = 0;
    const orderRes = await fetch(`${GATEWAY_URL}/api/orders/${orderId}`, {
      headers: { "Content-Type": "application/json" },
      signal: AbortSignal.timeout(5000),
    });
    if (orderRes.ok) {
      const backendOrder = await orderRes.json();
      orderAmount = backendOrder.totalAmount || 0;
    }

    if (orderAmount > 0) {
      const payRes = await fetch(`${GATEWAY_URL}/api/payments/process`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          orderId,
          userId,
          amount: orderAmount,
          currency: "USD",
          paymentMethod: "CREDIT_CARD",
        }),
        signal: AbortSignal.timeout(5000),
      });

      if (payRes.ok) {
        const backendPayment = await payRes.json();

        // Update order status to CONFIRMED
        try {
          await fetch(`${GATEWAY_URL}/api/orders/${orderId}/status`, {
            method: "PUT",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ status: "CONFIRMED" }),
            signal: AbortSignal.timeout(5000),
          });
        } catch {
          /* ignore */
        }

        // Clear backend cart
        try {
          await fetch(`${GATEWAY_URL}/api/cart/${userId}`, {
            method: "DELETE",
            signal: AbortSignal.timeout(5000),
          });
        } catch {
          /* ignore */
        }

        const payment = {
          id: backendPayment.id,
          orderId: backendPayment.orderId,
          amount: backendPayment.amount,
          method: "CREDIT_CARD" as const,
          status: "SUCCESS" as const,
          last4: cleanCard.slice(-4),
          processedAt:
            backendPayment.createdAt || new Date().toISOString(),
        };

        return NextResponse.json({
          payment,
          order: { id: orderId, status: "PAYMENT_CONFIRMED" },
        });
      }
    }
  } catch {
    // Backend unavailable, fall through to mock
  }

  // Fallback to mock
  const order = orders.find((o) => o.id === orderId && o.userId === userId);
  if (!order) {
    return NextResponse.json({ error: "Order not found" }, { status: 404 });
  }

  if (order.status !== "PENDING_PAYMENT") {
    return NextResponse.json(
      { error: "Order is not awaiting payment" },
      { status: 400 }
    );
  }

  const now = new Date();
  const payment = {
    id: `PAY-${generateId().slice(0, 8).toUpperCase()}`,
    orderId,
    amount: order.total,
    method: "CREDIT_CARD" as const,
    status: "SUCCESS" as const,
    last4: cleanCard.slice(-4),
    processedAt: now.toISOString(),
  };

  payments.push(payment);

  order.paymentId = payment.id;
  order.status = "PAYMENT_CONFIRMED";
  order.updatedAt = now.toISOString();

  const trackingSteps: {
    status: OrderStatus;
    hoursOffset: number;
    description: string;
  }[] = [
    {
      status: "PAYMENT_CONFIRMED",
      hoursOffset: 0,
      description: "Payment confirmed",
    },
    {
      status: "PROCESSING",
      hoursOffset: 1,
      description: "Order is being processed",
    },
    {
      status: "SHIPPED",
      hoursOffset: 24,
      description: "Package shipped via express delivery",
    },
    {
      status: "OUT_FOR_DELIVERY",
      hoursOffset: 48,
      description: "Package is out for delivery",
    },
    {
      status: "DELIVERED",
      hoursOffset: 52,
      description: "Package delivered",
    },
  ];

  for (const step of trackingSteps) {
    const eventTime = new Date(
      now.getTime() + step.hoursOffset * 60 * 60 * 1000
    );
    order.trackingEvents.push({
      status: step.status,
      timestamp: eventTime.toISOString(),
      description: step.description,
    });
  }

  const cart = carts.get(userId);
  if (cart) {
    cart.items = [];
    cart.updatedAt = now.toISOString();
  }

  return NextResponse.json({ payment, order });
}
