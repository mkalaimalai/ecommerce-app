"use client";

import { OrderStatus, TrackingEvent } from "@/types";
import { formatDateTime } from "@/lib/utils";

const ALL_STEPS: { status: OrderStatus; label: string }[] = [
  { status: "PENDING_PAYMENT", label: "Order Placed" },
  { status: "PAYMENT_CONFIRMED", label: "Payment Confirmed" },
  { status: "PROCESSING", label: "Processing" },
  { status: "SHIPPED", label: "Shipped" },
  { status: "OUT_FOR_DELIVERY", label: "Out for Delivery" },
  { status: "DELIVERED", label: "Delivered" },
];

interface OrderTrackerProps {
  currentStatus: OrderStatus;
  trackingEvents: TrackingEvent[];
}

export default function OrderTracker({ currentStatus, trackingEvents }: OrderTrackerProps) {
  const currentIndex = ALL_STEPS.findIndex((s) => s.status === currentStatus);

  if (currentStatus === "CANCELLED") {
    return (
      <div className="p-4 bg-red-50 border border-red-200 rounded-lg">
        <p className="text-red-700 font-medium">Order Cancelled</p>
      </div>
    );
  }

  return (
    <div className="py-4">
      <div className="flex items-center justify-between relative">
        {/* Background Line */}
        <div className="absolute top-5 left-0 right-0 h-0.5 bg-gray-200" />
        <div
          className="absolute top-5 left-0 h-0.5 bg-green-500 transition-all duration-500"
          style={{ width: `${(currentIndex / (ALL_STEPS.length - 1)) * 100}%` }}
        />

        {ALL_STEPS.map((step, index) => {
          const event = trackingEvents.find((e) => e.status === step.status);
          const isCompleted = index <= currentIndex;
          const isCurrent = index === currentIndex;

          return (
            <div key={step.status} className="relative flex flex-col items-center z-10" style={{ width: `${100 / ALL_STEPS.length}%` }}>
              <div
                className={`w-10 h-10 rounded-full flex items-center justify-center text-sm font-bold border-2 transition-all ${
                  isCompleted
                    ? "bg-green-500 border-green-500 text-white"
                    : "bg-white border-gray-300 text-gray-400"
                } ${isCurrent ? "ring-4 ring-green-100" : ""}`}
              >
                {isCompleted ? (
                  <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={3} d="M5 13l4 4L19 7" />
                  </svg>
                ) : (
                  index + 1
                )}
              </div>
              <p className={`mt-2 text-xs text-center font-medium ${isCompleted ? "text-green-700" : "text-gray-400"}`}>
                {step.label}
              </p>
              {event && (
                <p className="text-xs text-gray-400 text-center mt-0.5">
                  {formatDateTime(event.timestamp)}
                </p>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
