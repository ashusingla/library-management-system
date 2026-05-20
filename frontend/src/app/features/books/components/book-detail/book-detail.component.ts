import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { Book } from '../../models/book.model';
import { BookService } from '../../services/book.service';

@Component({
  selector: 'app-book-detail',
  templateUrl: './book-detail.component.html',
})
export class BookDetailComponent implements OnInit {
  book: Book | null = null;
  loading = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly bookService: BookService,
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading = true;
    this.bookService.get(id).subscribe({
      next: (b) => {
        this.book = b;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }
}
