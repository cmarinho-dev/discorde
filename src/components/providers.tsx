"use client";

import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { useEffect, useState } from "react";

import { useSession } from "@/store/session";

export function Providers({ children }: { children: React.ReactNode }) {
  const [client] = useState(() => new QueryClient({
    defaultOptions: { queries: { staleTime: 15_000, retry: 1 } },
  }));
  const [ready, setReady] = useState(false);

  useEffect(() => {
    void Promise.resolve(useSession.persist.rehydrate()).then(() => setReady(true));
  }, []);

  if (!ready) return <div className="boot-screen" aria-label="Carregando"><span /></div>;
  return <QueryClientProvider client={client}>{children}</QueryClientProvider>;
}
