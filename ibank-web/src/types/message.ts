export type MessageSender = 'BANK' | 'USER';

export interface Message {
  id: number;
  sender: MessageSender;
  title?: string;
  body: string;
  read: boolean;
  createdAt: string;
}