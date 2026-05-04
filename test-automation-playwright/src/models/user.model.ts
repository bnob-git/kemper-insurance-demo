/**
 * User test data model representing a portal user account.
 * Used across login, authentication, and permission tests.
 */
export type UserRole = 'AGENT' | 'CUSTOMER' | 'ADMIN' | 'ADJUSTER';

export interface UserTestData {
  email: string;
  password: string;
  role: UserRole | null;
  firstName: string | null;
  lastName: string | null;
  phoneNumber: string | null;
  agentId: string | null;
  active: boolean;
}

export function getFullName(user: UserTestData): string {
  const first = user.firstName ?? '';
  const last = user.lastName ?? '';
  return `${first} ${last}`.trim();
}
