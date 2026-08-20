import { afterEach, describe, expect, it, vi } from "vitest";

import { api, ApiError } from "./api";

describe("API client", () => {
  afterEach(() => vi.restoreAllMocks());

  it("sends bearer token to protected resources", async () => {
    const fetchMock = vi.spyOn(globalThis, "fetch").mockResolvedValue(
      new Response("[]", { status: 200, headers: { "Content-Type": "application/json" } }),
    );

    await api.servers("access-token");

    expect(fetchMock).toHaveBeenCalledWith(expect.stringContaining("/servers"), expect.objectContaining({
      headers: expect.objectContaining({ Authorization: "Bearer access-token" }),
    }));
  });

  it("maps problem details to a typed error", async () => {
    vi.spyOn(globalThis, "fetch").mockResolvedValue(new Response(JSON.stringify({ detail: "Credenciais inválidas." }), {
      status: 401,
      headers: { "Content-Type": "application/problem+json" },
    }));

    await expect(api.login({ email: "a@b.com", password: "wrong" })).rejects.toEqual(
      expect.objectContaining({ status: 401, message: "Credenciais inválidas." }) as ApiError,
    );
  });
});
