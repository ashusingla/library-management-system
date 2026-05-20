import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup } from '@angular/forms';

import { NotificationService } from '../../../../core/services/notification.service';
import { Transaction, TransactionStatus } from '../../models/transaction.model';
import { TransactionService } from '../../services/transaction.service';

@Component({
  selector: 'app-transaction-list',
  templateUrl: './transaction-list.component.html',
})
export class TransactionListComponent implements OnInit {
  filterForm!: FormGroup;
  transactions: Transaction[] = [];
  loading = false;

  page = 0;
  size = 15;
  totalElements = 0;
  totalPages = 0;

  constructor(
    private readonly fb: FormBuilder,
    private readonly txService: TransactionService,
    private readonly notifications: NotificationService,
  ) {}

  ngOnInit(): void {
    this.filterForm = this.fb.group({
      memberId: [''],
      bookId: [''],
    });
    this.load();
  }

  load(): void {
    this.loading = true;
    const memberId = this.filterForm.value.memberId ? Number(this.filterForm.value.memberId) : undefined;
    const bookId = this.filterForm.value.bookId ? Number(this.filterForm.value.bookId) : undefined;

    this.txService.list({ memberId, bookId }, this.page, this.size).subscribe({
      next: (resp) => {
        this.transactions = resp.content;
        this.totalElements = resp.totalElements;
        this.totalPages = resp.totalPages;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.load();
  }

  clearFilters(): void {
    this.filterForm.reset({ memberId: '', bookId: '' });
    this.page = 0;
    this.load();
  }

  changePage(p: number): void {
    if (p < 0 || p >= this.totalPages) return;
    this.page = p;
    this.load();
  }

  onReturn(tx: Transaction): void {
    const ok = confirm(`Return "${tx.bookTitle}" issued to ${tx.memberName}?`);
    if (!ok) return;

    this.txService.returnBook(tx.id).subscribe({
      next: (updated) => {
        Object.assign(tx, updated);
        this.notifications.success('Book returned. Stock updated.');
      },
    });
  }

  statusClass(status: TransactionStatus): string {
    return status.toLowerCase();
  }

  /** A transaction is open (can be returned) if not yet RETURNED. */
  isOpen(tx: Transaction): boolean {
    return tx.status !== 'RETURNED';
  }
}
