import { HttpErrorResponse, HttpEvent, HttpHandler, HttpInterceptor, HttpRequest } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';

import { ApiError } from '../models/page.model';
import { NotificationService } from '../services/notification.service';

/**
 * Centralised HTTP error handling:
 *  - parses our ErrorResponse envelope into a readable toast
 *  - falls back gracefully for network errors / unexpected shapes
 *  - rethrows so components can still react (e.g. clear loading state)
 *
 * Component-level catchError can suppress this by handling the error itself
 * — but the default behaviour means every screen "just works" for free.
 */
@Injectable()
export class ErrorInterceptor implements HttpInterceptor {
  constructor(private readonly notifications: NotificationService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(req).pipe(
      catchError((err: HttpErrorResponse) => {
        this.notifications.error(this.buildMessage(err));
        return throwError(() => err);
      }),
    );
  }

  private buildMessage(err: HttpErrorResponse): string {
    // Network / CORS / server-down
    if (err.status === 0) {
      return 'Cannot reach the server. Please check your connection.';
    }

    // Our backend's structured ErrorResponse
    const body = err.error as ApiError | undefined;
    if (body?.message) {
      if (body.fieldErrors?.length) {
        const fields = body.fieldErrors.map((fe) => `${fe.field}: ${fe.message}`).join(', ');
        return `${body.message} — ${fields}`;
      }
      return body.message;
    }

    return `Request failed (HTTP ${err.status})`;
  }
}
