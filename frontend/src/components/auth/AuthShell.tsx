import type { ReactNode } from 'react';
import { Landmark, ShieldCheck, Zap } from 'lucide-react';

/** Moldura das telas publicas (login, cadastro, recuperar senha). */
export function AuthShell({ title, subtitle, children }: { title: string; subtitle?: string; children: ReactNode }) {
  return (
    <div className="grid min-h-screen lg:grid-cols-2">
      <div className="relative hidden flex-col justify-between overflow-hidden bg-gradient-to-br from-brand-700 to-brand-950 p-12 text-white lg:flex">
        <div className="absolute -right-24 top-1/3 size-96 rounded-full bg-white/5" />
        <div className="absolute -bottom-32 -left-20 size-96 rounded-full bg-accent-500/20" />
        <div className="relative flex items-center gap-2">
          <Landmark className="size-8" />
          <span className="text-3xl font-extrabold">iBank</span>
        </div>
        <div className="relative max-w-md">
          <h2 className="text-4xl font-extrabold leading-tight">Seu banco e sua carteira digital em um só lugar.</h2>
          <ul className="mt-8 space-y-4 text-brand-100">
            <li className="flex items-center gap-3"><Zap className="size-5 text-accent-400" /> Transferências, câmbio e pagamentos em segundos</li>
            <li className="flex items-center gap-3"><ShieldCheck className="size-5 text-accent-400" /> Confirmação por código (OTP) em cada operação</li>
          </ul>
        </div>
        <p className="relative text-sm text-brand-200">Projeto de demonstração · dados fictícios</p>
      </div>
      <div className="flex items-center justify-center bg-slate-50 px-4 py-10">
        <div className="w-full max-w-md">
          <div className="mb-8 flex items-center gap-2 text-brand-800 lg:hidden">
            <Landmark className="size-7" />
            <span className="text-2xl font-extrabold">iBank</span>
          </div>
          <h1 className="text-3xl font-bold tracking-tight text-slate-900">{title}</h1>
          {subtitle && <p className="mt-2 text-slate-500">{subtitle}</p>}
          <div className="mt-8">{children}</div>
        </div>
      </div>
    </div>
  );
}
