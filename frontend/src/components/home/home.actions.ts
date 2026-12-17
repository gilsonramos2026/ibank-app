import {
  ArrowLeftRight,
  Banknote,
  CirclePlus,
  MapPin,
  PiggyBank,
  Receipt,
  Send,
  Smartphone,
  Users,
  type LucideIcon,
} from 'lucide-react';

export interface QuickAction {
  to: string;
  label: string;
  icon: LucideIcon;
}

export const ACTIONS: QuickAction[] = [
  { to: '/deposit', label: 'Depositar', icon: CirclePlus },
  { to: '/transfer', label: 'Transferir', icon: Send },
  { to: '/bills', label: 'Contas', icon: Receipt },
  { to: '/topup', label: 'Recarga', icon: Smartphone },
  { to: '/withdraw', label: 'Saque', icon: Banknote },
  { to: '/exchange', label: 'Câmbio', icon: ArrowLeftRight },
  { to: '/savings', label: 'Poupança', icon: PiggyBank },
  { to: '/beneficiaries', label: 'Favorecidos', icon: Users },
  { to: '/branches', label: 'Agências', icon: MapPin },
];