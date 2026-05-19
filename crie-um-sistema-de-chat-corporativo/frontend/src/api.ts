import type { AuthResponse, Conversation, Message, User } from './types';

const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export async function login(username: string, password: string): Promise<AuthResponse> {
  return request('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify({ username, password })
  });
}

export async function getMe(token: string): Promise<User> {
  return request('/api/users/me', {}, token);
}

export async function getContacts(token: string, query = ''): Promise<User[]> {
  const suffix = query ? `?q=${encodeURIComponent(query)}` : '';
  return request(`/api/users${suffix}`, {}, token);
}

export async function getConversations(token: string): Promise<Conversation[]> {
  return request('/api/conversations', {}, token);
}

export async function getMessages(token: string, conversationId: string): Promise<Message[]> {
  return request(`/api/conversations/${conversationId}/messages`, {}, token);
}

export async function markRead(token: string, conversationId: string): Promise<void> {
  await request('/api/conversations/read', {
    method: 'PATCH',
    body: JSON.stringify({ conversationId })
  }, token);
}

async function request<T>(path: string, init: RequestInit = {}, token?: string): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init.headers
    }
  });
  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: 'Falha na requisicao.' }));
    throw new Error(error.message ?? 'Falha na requisicao.');
  }
  return response.json();
}
