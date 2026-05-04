export interface AppConfig {
  APP_NAME: string;
  APP_VERSION: string;
  API_BASE_URL: string;
  API_TIMEOUT: number;
  DATE_FORMAT: string;
  CURRENCY_SYMBOL: string;
  ITEMS_PER_PAGE: number;
  MAX_FILE_SIZE: number;
  SESSION_TIMEOUT: number;
  SUPPORT_PHONE: string;
  SUPPORT_EMAIL: string;
}

export enum PolicyType {
  AUTO = 'Auto',
  HOME = 'Home',
  LIFE = 'Life',
  COMMERCIAL = 'Commercial',
}

export enum PolicyStatus {
  ACTIVE = 'Active',
  PENDING = 'Pending',
  CANCELLED = 'Cancelled',
  EXPIRED = 'Expired',
}

export enum ClaimStatus {
  OPEN = 'Open',
  IN_REVIEW = 'InReview',
  SETTLED = 'Settled',
  DENIED = 'Denied',
}

export enum UserRole {
  AGENT = 'agent',
  CUSTOMER = 'customer',
  ADMIN = 'admin',
}
