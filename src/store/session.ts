import { create } from "zustand";
import { createJSONStorage, persist } from "zustand/middleware";

import type { AuthResult, User } from "@/lib/types";

type SessionState = {
  token: string | null;
  user: User | null;
  expiresAt: string | null;
  setSession: (result: AuthResult) => void;
  clearSession: () => void;
};

export const useSession = create<SessionState>()(
  persist(
    (set) => ({
      token: null,
      user: null,
      expiresAt: null,
      setSession: (result) => set({ token: result.accessToken, user: result.user, expiresAt: result.expiresAt }),
      clearSession: () => set({ token: null, user: null, expiresAt: null }),
    }),
    {
      name: "discorde-session",
      storage: createJSONStorage(() => sessionStorage),
      skipHydration: true,
    },
  ),
);
