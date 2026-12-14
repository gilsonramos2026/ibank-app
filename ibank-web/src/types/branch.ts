export type BranchType = 'BRANCH' | 'ATM';
export interface Branch {
id: number;
name: string;
type: BranchType;
address: string;
city: string;
latitude: number;
longitude: number;
phone?: string;
openingHours?: string;
}
export type WithdrawalMethod = 'ATM' | 'BRANCH';
export type WithdrawalStatus = 'READY' | 'CANCELLED' | 'EXPIRED';
export interface Withdrawal {
id: number;
code: string;
amount: number;
currency: string;
method: WithdrawalMethod;
status: WithdrawalStatus;
branchName?: string;
expiresAt: string;
createdAt: string;
}
