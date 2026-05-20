import { CommonModule } from '@angular/common';
import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AlertToastsComponent } from './components/alert/alert-toasts.component';
import { FieldErrorComponent } from './components/confirm-dialog/field-error.component';
import { LoadingSpinnerComponent } from './components/loading-spinner/loading-spinner.component';

/**
 * Reusable building blocks consumed by every feature module.
 * Re-exports CommonModule + Forms so feature modules only need to import
 * SharedModule for the common case.
 */
@NgModule({
  declarations: [LoadingSpinnerComponent, AlertToastsComponent, FieldErrorComponent],
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  exports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    LoadingSpinnerComponent,
    AlertToastsComponent,
    FieldErrorComponent,
  ],
})
export class SharedModule {}
