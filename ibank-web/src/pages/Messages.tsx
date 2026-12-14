import { useEffect, useRef, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { CheckCheck, Send } from "lucide-react";
import { errorMessage } from "../api/client";
import { Alert, Button, Card, PageHeader, PageLoading } from "../components/ui";
import { formatDateTime } from "../lib/format";
import { messagesApi } from "../api";

export default function Messages() {
  const qc = useQueryClient();
  const { data, isLoading, error } = useQuery({
    queryKey: ["messages"],
    queryFn: messagesApi.list,
  });
  const [text, setText] = useState("");
  const [sendError, setSendError] = useState("");
  const endRef = useRef<HTMLDivElement>(null);
  const refresh = () =>
    Promise.all([
      qc.invalidateQueries({ queryKey: ["messages"] }),
      qc.invalidateQueries({ queryKey: ["unread"] }),
    ]);
  const send = useMutation({
    mutationFn: () => messagesApi.send(text.trim()),
    onSuccess: () => {
      setText("");
      setSendError("");
      return refresh();
    },
    onError: (e) => setSendError(errorMessage(e)),
  });
  const readAll = useMutation({
    mutationFn: messagesApi.readAll,
    onSuccess: refresh,
  });
  useEffect(() => {
    endRef.current?.scrollIntoView?.({ behavior: "smooth" });
  }, [data?.length]);
  if (isLoading) return <PageLoading />;
  if (error) return <Alert kind="error">{errorMessage(error)}</Alert>;
  const unread =
    data?.filter((m) => !m.read && m.sender === "BANK").length ?? 0;
  // a API devolve do mais novo para o mais antigo; no chat mostramos cronologicamente
  const ordered = [...(data ?? [])].sort(
    (a, b) => a.createdAt.localeCompare(b.createdAt) || a.id - b.id,
  );
  return (
    <>
      <PageHeader
        title="Mensagens"
        subtitle="Avisos do banco e atendimento."
        action={
          unread > 0 ? (
            <Button
              variant="secondary"
              loading={readAll.isPending}
              onClick={() => readAll.mutate()}
            >
              <CheckCheck className="size-4" /> Marcar {unread} como lidas
            </Button>
          ) : undefined
        }
      />
      <Card className="flex h-[60vh] flex-col !p-0">
        <div className="flex-1 space-y-3 overflow-y-auto p-4">
          {ordered.map((m) => (
            <div
              key={m.id}
              className={`flex ${m.sender === "USER" ? "justify-end" : "justify-start"}`}
            >
              <div
                className={`max-w-[85%] rounded-2xl px-4 py-2.5 text-sm ${m.sender === "USER" ? "roundedbr-sm bg-brand-700 text-white" : "rounded-bl-sm bg-slate-100 text-slate-800"}`}
              >
                {m.title && (
                  <p className="mb-0.5 flex items-center gap-2 font-semibold">
                    {m.title}
                    {!m.read && m.sender === "BANK" && (
                      <span
                        className="size-2 rounded-full bg-accent-500"
                        aria-label="não lida"
                      />
                    )}
                  </p>
                )}
                <p className="whitespace-pre-wrap">{m.body}</p>
                <p
                  className={`mt-1 text-[10px] ${m.sender === "USER" ? "text-brand-200" : "text-slate400"}`}
                >
                  {formatDateTime(m.createdAt)}
                </p>
              </div>
            </div>
          ))}
          <div ref={endRef} />
        </div>
        <form
          className="border-t border-slate-100 p-3"
          onSubmit={(e) => {
            e.preventDefault();
            if (text.trim()) send.mutate();
          }}
        >
          {sendError && (
            <Alert kind="error" className="mb-2">
              {sendError}
            </Alert>
          )}
          <div className="flex gap-2">
            <input
              aria-label="Mensagem"
              value={text}
              onChange={(e) => setText(e.target.value)}
              maxLength={1000}
              placeholder="Fale com o atendimento…"
              className="flex-1 rounded-xl border-0 bg-slate-100 px-4 py-3
text-sm focus:outline-none focus:ring-2 focus:ring-brand-500"
            />
            <Button
              type="submit"
              loading={send.isPending}
              disabled={!text.trim()}
              aria-label="Enviar"
            >
              <Send className="size-4" />
            </Button>
          </div>
        </form>
      </Card>
    </>
  );
}
