export type BillType = 'ELECTRIC' | 'WATER' | 'INTERNET' | 'GAS' | 'TV';
export interface BillTypeInfo {
code: BillType;
label: string;
}
export interface Invoice {
id: number;
type: BillType;
customerCode: string;
customerName: string;
address?: string;
provider: string;
period: string;
amount: number;
fee: number;
total: number;
currency: string;
dueDate: string;
paid: boolean;
}
export interface PayBillResult {
reference: string;
invoice: Invoice;
accountId: number;
paidAt: string;
}
export interface Carrier {
code: string;
name: string;
}
export interface TopupResult {
reference: string;
phoneNumber: string;
carrier: string;
amount: number;
currency: string;
createdAt: string;
}
