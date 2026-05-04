/**
 * Date utility helpers ported from DateUtils.java.
 *
 * Two formats are used throughout the test suite:
 *   - Portal/UI format: MM/dd/yyyy (e.g. "01/28/2024")
 *   - Database format: yyyy-MM-dd (e.g. "2024-01-28")
 */

export const PORTAL_DATE_FORMAT = 'MM/dd/yyyy';
export const DB_DATE_FORMAT = 'yyyy-MM-dd';
export const REPORT_DATE_FORMAT = 'yyyy-MM-dd HH:mm:ss';

function pad(n: number, width = 2): string {
  return String(n).padStart(width, '0');
}

function formatPortal(date: Date): string {
  return `${pad(date.getMonth() + 1)}/${pad(date.getDate())}/${date.getFullYear()}`;
}

function formatDb(date: Date): string {
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

function addDays(date: Date, days: number): Date {
  const copy = new Date(date.getTime());
  copy.setDate(copy.getDate() + days);
  return copy;
}

function startOfToday(): Date {
  const d = new Date();
  d.setHours(0, 0, 0, 0);
  return d;
}

export function getTodayFormatted(): string {
  return formatPortal(startOfToday());
}

export function getYesterday(): string {
  return formatPortal(addDays(startOfToday(), -1));
}

export function getTomorrow(): string {
  return formatPortal(addDays(startOfToday(), 1));
}

export function getFutureDateFormatted(daysAhead: number): string {
  return formatPortal(addDays(startOfToday(), daysAhead));
}

export function getPastDateFormatted(daysAgo: number): string {
  return formatPortal(addDays(startOfToday(), -daysAgo));
}

export function getOneYearExpirationDate(): string {
  const today = startOfToday();
  const oneYear = new Date(today.getTime());
  oneYear.setFullYear(oneYear.getFullYear() + 1);
  return formatPortal(oneYear);
}

export function getPolicyEffectiveDate(): string {
  return getTodayFormatted();
}

export function getExpiredPolicyDate(): string {
  return getPastDateFormatted(400);
}

export function parsePortalDate(portalDate: string): Date {
  const parts = portalDate.trim().split('/');
  if (parts.length !== 3) {
    throw new Error(
      `Invalid portal date format: ${portalDate}. Expected: ${PORTAL_DATE_FORMAT}`,
    );
  }
  const [mm, dd, yyyy] = parts.map((p) => Number(p));
  const result = new Date(yyyy, mm - 1, dd);
  if (Number.isNaN(result.getTime())) {
    throw new Error(`Invalid portal date: ${portalDate}`);
  }
  return result;
}

export function parseDbDate(dbDate: string): Date {
  const parts = dbDate.trim().split('-');
  if (parts.length !== 3) {
    throw new Error(`Invalid DB date format: ${dbDate}. Expected: ${DB_DATE_FORMAT}`);
  }
  const [yyyy, mm, dd] = parts.map((p) => Number(p));
  const result = new Date(yyyy, mm - 1, dd);
  if (Number.isNaN(result.getTime())) {
    throw new Error(`Invalid DB date: ${dbDate}`);
  }
  return result;
}

export function isPastDate(portalDate: string): boolean {
  return parsePortalDate(portalDate).getTime() < startOfToday().getTime();
}

export function isFutureDate(portalDate: string): boolean {
  return parsePortalDate(portalDate).getTime() > startOfToday().getTime();
}

export function isStartBeforeEnd(startDate: string, endDate: string): boolean {
  return parsePortalDate(startDate).getTime() < parsePortalDate(endDate).getTime();
}

export function daysBetween(startDate: string, endDate: string): number {
  const start = parsePortalDate(startDate).getTime();
  const end = parsePortalDate(endDate).getTime();
  const msPerDay = 1000 * 60 * 60 * 24;
  return Math.round((end - start) / msPerDay);
}

export function dbToPortalFormat(dbDate: string): string {
  return formatPortal(parseDbDate(dbDate));
}

export function portalToDbFormat(portalDate: string): string {
  return formatDb(parsePortalDate(portalDate));
}

export function getTimestampForFilename(): string {
  const d = new Date();
  return `${d.getFullYear()}${pad(d.getMonth() + 1)}${pad(d.getDate())}_${pad(d.getHours())}${pad(d.getMinutes())}${pad(d.getSeconds())}`;
}

export function getCurrentTimestampForReport(): string {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`;
}

export function dateToPortalFormat(date: Date): string {
  return formatPortal(date);
}

export function dateToDbFormat(date: Date): string {
  return formatDb(date);
}
