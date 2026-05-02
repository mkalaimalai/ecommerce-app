import { NextResponse } from "next/server";
import { getServerSession } from "next-auth";
import { authOptions } from "@/lib/auth";
import { backendFetch } from "@/lib/api-client";

export async function GET() {
  const session = await getServerSession(authOptions);

  if (!session?.user) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  const userId = (session.user as { id?: string }).id;
  if (!userId) {
    return NextResponse.json({ error: "Unauthorized" }, { status: 401 });
  }

  try {
    const res = await backendFetch(
      `/api/notifications/user/${userId}?page=0&size=20`
    );
    if (res.ok) {
      const data = await res.json();
      const notifications = data.content || data;
      return NextResponse.json(
        Array.isArray(notifications) ? notifications : []
      );
    }
    return NextResponse.json([]);
  } catch {
    return NextResponse.json([]);
  }
}
