/** Utilitarios de formatacao. O idioma do usuario (en/pt/es) define o locale de numeros e datas. */
const LOCALES: Record<string, string> = {
  pt: "pt-BR",
  en: "en-US",
  es: "es-ES",
};
let locale = "pt-BR";
export function setLocale(language?: string | null) {
  locale = (language && LOCALES[language]) || "pt-BR";
}
export function getLocale() {
  return locale;
}
export function formatMoney(
  value: number | null | undefined,
  currency = "USD",
): string {
  const n = Number(value ?? 0);
  try {
    return new Intl.NumberFormat(locale, {
      style: "currency",
      currency,
    }).format(n);
  } catch {
    return `${n.toFixed(2)} ${currency}`;
  }
}
export function formatNumber(value: number, digits = 2): string {
  return new Intl.NumberFormat(locale, {
    minimumFractionDigits: digits,
    maximumFractionDigits: digits,
  }).format(value);
}
export function formatDate(iso: string | null | undefined): string {
  if (!iso) return "";
  // datas "yyyy-MM-dd" (LocalDate) sao interpretadas em horario local para nao "voltar um dia"
  const d = /^\d{4}-\d{2}-\d{2}$/.test(iso)
    ? new Date(`${iso}T00:00:00`)
    : new Date(iso);
  return new Intl.DateTimeFormat(locale, { dateStyle: "medium" }).format(d);
}
export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return "";
  return new Intl.DateTimeFormat(locale, {
    dateStyle: "medium",
    timeStyle: "short",
  }).format(new Date(iso));
}
/** "2026-12" -> "dez/26" */
export function formatMonth(yearMonth: string): string {
  const [y, m] = yearMonth.split("-").map(Number);
  return new Intl.DateTimeFormat(locale, {
    month: "short",
    year: "2-digit",
  }).format(new Date(y, m - 1, 1));
}
export function initials(name: string): string {
  return name
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0]?.toUpperCase())
    .join("");
}
/** 1000000001 -> "1000 0000 01" (agrupa de 4 em 4 para leitura) */
export function groupAccountNumber(n: string): string {
  return n.replace(/(\d{4})(?=\d)/g, "$1 ");
}
export function cn(
  ...classes: Array<string | false | null | undefined>
): string {
  return classes.filter(Boolean).join(" ");
}
/** Distancia em km entre dois pontos (formula de Haversine). */
export function distanceKm(
  lat1: number,
  lon1: number,
  lat2: number,
  lon2: number,
): number {
  const rad = (x: number) => (x * Math.PI) / 180;
  const dLat = rad(lat2 - lat1);
  const dLon = rad(lon2 - lon1);
  const a =
    Math.sin(dLat / 2) ** 2 +
    Math.cos(rad(lat1)) * Math.cos(rad(lat2)) * Math.sin(dLon / 2) ** 2;
  return 6371 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
}
