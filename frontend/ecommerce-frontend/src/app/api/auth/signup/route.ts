import { NextResponse } from "next/server";
import bcrypt from "bcryptjs";
import { users } from "@/lib/mock-data";
import { generateId } from "@/lib/utils";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || 'http://localhost:8080';

export async function POST(request: Request) {
  try {
    const { name, email, password } = await request.json();

    if (!name || !email || !password) {
      return NextResponse.json(
        { error: "Name, email, and password are required" },
        { status: 400 }
      );
    }

    if (password.length < 6) {
      return NextResponse.json(
        { error: "Password must be at least 6 characters" },
        { status: 400 }
      );
    }

    // Try backend user-service first
    try {
      const nameParts = name.trim().split(/\s+/);
      const firstName = nameParts[0];
      const lastName = nameParts.length > 1 ? nameParts.slice(1).join(' ') : nameParts[0];

      const res = await fetch(`${GATEWAY_URL}/api/users`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          email,
          firstName,
          lastName,
          password,
        }),
        signal: AbortSignal.timeout(5000),
      });

      if (res.ok) {
        const backendUser = await res.json();
        return NextResponse.json({
          user: {
            id: backendUser.id,
            name: `${backendUser.firstName} ${backendUser.lastName}`,
            email: backendUser.email,
          },
        });
      }

      if (res.status === 409) {
        return NextResponse.json(
          { error: "Email already registered" },
          { status: 409 }
        );
      }

      // If backend returns other errors, fall through to mock
    } catch {
      // Backend unavailable, fall through to mock
    }

    // Fallback to mock data
    const existingUser = users.find((u) => u.email === email);
    if (existingUser) {
      return NextResponse.json(
        { error: "Email already registered" },
        { status: 409 }
      );
    }

    const hashedPassword = await bcrypt.hash(password, 10);
    const newUser = {
      id: generateId(),
      name,
      email,
      password: hashedPassword,
    };

    users.push(newUser);

    return NextResponse.json({
      user: { id: newUser.id, name: newUser.name, email: newUser.email },
    });
  } catch {
    return NextResponse.json(
      { error: "Internal server error" },
      { status: 500 }
    );
  }
}
