import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { NotificationService } from '../../../../core/services/notification.service';
import { Book, BookRequest } from '../../models/book.model';
import { BookService } from '../../services/book.service';

@Component({
  selector: 'app-book-form',
  templateUrl: './book-form.component.html',
})
export class BookFormComponent implements OnInit {
  form!: FormGroup;
  bookId: number | null = null;
  loading = false;
  submitting = false;

  constructor(
    private readonly fb: FormBuilder,
    private readonly bookService: BookService,
    private readonly notifications: NotificationService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  get isEdit(): boolean {
    return this.bookId !== null;
  }

  ngOnInit(): void {
    this.form = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(255)]],
      author: ['', [Validators.required, Validators.maxLength(255)]],
      isbn: ['', [Validators.required, Validators.maxLength(32), Validators.pattern(/^[0-9Xx\-]+$/)]],
      category: ['', [Validators.maxLength(128)]],
      totalCopies: [1, [Validators.required, Validators.min(0)]],
      availableCopies: [1, [Validators.required, Validators.min(0)]],
      shelfLocation: ['', [Validators.maxLength(64)]],
    });

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.bookId = Number(idParam);
      this.loadBook();
    }
  }

  private loadBook(): void {
    if (this.bookId === null) return;
    this.loading = true;
    this.bookService.get(this.bookId).subscribe({
      next: (b: Book) => {
        this.form.patchValue({
          title: b.title,
          author: b.author,
          isbn: b.isbn,
          category: b.category ?? '',
          totalCopies: b.totalCopies,
          availableCopies: b.availableCopies,
          shelfLocation: b.shelfLocation ?? '',
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.router.navigate(['/books']);
      },
    });
  }

  /** Client-side mirror of backend rule: available <= total. */
  get availableExceedsTotal(): boolean {
    const a = this.form.get('availableCopies')?.value;
    const t = this.form.get('totalCopies')?.value;
    return typeof a === 'number' && typeof t === 'number' && a > t;
  }

  submit(): void {
    if (this.form.invalid || this.availableExceedsTotal) {
      this.form.markAllAsTouched();
      return;
    }

    const payload: BookRequest = {
      ...this.form.value,
      category: this.form.value.category || null,
      shelfLocation: this.form.value.shelfLocation || null,
    };

    this.submitting = true;
    const obs$ = this.isEdit
      ? this.bookService.update(this.bookId!, payload)
      : this.bookService.create(payload);

    obs$.subscribe({
      next: () => {
        this.notifications.success(this.isEdit ? 'Book updated.' : 'Book created.');
        this.router.navigate(['/books']);
      },
      error: () => {
        this.submitting = false;
      },
    });
  }

  cancel(): void {
    this.router.navigate(['/books']);
  }
}
