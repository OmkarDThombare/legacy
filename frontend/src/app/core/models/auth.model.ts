export interface LoginRequest {
  email: string;
  password?: string;
}

export interface LoginResponse {
  token: string;
  email: string;
  fullName: string;
  role: string;
  status: string;
  id: number;
}

export interface RegisterRequest {
  email: string;
  password?: string;
  fullName: string;
  phoneNumber?: string;
  dob?: string;
  address?: string;
  heartbeatInterval?: number;
  gracePeriod?: number;
  role: string; // ROLE_USER, ROLE_ADMIN, ROLE_NOMINEE
}

export interface UserResponse {
  id: number;
  email: string;
  fullName: string;
  phoneNumber?: string;
  dob?: string;
  address?: string;
  heartbeatInterval?: number;
  gracePeriod?: number;
  lastHeartbeat?: string;
  status: string;
  role: string;
}

export interface MessageResponse {
  message: string;
}
