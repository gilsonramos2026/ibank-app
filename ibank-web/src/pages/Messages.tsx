import { useEffect, useRef, useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { messagesApi } from '../services/dashboard';
import { errorMessage } from '../api';
import { Alert, Button, Card, PageHeader, PageLoading } from '../components/ui';
import { CheckCheck } from 'lucide-react';
import { MessageBubble, MessageInput } from '../components/messages';


export default function Messages() {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({ queryKey: ['messages'], queryFn: messagesApi.list });
  const [text, setText] = useState('');
  const [sendError, setSendError] = useState('');
  const endRef = useRef<HTMLDivElement>(null);

  const refresh = () =>
    Promise.all([
      qc.invalidateQueries({ queryKey: ['messages'] }),
      qc.invalidateQueries({ queryKey: ['unread'] }),
    ]);

  const send = useMutation({
    mutationFn: () => messagesApi.send(text.trim()),
    onSuccess: () => {
      setText('');
      setSendError('');
      return refresh();
    },
    onError: (e) => setSendError(errorMessage(e)),
  });

  const readAll = useMutation({ mutationFn: messagesApi.readAll, onSuccess: refresh });

  useEffect(() => {
    endRef.current?.scrollIntoView?.({ behavior: 'smooth' });
  }, [data?.length]);

  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;

  const unread = data?.filter((m) => !m.read && m.sender === 'BANK').length ?? 0;
  // a API devolve do mais novo para o mais antigo; no chat mostramos cronologicamente
  const ordered = [...(data ?? [])].sort((a, b) => a.createdAt.localeCompare(b.createdAt) || a.id - b.id);

  return (
    <>
      <PageHeader
        title="Mensagens"
        subtitle="Avisos do banco e atendimento."
        action={
          unread > 0 ? (
            <Button variant="secondary" loading={readAll.isPending} onClick={() => readAll.mutate()}>
              <CheckCheck className="size-4" /> Marcar {unread} como lidas
            </Button>
          ) : undefined
        }
      />
      <Card className="flex h-[60vh] flex-col !p-0">
        <div className="flex-1 space-y-3 overflow-y-auto p-4">
          {ordered.map((m) => (
            <MessageBubble key={m.id} message={m} />
          ))}
          <div ref={endRef} />
        </div>
        <MessageInput
          text={text}
          sendError={sendError}
          sending={send.isPending}
          onTextChange={setText}
          onSubmit={(e) => {
            e.preventDefault();
            if (text.trim()) send.mutate();
          }}
        />
      </Card>
    </>
  );
}