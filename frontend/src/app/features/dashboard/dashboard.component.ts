import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';

import { BookService } from '../books/services/book.service';
import { MemberService } from '../members/services/member.service';
import { TransactionService } from '../transactions/services/transaction.service';
import { Transaction } from '../transactions/models/transaction.model';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
})
export class DashboardComponent implements OnInit {
  loading = false;

  totalBooks = 0;
  totalMembers = 0;
  totalIssued = 0;
  totalOverdue = 0;
  recent: Transaction[] = [];

  constructor(
    private readonly bookService: BookService,
    private readonly memberService: MemberService,
    private readonly txService: TransactionService,
  ) {}

  ngOnInit(): void {
    this.loading = true;
    // forkJoin: fire all stat queries in parallel, render once all are back.
    // size=1 so we get totalElements cheaply without dragging back rows.
    forkJoin({
      books: this.bookService.list('', 0, 1),
      members: this.memberService.list('', 0, 1),
      recent: this.txService.list({}, 0, 5),
    }).subscribe({
      next: ({ books, members, recent }) => {
        this.totalBooks = books.totalElements;
        this.totalMembers = members.totalElements;
        this.recent = recent.content;
        this.totalIssued = recent.content.filter((t) => t.status !== 'RETURNED').length;
        this.totalOverdue = recent.content.filter((t) => t.status === 'OVERDUE').length;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }
}
