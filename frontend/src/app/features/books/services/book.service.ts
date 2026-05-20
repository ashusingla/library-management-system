import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { Book, BookRequest } from '../models/book.model';

/**
 * Thin HTTP wrapper for the /books endpoints. Service layer deliberately
 * doesn't subscribe — components do that — so callers can compose, retry,
 * and unsubscribe predictably.
 */
@Injectable({ providedIn: 'root' })
export class BookService {
  private readonly base = `${environment.apiBaseUrl}/books`;

  constructor(private readonly http: HttpClient) {}

  list(q: string, page: number, size: number, sort = 'title,asc'): Observable<Page<Book>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size)
      .set('sort', sort);
    if (q?.trim()) {
      params = params.set('q', q.trim());
    }
    return this.http.get<Page<Book>>(this.base, { params });
  }

  get(id: number): Observable<Book> {
    return this.http.get<Book>(`${this.base}/${id}`);
  }

  create(req: BookRequest): Observable<Book> {
    return this.http.post<Book>(this.base, req);
  }

  update(id: number, req: BookRequest): Observable<Book> {
    return this.http.put<Book>(`${this.base}/${id}`, req);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.base}/${id}`);
  }
}
