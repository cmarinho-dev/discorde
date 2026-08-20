export type User = {
  id: string;
  username: string;
  email: string;
  createdAt?: string;
};

export type AuthResult = {
  accessToken: string;
  expiresAt: string;
  user: User;
};

export type Server = {
  id: string;
  name: string;
  ownerId: string;
  createdAt: string;
};

export type Channel = { id: string; name: string };

export type ServerDetail = Pick<Server, "id" | "name" | "ownerId"> & {
  channels: Channel[];
};

export type ChatMessage = {
  id: string;
  channelId: string;
  authorId: string;
  authorUsername: string;
  content: string;
  createdAt: string;
};

export type RealtimeEvent<T> = {
  event: string;
  version: number;
  occurredAt: string;
  data: T;
};
