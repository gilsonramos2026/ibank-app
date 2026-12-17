import { formatDateTime } from '../../lib/format';
import type { Message } from '../../types';

interface MessageBubbleProps {
  message: Message;
}

export function MessageBubble({ message: m }: MessageBubbleProps) {
  const isUser = m.sender === 'USER';

  return (
    <div className={`flex ${isUser ? 'justify-end' : 'justify-start'}`}>
      <div
        className={`max-w-[85%] rounded-2xl px-4 py-2.5 text-sm ${
          isUser ? 'rounded-br-sm bg-brand-700 text-white' : 'rounded-bl-sm bg-slate-100 text-slate-800'
        }`}
      >
        {m.title && (
          <p className="mb-0.5 flex items-center gap-2 font-semibold">
            {m.title}
            {!m.read && m.sender === 'BANK' && (
              <span className="size-2 rounded-full bg-accent-500" aria-label="não lida" />
            )}
          </p>
        )}
        <p className="whitespace-pre-wrap">{m.body}</p>
        <p className={`mt-1 text-[10px] ${isUser ? 'text-brand-200' : 'text-slate-400'}`}>
          {formatDateTime(m.createdAt)}
        </p>
      </div>
    </div>
  );
}