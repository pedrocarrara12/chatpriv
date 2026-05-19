import React, { useEffect, useMemo, useState } from 'react';
import ReactDOM from 'react-dom/client';
import type { Client } from '@stomp/stompjs';
import { getContacts, getConversations, getMessages, login, markRead } from './api';
import { createChatClient, sendMessage, sendReadReceipt } from './stomp';
import type { Conversation, Message, User } from './types';
import './styles.css';

function App() {
  const [token, setToken] = useState(localStorage.getItem('chat.token') ?? '');
  const [me, setMe] = useState<User | null>(readUser());

  if (!token || !me) {
    return <Login onLogin={(nextToken, user) => {
      localStorage.setItem('chat.token', nextToken);
      localStorage.setItem('chat.user', JSON.stringify(user));
      setToken(nextToken);
      setMe(user);
    }} />;
  }

  return <Chat token={token} me={me} onLogout={() => {
    localStorage.removeItem('chat.token');
    localStorage.removeItem('chat.user');
    setToken('');
    setMe(null);
  }} />;
}

function Login({ onLogin }: { onLogin: (token: string, user: User) => void }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function submit(event: React.FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      const response = await login(username, password);
      onLogin(response.token, response.user);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Nao foi possivel entrar.');
    } finally {
      setLoading(false);
    }
  }

  return (
    <main className="login-shell">
      <form className="login-panel" onSubmit={submit}>
        <div>
          <p className="eyebrow">Corporate Chat</p>
          <h1>Entrar</h1>
        </div>
        <label>
          Usuario LDAP/AD
          <input value={username} onChange={(event) => setUsername(event.target.value)} autoComplete="username" />
        </label>
        <label>
          Senha
          <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} autoComplete="current-password" />
        </label>
        {error && <p className="error">{error}</p>}
        <button disabled={loading || !username || !password}>{loading ? 'Validando...' : 'Acessar chat'}</button>
      </form>
    </main>
  );
}

function Chat({ token, me, onLogout }: { token: string; me: User; onLogout: () => void }) {
  const [client, setClient] = useState<Client | null>(null);
  const [contacts, setContacts] = useState<User[]>([]);
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [activeUser, setActiveUser] = useState<User | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [text, setText] = useState('');
  const [query, setQuery] = useState('');

  useEffect(() => {
    getContacts(token).then(setContacts).catch(console.error);
    getConversations(token).then(setConversations).catch(console.error);
  }, [token]);

  useEffect(() => {
    const stomp = createChatClient(token, (message) => {
      setMessages((current) => current.some((item) => item.id === message.id) ? current : [...current, message]);
      getConversations(token).then(setConversations).catch(console.error);
    });
    setClient(stomp);
    return () => {
      void stomp.deactivate();
    };
  }, [token]);

  useEffect(() => {
    getContacts(token, query).then(setContacts).catch(console.error);
  }, [token, query]);

  const activeConversation = useMemo(() => {
    if (!activeUser) return undefined;
    return conversations.find((conversation) => conversation.participant.id === activeUser.id);
  }, [activeUser, conversations]);

  useEffect(() => {
    if (!activeConversation) {
      setMessages([]);
      return;
    }
    getMessages(token, activeConversation.id).then((items) => {
      setMessages(items);
      markRead(token, activeConversation.id).catch(console.error);
      if (client?.connected) sendReadReceipt(client, activeConversation.id);
    }).catch(console.error);
  }, [token, activeConversation?.id]);

  function submit(event: React.FormEvent) {
    event.preventDefault();
    if (!client || !activeUser || !text.trim()) return;
    sendMessage(client, activeUser.id, text.trim());
    setText('');
  }

  const visibleMessages = activeUser
    ? messages.filter((message) => message.sender.id === activeUser.id || message.recipient.id === activeUser.id)
    : [];

  return (
    <main className="chat-shell">
      <aside className="sidebar">
        <div className="profile">
          <div>
            <strong>{me.displayName}</strong>
            <span>{me.department || me.username}</span>
          </div>
          <button className="ghost" onClick={onLogout}>Sair</button>
        </div>
        <input className="search" placeholder="Buscar contatos" value={query} onChange={(event) => setQuery(event.target.value)} />
        <div className="contact-list">
          {contacts.filter((contact) => contact.id !== me.id).map((contact) => (
            <button key={contact.id} className={activeUser?.id === contact.id ? 'contact active' : 'contact'} onClick={() => setActiveUser(contact)}>
              <span className={contact.online ? 'presence online' : 'presence'} />
              <span>
                <strong>{contact.displayName}</strong>
                <small>{contact.email || contact.username}</small>
              </span>
            </button>
          ))}
        </div>
      </aside>
      <section className="thread">
        {activeUser ? (
          <>
            <header className="thread-header">
              <div>
                <h2>{activeUser.displayName}</h2>
                <p>{activeUser.online ? 'Online' : 'Offline'}</p>
              </div>
            </header>
            <div className="messages">
              {visibleMessages.map((message) => (
                <article key={message.id} className={message.sender.id === me.id ? 'bubble mine' : 'bubble'}>
                  <p>{message.content}</p>
                  <time>{new Date(message.sentAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}{message.readAt ? ' - lida' : ''}</time>
                </article>
              ))}
            </div>
            <form className="composer" onSubmit={submit}>
              <input value={text} onChange={(event) => setText(event.target.value)} placeholder="Digite uma mensagem" />
              <button disabled={!text.trim()}>Enviar</button>
            </form>
          </>
        ) : (
          <div className="empty-state">
            <h2>Selecione um contato</h2>
            <p>Conversas individuais aparecem aqui em tempo real.</p>
          </div>
        )}
      </section>
    </main>
  );
}

function readUser(): User | null {
  const raw = localStorage.getItem('chat.user');
  return raw ? JSON.parse(raw) : null;
}

ReactDOM.createRoot(document.getElementById('root')!).render(<App />);
