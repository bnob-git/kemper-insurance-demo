import { UserRole } from '../constants/app.constants';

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

export interface AuthenticatedUser extends User {
  password?: string;
}

export interface LoginResponse {
  user: User;
  token: string;
}

export interface LoginError {
  message: string;
  code: string;
}
