import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatFormFieldModule } from '@angular/material/form-field';

@Component({
  selector: 'app-form-field',
  standalone: true,
  imports: [CommonModule, MatFormFieldModule],
  template: `
    <mat-form-field [appearance]="appearance" class="full-width">
      <mat-label>
        {{ label }}
        @if (required) {
          <span class="required">*</span>
        }
      </mat-label>
      <ng-content></ng-content>
    </mat-form-field>
  `,
  styles: [
    `
      .full-width {
        width: 100%;
      }
      .required {
        color: #f44336;
      }
    `,
  ],
})
export class FormFieldComponent {
  @Input() label = '';
  @Input() required = false;
  @Input() appearance: 'outline' | 'fill' = 'outline';
}
