export interface Beneficiary {
  id: number;
  name: string;
  accountNumber: string;
  bankName?: string;
  phone?: string;
  favorite: boolean;
  createdAt: string;
}

export interface BeneficiaryInput {
name: string;
accountNumber: string;
bankName?: string;
phone?: string;
favorite: boolean;
}