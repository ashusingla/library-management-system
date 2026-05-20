import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-loading-spinner',
  template: `
    <div class="d-flex justify-content-center align-items-center p-4" *ngIf="loading">
      <div class="spinner-border text-primary" role="status">
        <span class="visually-hidden">Loading…</span>
      </div>
      <span class="ms-3 text-muted" *ngIf="label">{{ label }}</span>
    </div>
  `,
})
export class LoadingSpinnerComponent {
  @Input() loading = false;
  @Input() label = '';
}
