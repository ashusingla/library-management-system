import { Component } from '@angular/core';
import { Observable } from 'rxjs';

import { Notification, NotificationService } from '../../../core/services/notification.service';

@Component({
  selector: 'app-alert-toasts',
  template: `
    <div class="toast-container position-fixed top-0 end-0 p-3" style="z-index: 1080;">
      <div
        *ngFor="let n of notifications$ | async"
        class="toast show align-items-center border-0 mb-2"
        [class.text-bg-success]="n.kind === 'success'"
        [class.text-bg-danger]="n.kind === 'error'"
        [class.text-bg-warning]="n.kind === 'warning'"
        [class.text-bg-info]="n.kind === 'info'"
        role="alert"
        aria-live="assertive"
        aria-atomic="true"
      >
        <div class="d-flex">
          <div class="toast-body">{{ n.message }}</div>
          <button
            type="button"
            class="btn-close btn-close-white me-2 m-auto"
            aria-label="Close"
            (click)="dismiss(n.id)"
          ></button>
        </div>
      </div>
    </div>
  `,
})
export class AlertToastsComponent {
  readonly notifications$: Observable<Notification[]>;

  constructor(private readonly notifications: NotificationService) {
    this.notifications$ = this.notifications.notifications$;
  }

  dismiss(id: number): void {
    this.notifications.dismiss(id);
  }
}
