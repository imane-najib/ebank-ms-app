export type CreditStatus = 'PENDING' | 'ACCEPTED' | 'REJECTED';

export type CreditChannel = 'ANGULAR' | 'TELEGRAM';

export interface CreditRequest {
  id: number;
  reference: string;
  amount: number;
  durationMonths: number;
  customerId: string;
  status: CreditStatus;
  submittedAt: string;
  decisionAt?: string | null;
  decisionReason?: string | null;
  channel: CreditChannel;
}

export interface CreateCreditRequest {
  amount: number;
  durationMonths: number;
}

export interface DecisionCreditRequest {
  status: 'ACCEPTED' | 'REJECTED';
  reason?: string;
}
