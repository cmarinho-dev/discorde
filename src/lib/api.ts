import type { AuthResult, ChatMessage, Server, ServerDetail, User } from "./types";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api/v1";

type Problem = { title?: string; detail?: string; errors?: Record<string, string> };

export class ApiError extends Error {
  constructor(
    message: string,
    public readonly status: number,
    public readonly problem?: Problem,
  ) {
    super(message);
  }
}

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers,
    },
  });

  if (!response.ok) {
    const problem = (await response.json().catch(() => undefined)) as Problem | undefined;
    throw new ApiError(problem?.detail ?? "Não foi possível concluir a operação.", response.status, problem);
  }
  if (response.status === 204) return undefined as T;
  return response.json() as Promise<T>;
}

export const api = {
  register: (input: { username: string; email: string; password: string }) =>
    request<AuthResult>("/auth/register", { method: "POST", body: JSON.stringify(input) }),
  login: (input: { email: string; password: string }) =>
    request<AuthResult>("/auth/login", { method: "POST", body: JSON.stringify(input) }),
  me: (token: string) => request<User>("/users/me", {}, token),
  servers: (token: string) => request<Server[]>("/servers", {}, token),
  server: (id: string, token: string) => request<ServerDetail>(`/servers/${id}`, {}, token),
  createServer: (name: string, token: string) =>
    request<Server>("/servers", { method: "POST", body: JSON.stringify({ name }) }, token),
  createChannel: (serverId: string, name: string, token: string) =>
    request(`/servers/${serverId}/channels`, { method: "POST", body: JSON.stringify({ name }) }, token),
  addMember: (serverId: string, email: string, token: string) =>
    request<void>(`/servers/${serverId}/members`, { method: "POST", body: JSON.stringify({ email }) }, token),
  messages: (channelId: string, token: string) =>
    request<ChatMessage[]>(`/channels/${channelId}/messages?limit=50`, {}, token),
  sendMessage: (channelId: string, content: string, token: string) =>
    request<ChatMessage>(`/channels/${channelId}/messages`, {
      method: "POST",
      body: JSON.stringify({ content }),
    }, token),
  heartbeat: (serverId: string, token: string) =>
    request(`/servers/${serverId}/presence/heartbeat`, { method: "POST" }, token),
};
