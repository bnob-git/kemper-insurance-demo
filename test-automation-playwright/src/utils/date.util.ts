import { format, addDays, subDays, addMonths, subYears, parse, isValid, differenceInDays } from 'date-fns';

// Date formats used in the Kemper Insurance portal
export const PORTAL_DATE_FORMAT = 'MM/dd/yyyy';
export const PORTAL_DATETIME_FORMAT = 'MM/dd/yyyy HH:mm';
export const DB_DATE_FORMAT = 'yyyy-MM-dd';
export const REPORT_DATE_FORMAT = 'yyyy-MM-dd HH:mm:ss';
export const FILENAME_DATE_FORMAT = 'yyyyMMdd_HHmmss';

// ----------------------------------------------------------
// Today and relative dates
// ----------------------------------------------------------

export function getTodayFormatted(): string {
  return format(new Date(), PORTAL_DATE_FORMAT);
}

export function getFutureDateFormatted(daysFromToday: number): string {
  return format(addDays(new Date(), daysFromToday), PORTAL_DATE_FORMAT);
}

export function getPastDateFormatted(daysAgo: number): string {
  return format(subDays(new Date(), daysAgo), PORTAL_DATE_FORMAT);
}

export function getFutureDateInMonths(months: number): string {
  return format(addMonths(new Date(), months), PORTAL_DATE_FORMAT);
}

export function getPastDateInYears(years: number): string {
  return format(subYears(new Date(), years), PORTAL_DATE_FORMAT);
}

export function getTomorrow(): string {
  return getFutureDateFormatted(1);
}

export function getYesterday(): string {
  return getPastDateFormatted(1);
}

// ----------------------------------------------------------
// Policy-specific date helpers
// ----------------------------------------------------------

export function getPolicyEffectiveDate(): string {
  return getTodayFormatted();
}

export function getOneYearExpirationDate(): string {
  return getFutureDateInMonths(12);
}

export function getSixMonthExpirationDate(): string {
  return getFutureDateInMonths(6);
}

export function getExpiredPolicyDate(): string {
  return getPastDateFormatted(30);
}

// ----------------------------------------------------------
// Date parsing
// ----------------------------------------------------------

export function parsePortalDate(dateString: string): Date {
  const parsed = parse(dateString.trim(), PORTAL_DATE_FORMAT, new Date());
  if (!isValid(parsed)) {
    throw new Error(`Invalid portal date format: ${dateString}. Expected: ${PORTAL_DATE_FORMAT}`);
  }
  return parsed;
}

export function parseDbDate(dateString: string): Date {
  const parsed = parse(dateString.trim(), DB_DATE_FORMAT, new Date());
  if (!isValid(parsed)) {
    throw new Error(`Invalid DB date format: ${dateString}. Expected: ${DB_DATE_FORMAT}`);
  }
  return parsed;
}

// ----------------------------------------------------------
// Format conversions
// ----------------------------------------------------------

export function portalToDbFormat(portalDateString: string): string {
  const date = parsePortalDate(portalDateString);
  return format(date, DB_DATE_FORMAT);
}

export function dbToPortalFormat(dbDateString: string): string {
  const date = parseDbDate(dbDateString);
  return format(date, PORTAL_DATE_FORMAT);
}

export function formatForFilename(): string {
  return format(new Date(), FILENAME_DATE_FORMAT);
}

export function formatForReport(): string {
  return format(new Date(), REPORT_DATE_FORMAT);
}

// ----------------------------------------------------------
// Date comparison / validation
// ----------------------------------------------------------

export function isDateInFuture(portalDateString: string): boolean {
  const date = parsePortalDate(portalDateString);
  return date > new Date();
}

export function isDateInPast(portalDateString: string): boolean {
  const date = parsePortalDate(portalDateString);
  return date < new Date();
}

export function isDateWithinDays(portalDateString: string, days: number): boolean {
  const date = parsePortalDate(portalDateString);
  const diff = differenceInDays(date, new Date());
  return diff >= 0 && diff <= days;
}

export function daysBetween(dateStr1: string, dateStr2: string): number {
  const date1 = parsePortalDate(dateStr1);
  const date2 = parsePortalDate(dateStr2);
  return Math.abs(differenceInDays(date1, date2));
}
