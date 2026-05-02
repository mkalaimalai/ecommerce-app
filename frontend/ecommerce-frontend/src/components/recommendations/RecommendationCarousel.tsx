"use client";

import { useState, useEffect } from "react";
import Link from "next/link";

interface Recommendation {
  productId: string;
  productName: string;
  category?: string;
  score?: number;
}

interface RecommendationCarouselProps {
  title?: string;
}

export default function RecommendationCarousel({
  title = "Recommended For You",
}: RecommendationCarouselProps) {
  const [recommendations, setRecommendations] = useState<Recommendation[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    async function fetchRecommendations() {
      try {
        const res = await fetch("/api/recommendations");
        if (res.ok) {
          const data = await res.json();
          setRecommendations(Array.isArray(data) ? data : []);
        }
      } catch {
        // Silently fail
      } finally {
        setLoading(false);
      }
    }
    fetchRecommendations();
  }, []);

  if (loading || recommendations.length === 0) {
    return null;
  }

  return (
    <section className="my-8">
      <h2 className="text-xl font-bold text-gray-900 mb-4">{title}</h2>
      <div className="flex gap-4 overflow-x-auto pb-4 scrollbar-hide">
        {recommendations.map((rec) => (
          <Link
            key={rec.productId}
            href={`/products/${rec.productId}`}
            className="group flex-shrink-0 w-48 bg-white rounded-lg border hover:shadow-lg transition p-4"
          >
            <div className="aspect-square bg-gray-100 rounded-md mb-3 flex items-center justify-center">
              <svg
                xmlns="http://www.w3.org/2000/svg"
                className="h-12 w-12 text-gray-300"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={1}
                  d="M20 7l-8-4-8 4m16 0l-8 4m8-4v10l-8 4m0-10L4 7m8 4v10M4 7v10l8 4"
                />
              </svg>
            </div>

            <h3 className="text-sm font-medium text-gray-900 line-clamp-2 group-hover:text-blue-600 mb-2">
              {rec.productName}
            </h3>

            {rec.category && (
              <span className="inline-block text-xs bg-amber-100 text-amber-800 px-2 py-0.5 rounded-full font-medium">
                {rec.category}
              </span>
            )}
          </Link>
        ))}
      </div>
    </section>
  );
}
