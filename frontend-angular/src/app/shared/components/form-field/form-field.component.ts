import { Component, input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

/**
 * Wraps a form control with a label and validation messages — replaces
 * the legacy `<form-field>` AngularJS directive (which used transclude).
 *
 * Usage:
 *   <app-form-field label="Email" [control]="loginForm.controls.email" required>
 *     <input matInput type="email" formControlName="email" />
 *   </app-form-field>
 */
@Component({
  selector: 'app-form-field',
  standalone: true,
  template: `
    <div
      class="form-group"
      [class.has-error]="control() && control()!.invalid && control()!.touched"
      [class.has-success]="control() && control()!.valid && control()!.touched"
    >
      <label class="control-label">
        {{ label() }}
        @if (required()) {
          <span class="text-danger">*</span>
        }
      </label>
      <ng-content />
      @if (control() && control()!.invalid && control()!.touched) {
        <div class="help-block">
          @if (control()!.hasError('required')) {
            <small>{{ label() }} is required.</small>
          }
          @if (control()!.hasError('email')) {
            <small>Please enter a valid email address.</small>
          }
          @if (control()!.hasError('minlength')) {
            <small>{{ label() }} is too short.</small>
          }
          @if (control()!.hasError('maxlength')) {
            <small>{{ label() }} is too long.</small>
          }
          @if (control()!.hasError('pattern')) {
            <small>{{ label() }} format is invalid.</small>
          }
        </div>
      }
    </div>
  `,
  styles: [
    `
      .form-group {
        margin-bottom: 1rem;
      }
      .control-label {
        display: block;
        margin-bottom: 0.25rem;
        font-weight: 500;
      }
      .text-danger {
        color: #d32f2f;
        margin-left: 0.25rem;
      }
      .help-block {
        margin-top: 0.25rem;
        color: #d32f2f;
        font-size: 0.85rem;
      }
      .has-success .control-label {
        color: #2e7d32;
      }
    `,
  ],
})
export class FormFieldComponent {
  readonly label = input<string>('');
  readonly control = input<AbstractControl | null>(null);
  readonly required = input<boolean>(false);
}
