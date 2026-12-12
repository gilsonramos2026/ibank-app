import type { ReactNode } from 'react';
import { Landmark, ShieldCheck, Zap } from 'lucide-react';

interface AuthShellProps {
  title: string;
  subtitle?: string;
  children: ReactNode;
}

/** Moldura das telas públicas (login, cadastro, recuperar senha). */
export function AuthShell({ title, subtitle, children }: AuthShellProps) {
  return (
    <div className="min-h-screen grid lg:grid-cols-2 bg-slate-50 text-slate-900">
      {/* Painel esquerdo */}
      <aside className="hidden lg:flex flex-col justify-between p-12 bg-slate-950 text-white">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-indigo-600 text-white">
            <Landmark className="h-5 w-5" />
          </div>
          <span className="text-xl font-bold tracking-tight">iBank</span>
        </div>

        <div className="space-y-6 max-w-md">
          <h1 className="text-3xl font-bold leading-tight">
            Seu banco e sua carteira digital em um só lugar.
          </h1>

          <ul className="space-y-4 text-sm text-slate-300">
            <li className="flex items-center gap-3">
              <Zap className="h-4 w-4 text-indigo-400 shrink-0" />
              <span>Transferências, câmbio e pagamentos em segundos</span>
            </li>
            <li className="flex items-center gap-3">
              <ShieldCheck className="h-4 w-4 text-indigo-400 shrink-0" />
              <span>Confirmação por código (OTP) em cada operação</span>
            </li>
          </ul>
        </div>

        <p className="text-xs text-slate-500">
          Projeto de demonstração · dados fictícios
        </p>
      </aside>

      {/* Área do formulário */}
      <main className="flex flex-col justify-center items-center p-6 sm:p-10">
        <div className="w-full max-w-md space-y-6">
          <div className="flex lg:hidden items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-indigo-600 text-white">
              <Landmark className="h-4 w-4" />
            </div>
            <span className="text-lg font-bold tracking-tight">iBank</span>
          </div>

          <div className="space-y-1.5">
            <h2 className="text-2xl font-bold tracking-tight">{title}</h2>
            {subtitle && (
              <p className="text-sm text-slate-500">{subtitle}</p>
            )}
          </div>

          {children}
        </div>
      </main>
    </div>
  );
}