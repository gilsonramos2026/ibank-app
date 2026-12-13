import {
  ArrowLeftRight,
  Banknote,
  CreditCard,
  History,
  LayoutDashboard,
  MapPin,
  MessageSquare,
  Percent,
  PiggyBank,
  Receipt,
  Send,
  Settings,
  Smartphone,
  Users,
  Wallet,
  type LucideIcon,
} from 'lucide-react';

export interface NavItem {
  to: string;
  label: string;
  icon: LucideIcon;
}

export const NAV: NavItem[] = [
  { to: '/', label: 'Início', icon: LayoutDashboard },
  { to: '/accounts', label: 'Contas', icon: Wallet },
  { to: '/cards', label: 'Cartões', icon: CreditCard },
  { to: '/transfer', label: 'Transferir', icon: Send },
  { to: '/beneficiaries', label: 'Favorecidos', icon: Users },
  { to: '/exchange', label: 'Câmbio', icon: ArrowLeftRight },
  { to: '/bills', label: 'Pagar contas', icon: Receipt },
  { to: '/topup', label: 'Recarga', icon: Smartphone },
  { to: '/withdraw', label: 'Saque', icon: Banknote },
  { to: '/savings', label: 'Poupança', icon: PiggyBank },
  { to: '/history', label: 'Extrato e relatório', icon: History },
  { to: '/rates', label: 'Taxas e juros', icon: Percent },
  { to: '/branches', label: 'Agências e caixas', icon: MapPin },
  { to: '/messages', label: 'Mensagens', icon: MessageSquare },
  { to: '/settings', label: 'Configurações', icon: Settings },
  ];

export const BOTTOM = ['/', '/cards', '/transfer', '/history'];