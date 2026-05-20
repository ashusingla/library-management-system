import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../../environments/environment';
import { Page } from '../../../core/models/page.model';
import { Member, MemberRequest } from '../models/member.model';

@Injectable({ providedIn: 'root' })
export class MemberService {
  private readonly base = `${environment.apiBaseUrl}/members`;

  constructor(private readonly http: HttpClient) {}

  list(q: string, page: number, size: number, sort = 'name,asc'): Observable<Page<Member>> {
    let params = new HttpParams().set('page', page).set('size', size).set('sort', sort);
    if (q?.trim()) params = params.set('q', q.trim());
    return this.http.get<Page<Member>>(this.base, { params });
  }

  get(id: number): Observable<Member> {
    return this.http.get<Member>(`${this.base}/${id}`);
  }

  create(req: MemberRequest): Observable<Member> {
    return this.http.post<Member>(this.base, req);
  }

  update(id: number, req: MemberRequest): Observable<Member> {
    return this.http.put<Member>(`${this.base}/${id}`, req);
  }

  activate(id: number): Observable<Member> {
    return this.http.post<Member>(`${this.base}/${id}/activate`, {});
  }

  deactivate(id: number): Observable<Member> {
    return this.http.post<Member>(`${this.base}/${id}/deactivate`, {});
  }
}
