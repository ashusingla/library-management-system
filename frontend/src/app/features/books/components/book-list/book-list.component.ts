import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormControl } from '@angular/forms';
import { Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, takeUntil } from 'rxjs/operators';

import { NotificationService } from '../../../../core/services/notification.service';
import { Book } from '../../models/book.model';
import { BookService } from '../../services/book.service';

@Component({
  selector: 'app-book-list',
  templateUrl: './book-list.component.html',
})
export class BookListComponent implements OnInit, OnDestroy {
  readonly search = new FormControl<string>('', { nonNullable: true });

  books: Book[] = [];
  loading = false;

  // Pagination state
  page = 0;
  size = 10;
  totalElements = 0;
  totalPages = 0;

  private readonly destroy$ = new Subject<void>();

  constructor(
    private readonly bookService: BookService,
    private readonly notifications: NotificationService,
  ) {}

  ngOnInit(): void {
    // Debounced search keeps us from spamming the API on every keystroke.
    this.search.valueChanges
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntil(this.destroy$))
      .subscribe(() => {
        this.page = 0;
        this.load();
      });

    this.load();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  load(): void {
    this.loading = true;
    this.bookService.list(this.search.value, this.page, this.size).subscribe({
      next: (resp) => {
        this.books = resp.content;
        this.totalElements = resp.totalElements;
        this.totalPages = resp.totalPages;
        this.loading = false;
      },
      error: () => {
        this.loading = false; // toast already shown by interceptor
      },
    });
  }

  changePage(p: number): void {
    if (p < 0 || p >= this.totalPages) return;
    this.page = p;
    this.load();
  }

  onDelete(book: Book): void {
    // Native confirm keeps the dependency footprint small. Swap for an
    // ng-bootstrap modal in production for better UX & a11y.
    const ok = confirm(`Delete "${book.title}"? This is a soft delete.`);
    if (!ok) return;

    this.bookService.delete(book.id).subscribe({
      next: () => {
        this.notifications.success('Book deleted.');
        this.load();
      },
    });
  }
}
