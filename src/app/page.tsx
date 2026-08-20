"use client";

import { AuthScreen } from "@/components/auth-screen";
import { Workspace } from "@/components/workspace";
import { useSession } from "@/store/session";

export default function Home() {
  const token = useSession((state) => state.token);
  return token ? <Workspace /> : <AuthScreen />;
}
