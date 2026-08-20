"use client";

import { Client } from "@stomp/stompjs";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Bell, ChevronDown, Hash, LogOut, Menu, Plus, Search, Send, Smile, UserPlus, Users, X } from "lucide-react";
import Image from "next/image";
import { FormEvent, useEffect, useMemo, useRef, useState } from "react";

import { api, ApiError } from "@/lib/api";
import type { ChatMessage, RealtimeEvent } from "@/lib/types";
import { useSession } from "@/store/session";

const WS_URL = process.env.NEXT_PUBLIC_WS_URL ?? "ws://localhost:8080/ws";

export function Workspace() {
  const token = useSession((state) => state.token)!;
  const user = useSession((state) => state.user)!;
  const clearSession = useSession((state) => state.clearSession);
  const queryClient = useQueryClient();
  const [serverId, setServerId] = useState<string>();
  const [channelId, setChannelId] = useState<string>();
  const [mobileNav, setMobileNav] = useState(false);
  const [notice, setNotice] = useState<string>();
  const bottomRef = useRef<HTMLDivElement>(null);

  const servers = useQuery({ queryKey: ["servers"], queryFn: () => api.servers(token) });
  const activeServerId = serverId ?? servers.data?.[0]?.id;

  const detail = useQuery({
    queryKey: ["server", activeServerId],
    queryFn: () => api.server(activeServerId!, token),
    enabled: Boolean(activeServerId),
  });
  const activeChannelId = detail.data?.channels.some((channel) => channel.id === channelId)
    ? channelId
    : detail.data?.channels[0]?.id;

  const messages = useQuery({
    queryKey: ["messages", activeChannelId],
    queryFn: () => api.messages(activeChannelId!, token),
    enabled: Boolean(activeChannelId),
  });

  useEffect(() => { bottomRef.current?.scrollIntoView({ behavior: "smooth" }); }, [messages.data]);

  useEffect(() => {
    if (!activeChannelId) return;
    const client = new Client({
      brokerURL: WS_URL,
      connectHeaders: { Authorization: `Bearer ${token}` },
      reconnectDelay: 4000,
      onConnect: () => client.subscribe(`/topic/channels/${activeChannelId}`, (frame) => {
        const event = JSON.parse(frame.body) as RealtimeEvent<ChatMessage>;
        queryClient.setQueryData<ChatMessage[]>(["messages", activeChannelId], (current = []) =>
          current.some((item) => item.id === event.data.id) ? current : [event.data, ...current]);
      }),
    });
    client.activate();
    return () => { void client.deactivate(); };
  }, [activeChannelId, queryClient, token]);

  useEffect(() => {
    if (!activeServerId) return;
    const beat = () => api.heartbeat(activeServerId, token).catch(() => undefined);
    void beat();
    const timer = window.setInterval(beat, 40_000);
    return () => window.clearInterval(timer);
  }, [activeServerId, token]);

  const send = useMutation({
    mutationFn: (content: string) => api.sendMessage(activeChannelId!, content, token),
    onSuccess: (created) => queryClient.setQueryData<ChatMessage[]>(["messages", activeChannelId], (current = []) =>
      current.some((item) => item.id === created.id) ? current : [created, ...current]),
    onError: (error) => setNotice(error instanceof ApiError ? error.message : "Não foi possível enviar."),
  });

  const activeChannel = detail.data?.channels.find((channel) => channel.id === activeChannelId);
  const orderedMessages = useMemo(() => [...(messages.data ?? [])].reverse(), [messages.data]);

  async function createServer() {
    const name = window.prompt("Nome do novo servidor");
    if (!name?.trim()) return;
    try {
      const created = await api.createServer(name, token);
      await queryClient.invalidateQueries({ queryKey: ["servers"] });
      setServerId(created.id);
    } catch (error) { setNotice(error instanceof ApiError ? error.message : "Não foi possível criar."); }
  }

  async function createChannel() {
    if (!activeServerId) return;
    const name = window.prompt("Nome do novo canal");
    if (!name?.trim()) return;
    try {
      await api.createChannel(activeServerId, name, token);
      await queryClient.invalidateQueries({ queryKey: ["server", activeServerId] });
    } catch (error) { setNotice(error instanceof ApiError ? error.message : "Não foi possível criar."); }
  }

  async function addMember() {
    if (!activeServerId) return;
    const email = window.prompt("E-mail da pessoa que deseja adicionar");
    if (!email?.trim()) return;
    try { await api.addMember(activeServerId, email, token); setNotice("Membro adicionado ao servidor."); }
    catch (error) { setNotice(error instanceof ApiError ? error.message : "Não foi possível adicionar."); }
  }

  function submitMessage(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = event.currentTarget;
    const data = new FormData(form);
    const content = String(data.get("message")).trim();
    if (!content) return;
    send.mutate(content);
    form.reset();
  }

  return (
    <main className="workspace">
      <nav className={`workspace-nav ${mobileNav ? "is-open" : ""}`} aria-label="Navegação dos servidores">
        <button className="nav-close" onClick={() => setMobileNav(false)} aria-label="Fechar navegação"><X /></button>
        <div className="server-rail">
          <Image className="rail-logo" src="/discorde-mark.svg" width={44} height={44} alt="Discorde" />
          <div className="rail-line" />
          {servers.data?.map((server, index) => <button key={server.id} onClick={() => { setServerId(server.id); setMobileNav(false); }} className={`server-avatar ${server.id === activeServerId ? "active" : ""}`} title={server.name}>{server.name.slice(0, 2).toUpperCase()}<span>{String(index + 1).padStart(2, "0")}</span></button>)}
          <button className="server-avatar add" onClick={createServer} aria-label="Criar servidor"><Plus /></button>
        </div>
        <aside className="channel-sidebar">
          <header><div><small>ESPAÇO ATUAL</small><strong>{detail.data?.name ?? "Discorde"}</strong></div><ChevronDown size={18} /></header>
          <div className="channel-search"><Search size={15} /><span>Buscar conversa</span><kbd>⌘ K</kbd></div>
          <div className="channel-group"><div className="group-title"><span>CANAIS DE TEXTO</span><button onClick={createChannel} aria-label="Criar canal"><Plus size={16} /></button></div>
            {detail.data?.channels.map((channel) => <button key={channel.id} onClick={() => { setChannelId(channel.id); setMobileNav(false); }} className={`channel-item ${channel.id === activeChannelId ? "active" : ""}`}><Hash size={17} />{channel.name}</button>)}
          </div>
          <div className="user-dock"><span className="avatar">{user.username.slice(0, 2).toUpperCase()}<i /></span><span><b>{user.username}</b><small>online</small></span><button onClick={clearSession} title="Sair"><LogOut size={17} /></button></div>
        </aside>
      </nav>

      <section className="chat-panel">
        <header className="chat-header"><button className="mobile-menu" onClick={() => setMobileNav(true)} aria-label="Abrir navegação"><Menu /></button><Hash size={21} /><strong>{activeChannel?.name ?? "selecione-um-canal"}</strong><span className="channel-description">Converse, compartilhe, construa.</span><div className="header-actions"><Search size={19} /><Bell size={19} /><Users size={19} /></div></header>
        <div className="message-list">
          {messages.isLoading && <div className="empty-state"><span className="pulse" />Carregando mensagens…</div>}
          {!messages.isLoading && !orderedMessages.length && activeChannel && <div className="channel-start"><span><Hash /></span><small>INÍCIO DO CANAL</small><h2>Bem-vindo a #{activeChannel.name}</h2><p>Este é o começo da conversa. Dê o primeiro oi.</p></div>}
          {orderedMessages.map((message, index) => {
            const previous = orderedMessages[index - 1];
            const grouped = previous?.authorId === message.authorId;
            return <article className={`message ${grouped ? "grouped" : ""}`} key={message.id}>{!grouped && <span className="message-avatar">{message.authorUsername.slice(0, 2).toUpperCase()}</span>}<div>{!grouped && <header><b>{message.authorUsername}</b><time>{formatDate(message.createdAt)}</time></header>}<p>{message.content}</p></div></article>;
          })}
          <div ref={bottomRef} />
        </div>
        {notice && <button className="notice" onClick={() => setNotice(undefined)}>{notice}<X size={14} /></button>}
        <form className="composer" onSubmit={submitMessage}><button type="button" aria-label="Adicionar"><Plus size={19} /></button><input name="message" maxLength={2000} disabled={!activeChannelId || send.isPending} placeholder={activeChannel ? `Mensagem em #${activeChannel.name}` : "Selecione um canal"} autoComplete="off" /><button type="button" aria-label="Emoji"><Smile size={20} /></button><button className="send-button" disabled={!activeChannelId || send.isPending} aria-label="Enviar"><Send size={18} /></button></form>
      </section>

      <aside className="member-panel"><header><span>NA CONVERSA</span><b>1</b></header><div className="member"><span className="avatar">{user.username.slice(0, 2).toUpperCase()}<i /></span><div><b>{user.username}</b><small>{detail.data?.ownerId === user.id ? "Proprietário" : "Membro"}</small></div></div>{detail.data?.ownerId === user.id && <button className="invite-button" onClick={addMember}><UserPlus size={16} /> Adicionar pessoa</button>}<div className="member-note"><span>✦</span><p>Mais vozes tornam uma comunidade viva.</p></div></aside>
    </main>
  );
}

function formatDate(value: string) {
  return new Intl.DateTimeFormat("pt-BR", { hour: "2-digit", minute: "2-digit" }).format(new Date(value));
}
