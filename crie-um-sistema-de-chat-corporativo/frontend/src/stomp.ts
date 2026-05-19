import { Client, IMessage } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import type { Message } from './types';

const WS_URL = import.meta.env.VITE_WS_URL ?? 'http://localhost:8080/ws';

export function createChatClient(token: string, onMessage: (message: Message) => void): Client {
  const client = new Client({
    webSocketFactory: () => new SockJS(WS_URL),
    connectHeaders: {
      Authorization: `Bearer ${token}`
    },
    reconnectDelay: 3000,
    onConnect: () => {
      client.subscribe('/user/queue/messages', (frame: IMessage) => {
        onMessage(JSON.parse(frame.body));
      });
    }
  });
  client.activate();
  return client;
}

export function sendMessage(client: Client, recipientId: string, content: string): void {
  client.publish({
    destination: '/app/chat.send',
    body: JSON.stringify({ recipientId, content })
  });
}

export function sendReadReceipt(client: Client, conversationId: string): void {
  client.publish({
    destination: '/app/chat.read',
    body: JSON.stringify({ conversationId })
  });
}
