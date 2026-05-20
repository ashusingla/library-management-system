import { Component, Input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

/**
 * Renders the first relevant validation error for a reactive form control.
 * Keeps form templates terse and consistent across the app.
 */
@Component({
  selector: 'app-field-error',
  template: `
    <div class="field-error" *ngIf="shouldShow">
      <ng-container *ngIf="control?.errors as errors">
        <span *ngIf="errors['required']">This field is required.</span>
        <span *ngIf="errors['email']">Please enter a valid email address.</span>
        <span *ngIf="errors['min']">Value must be ≥ {{ errors['min'].min }}.</span>
        <span *ngIf="errors['max']">Value must be ≤ {{ errors['max'].max }}.</span>
        <span *ngIf="errors['maxlength']">Too long (max {{ errors['maxlength'].requiredLength }} chars).</span>
        <span *ngIf="errors['pattern']">Invalid format.</span>
      </ng-container>
    </div>
  `,
})
export class FieldErrorComponent {
  @Input() control: AbstractControl | null = null;

  get shouldShow(): boolean {
    return !!this.control && this.control.invalid && (this.control.touched || this.control.dirty);
  }
}
