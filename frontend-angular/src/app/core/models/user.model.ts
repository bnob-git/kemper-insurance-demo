export enum UserRole {
  AGENT = 'agent',
  CUSTOMER = 'customer',
  ADMIN = 'admin',
}

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  agentCode: string | null;
  role: UserRole | string;
  region: string | null;
  phone: string;
}

export interface AuthResponse {
  user: User;
  token: string;
}

export interface AuthError {
  message: string;
  code: string;
}
