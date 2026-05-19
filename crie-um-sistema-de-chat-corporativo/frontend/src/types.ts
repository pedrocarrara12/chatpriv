export type User = {
  id: string;
  username: string;
  displayName: string;
  email?: string;
  department?: string;
  online: boolean;
};

export type Message = {
  id: string;
  conversationId: string;
  sender: User;
  recipient: User;
  content: string;
  sentAt: string;
  readAt?: string;
};

export type Conversation = {
  id: string;
  participant: User;
  lastMessage?: Message;
  updatedAt: string;
};

export type AuthResponse = {
  token: string;
  tokenType: string;
  expiresInSeconds: number;
  user: User;
};
