import type { FormEvent } from 'react';
import { Send } from 'lucide-react';
import { Alert, Button } from '../../components/ui';

interface MessageInputProps {
  text: string;
  sendError: string;
  sending: boolean;
  onTextChange: (value: string) => void;
  onSubmit: (e: FormEvent) => void;
}

export function MessageInput({
  text,
  sendError,
  sending,
  onTextChange,
  onSubmit,
}: MessageInputProps) {
  return (
    <form className="border-t border-slate-100 p-3" onSubmit={onSubmit}>
      {sendError && <Alert kind="error" className="mb-2">{sendError}</Alert>}
      <div className="flex gap-2">
        <input
          aria-label="Mensagem"
          value={text}
          onChange={(e) => onTextChange(e.target.value)}
          maxLength={1000}
          placeholder="Fale com o atendimento…"
          className="flex-1 rounded-xl border-0 bg-slate-100 px-4 py-3 text-sm focus:outline-none focus:ring-2 focus:ring-brand-500"
        />
        <Button type="submit" loading={sending} disabled={!text.trim()} aria-label="Enviar">
          <Send className="size-4" />
        </Button>
      </div>
    </form>
  );
}