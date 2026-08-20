"use client";

import { ArrowRight, Hash, MessageCircleMore, Sparkles } from "lucide-react";
import Image from "next/image";
import { FormEvent, useState } from "react";

import { api, ApiError } from "@/lib/api";
import { useSession } from "@/store/session";

export function AuthScreen() {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [error, setError] = useState<string>();
  const [pending, setPending] = useState(false);
  const setSession = useSession((state) => state.setSession);

  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError(undefined);
    setPending(true);
    const data = new FormData(event.currentTarget);
    try {
      const result = mode === "login"
        ? await api.login({ email: String(data.get("email")), password: String(data.get("password")) })
        : await api.register({
            username: String(data.get("username")),
            email: String(data.get("email")),
            password: String(data.get("password")),
          });
      setSession(result);
    } catch (caught) {
      setError(caught instanceof ApiError ? caught.message : "A API está indisponível. Tente novamente.");
    } finally {
      setPending(false);
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-story">
        <div className="brand"><Image src="/discorde-mark.svg" width={38} height={38} alt="" /> discorde</div>
        <div className="story-copy">
          <span className="eyebrow"><Sparkles size={14} /> feito para estar junto</span>
          <h1>Conversa boa<br />não deveria ter<br /><em>distância.</em></h1>
          <p>Reúna sua turma, organize ideias em canais e acompanhe tudo em tempo real.</p>
        </div>
        <div className="floating-card card-one"><Hash size={18} /><span><b>produto</b><small>12 novas mensagens</small></span></div>
        <div className="floating-card card-two"><MessageCircleMore size={18} /><span><b>ana.dev</b><small>isso ficou incrível ✦</small></span></div>
        <div className="auth-orbit" />
      </section>

      <section className="auth-panel">
        <div className="auth-box">
          <div className="mobile-brand"><Image src="/discorde-mark.svg" width={38} height={38} alt="" /> discorde</div>
          <span className="step">01 — ENTRE NA CONVERSA</span>
          <h2>{mode === "login" ? "Bom te ver de novo." : "Crie seu espaço."}</h2>
          <p>{mode === "login" ? "Entre para continuar de onde parou." : "Sua próxima comunidade começa aqui."}</p>
          <form onSubmit={submit}>
            {mode === "register" && <label>Como devemos te chamar?<input name="username" minLength={3} maxLength={32} required placeholder="seu nome" autoComplete="username" /></label>}
            <label>E-mail<input name="email" type="email" required placeholder="voce@exemplo.com" autoComplete="email" /></label>
            <label>Senha<input name="password" type="password" minLength={8} required placeholder="mínimo de 8 caracteres" autoComplete={mode === "login" ? "current-password" : "new-password"} /></label>
            {error && <div className="form-error" role="alert">{error}</div>}
            <button className="primary-button" disabled={pending}>{pending ? "Só um instante…" : mode === "login" ? "Entrar" : "Criar conta"}<ArrowRight size={18} /></button>
          </form>
          <button className="text-button" onClick={() => { setMode(mode === "login" ? "register" : "login"); setError(undefined); }}>
            {mode === "login" ? "Primeira vez por aqui? Criar conta" : "Já tem uma conta? Entrar"}
          </button>
        </div>
      </section>
    </main>
  );
}
