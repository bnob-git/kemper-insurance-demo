import { Pipe, PipeTransform } from '@angular/core';

const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December',
];

const MONTHS_SHORT = [
  'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
  'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec',
];

export type KemperDateFormat = 'long' | 'short' | 'iso' | undefined;

@Pipe({
  name: 'kemperDate',
  standalone: true,
})
export class KemperDatePipe implements PipeTransform {
  transform(input: string | Date | null | undefined, format?: KemperDateFormat): string {
    if (!input) {
      return '';
    }

    const date = input instanceof Date ? input : new Date(input);
    if (isNaN(date.getTime())) {
      return String(input);
    }

    const month = date.getMonth();
    const day = date.getDate();
    const year = date.getFullYear();

    switch (format) {
      case 'long':
        return MONTHS[month] + ' ' + day + ', ' + year;
      case 'short':
        return MONTHS_SHORT[month] + ' ' + day + ', ' + year;
      case 'iso':
        return date.toISOString().split('T')[0];
      default: {
        let mm = (month + 1).toString();
        let dd = day.toString();
        if (mm.length < 2) mm = '0' + mm;
        if (dd.length < 2) dd = '0' + dd;
        return mm + '/' + dd + '/' + year;
      }
    }
  }
}
