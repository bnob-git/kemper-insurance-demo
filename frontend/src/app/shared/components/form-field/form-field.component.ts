import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { AbstractControl } from '@angular/forms';

@Component({
  selector: 'app-form-field',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div
      class="form-group"
      [class.has-error]="invalid && touched"
      [class.has-success]="valid && touched"
    >
      <label class="control-label" [class.required-field]="required">
        {{ label }}
        @if (required) {
          <span class="text-danger">*</span>
        }
      </label>
      <ng-content />
      @if (invalid && touched) {
        <div class="help-block">
          @if (control?.errors?.['required']) {
            <small>{{ label }} is required.</small>
          }
          @if (control?.errors?.['email']) {
            <small>Please enter a valid email address.</small>
          }
          @if (control?.errors?.['minlength']) {
            <small>{{ label }} is too short.</small>
          }
          @if (control?.errors?.['maxlength']) {
            <small>{{ label }} is too long.</small>
          }
          @if (control?.errors?.['pattern']) {
            <small>{{ label }} format is invalid.</small>
          }
        </div>
      }
    </div>
  `,
})
export class FormFieldComponent {
  @Input({ required: true }) label = '';
  @Input() required = false;
  @Input() control: AbstractControl | null = null;

  get invalid(): boolean {
    return !!this.control && this.control.invalid;
  }
  get valid(): boolean {
    return !!this.control && this.control.valid;
  }
  get touched(): boolean {
    return !!this.control && this.control.touched;
  }
}
