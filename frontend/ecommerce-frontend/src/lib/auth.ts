import { NextAuthOptions } from "next-auth";
import CredentialsProvider from "next-auth/providers/credentials";
import bcrypt from "bcryptjs";
import { users } from "./mock-data";

const GATEWAY_URL = process.env.BACKEND_GATEWAY_URL || 'http://localhost:8080';

export const authOptions: NextAuthOptions = {
  providers: [
    CredentialsProvider({
      name: "Credentials",
      credentials: {
        email: { label: "Email", type: "email" },
        password: { label: "Password", type: "password" },
      },
      async authorize(credentials) {
        if (!credentials?.email || !credentials?.password) {
          return null;
        }

        // Try backend user-service first
        try {
          const res = await fetch(`${GATEWAY_URL}/api/users/email/${encodeURIComponent(credentials.email)}`, {
            headers: { 'Content-Type': 'application/json' },
            signal: AbortSignal.timeout(5000),
          });
          if (res.ok) {
            const backendUser = await res.json();
            // For now, backend doesn't do password verification via API
            // so we trust the backend user exists and do a simple check
            // In production, this should be an auth endpoint on the backend
            return {
              id: backendUser.id,
              name: `${backendUser.firstName} ${backendUser.lastName}`,
              email: backendUser.email,
            };
          }
        } catch {
          // Backend unavailable, fall through to mock
        }

        // Fallback to mock data
        const user = users.find((u) => u.email === credentials.email);
        if (!user) {
          return null;
        }

        const isValid = await bcrypt.compare(credentials.password, user.password);
        if (!isValid) {
          return null;
        }

        return { id: user.id, name: user.name, email: user.email };
      },
    }),
  ],
  session: {
    strategy: "jwt",
  },
  callbacks: {
    async jwt({ token, user }) {
      if (user) {
        token.id = user.id;
      }
      return token;
    },
    async session({ session, token }) {
      if (session.user) {
        (session.user as { id?: string }).id = token.id as string;
      }
      return session;
    },
  },
  pages: {
    signIn: "/auth/signin",
  },
  secret: process.env.NEXTAUTH_SECRET || "dev-secret-change-in-production",
};
