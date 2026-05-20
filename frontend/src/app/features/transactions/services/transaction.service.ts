import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { IssueRequest, Transaction } from '../models/transaction.model';

@Injectable({ providedIn: 'root' })
export class TransactionService {
  private readonly base = `${environment.apiBaseUrl}/transactions`;

  constructor(private readonly http: HttpClient) {}

  list(filter: { memberId?: number; bookId?: number }, page: number, size: number): Observable<Page<Transaction>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (filter.memberId !== undefined) params = params.set('memberId', filter.memberId);
    if (filter.bookId !== undefined) params = params.set('bookId', filter.bookId);
    return this.http.get<Page<Transaction>>(this.base, { params });
  }

  issue(req: IssueRequest): Observable<Transaction> {
    return this.http.post<Transaction>(`${this.base}/issue`, req);
  }

  returnBook(id: number): Observable<Transaction> {
    return this.http.post<Transaction>(`${this.base}/${id}/return`, {});
  }
}
