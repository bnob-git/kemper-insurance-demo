import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'kemperCurrency',
  standalone: true,
})
export class KemperCurrencyPipe implements PipeTransform {
  transform(input: number | string | null | undefined, showCents: boolean = true): string {
    if (input === null || input === undefined || input === '' || isNaN(Number(input))) {
      return '$0.00';
    }

    let num = parseFloat(String(input));
    const isNegative = num < 0;
    num = Math.abs(num);

    let formatted: string;
    if (showCents) {
      formatted = num.toFixed(2);
    } else {
      formatted = Math.round(num).toString();
    }

    const parts = formatted.split('.');
    parts[0] = parts[0].replace(/\B(?=(\d{3})+(?!\d))/g, ',');
    formatted = parts.join('.');

    if (isNegative) {
      return '($' + formatted + ')';
    }
    return '$' + formatted;
  }
}
