export type UserRole = 'AGENT' | 'CUSTOMER' | 'ADMIN' | 'agent' | 'customer' | 'admin';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  fullName?: string;
  agentCode?: string | null;
  role: UserRole;
  active?: boolean;
  region?: string | null;
  phone?: string | null;
  lastLogin?: string | null;
  createdAt?: string | null;
  updatedAt?: string | null;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponseData {
  token: string;
  user: User;
}

export interface ApiResponse<T> {
  success: boolean;
  message?: string;
  data?: T;
  timestamp?: string;
  errors?: string[];
  statusCode?: number;
}
