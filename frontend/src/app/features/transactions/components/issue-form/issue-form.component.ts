import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { NotificationService } from '../../../../core/services/notification.service';
import { BookService } from '../../../books/services/book.service';
import { Book } from '../../../books/models/book.model';
import { MemberService } from '../../../members/services/member.service';
import { Member } from '../../../members/models/member.model';
import { IssueRequest } from '../../models/transaction.model';
import { TransactionService } from '../../services/transaction.service';

@Component({
  selector: 'app-issue-form',
  templateUrl: './issue-form.component.html',
})
export class IssueFormComponent implements OnInit {
  form!: FormGroup;
  books: Book[] = [];
  members: Member[] = [];
  loadingRefs = false;
  submitting = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly bookService: BookService,
    private readonly memberService: MemberService,
    private readonly txService: TransactionService,
    private readonly notifications: NotificationService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      bookId: [null, [Validators.required]],
      memberId: [null, [Validators.required]],
      dueDate: [null], // optional — backend defaults to today+14
    });

    // For simplicity we load the first page of books/members. In production this
    // would be a server-side autocomplete (typeahead) — easy to swap in later.
    this.loadingRefs = true;
    this.bookService.list('', 0, 100).subscribe({
      next: (resp) => (this.books = resp.content),
    });
    this.memberService.list('', 0, 100).subscribe({
      next: (resp) => {
        // only show active members for issuing
        this.members = resp.content.filter((m) => m.status === 'ACTIVE');
        this.loadingRefs = false;
      },
      error: () => (this.loadingRefs = false),
    });
  }

  /** Find the selected book so we can show "available copies" feedback. */
  get selectedBook(): Book | undefined {
    const id = this.form?.get('bookId')?.value;
    return id ? this.books.find((b) => b.id === Number(id)) : undefined;
  }

  get isOutOfStock(): boolean {
    return !!this.selectedBook && this.selectedBook.availableCopies <= 0;
  }

  submit(): void {
    if (this.form.invalid || this.isOutOfStock) {
      this.form.markAllAsTouched();
      return;
    }
    const payload: IssueRequest = {
      bookId: Number(this.form.value.bookId),
      memberId: Number(this.form.value.memberId),
      dueDate: this.form.value.dueDate || null,
    };
    this.submitting = true;
    this.txService.issue(payload).subscribe({
      next: () => {
        this.notifications.success('Book issued successfully.');
        this.router.navigate(['/transactions']);
      },
      error: () => (this.submitting = false),
    });
  }
}
