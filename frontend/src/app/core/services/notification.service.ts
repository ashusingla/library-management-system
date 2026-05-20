import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export type NotificationKind = 'success' | 'error' | 'info' | 'warning';

export interface Notification {
  id: number;
  kind: NotificationKind;
  message: string;
}

/**
 * App-wide notification stream. Components subscribe via `notifications$`;
 * services push via `success()`, `error()`, etc.
 *
 * Implementation note: a single BehaviorSubject<Notification[]> is fine for
 * a teaching project. For production you'd swap in a CDK overlay portal or
 * ng-bootstrap toast container with proper a11y.
 */
@Injectable({ providedIn: 'root' })
export class NotificationService {
  private nextId = 1;
  private readonly subject = new BehaviorSubject<Notification[]>([]);
  readonly notifications$ = this.subject.asObservable();

  success(message: string): void { this.push('success', message); }
  error(message: string): void   { this.push('error', message); }
  info(message: string): void    { this.push('info', message); }
  warning(message: string): void { this.push('warning', message); }

  dismiss(id: number): void {
    this.subject.next(this.subject.value.filter((n) => n.id !== id));
  }

  private push(kind: NotificationKind, message: string): void {
    const note: Notification = { id: this.nextId++, kind, message };
    this.subject.next([...this.subject.value, note]);

    // Auto-dismiss after 5s. Errors stay a bit longer so users can read.
    const timeout = kind === 'error' ? 8000 : 4000;
    setTimeout(() => this.dismiss(note.id), timeout);
  }
}
