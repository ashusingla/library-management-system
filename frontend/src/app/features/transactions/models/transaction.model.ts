export type TransactionStatus = 'ISSUED' | 'RETURNED' | 'OVERDUE';

export interface Transaction {
  id: number;
  bookId: number;
  bookTitle: string;
  bookIsbn: string;
  memberId: number;
  memberName: string;
  memberEmail: string;
  issuedAt: string;
  dueDate: string;          // ISO date (yyyy-MM-dd)
  returnedAt: string | null;
  status: TransactionStatus;
}

export interface IssueRequest {
  bookId: number;
  memberId: number;
  dueDate?: string | null;  // optional override
}
