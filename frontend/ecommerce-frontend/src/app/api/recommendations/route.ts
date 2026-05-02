import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { backendFetch } from "@/lib/api-client";

export async function GET() {
  const session = await getServerSession(authOptions);
  const userId = (session?.user as { id?: string })?.id;

  try {
    const path = userId
      ? `/api/recommendations/user/${userId}?limit=8`
      : `/api/recommendations/popular?limit=8`;

    const res = await backendFetch(path);
    if (res.ok) {
      const data = await res.json();
      return NextResponse.json(Array.isArray(data) ? data : data.content || []);
    }
    return NextResponse.json([]);
  } catch {
    return NextResponse.json([]);
  }
}
