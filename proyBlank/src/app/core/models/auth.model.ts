export interface LoginRequest {

  login: string;

  password: string;

}

export interface AuthResponse {

  login: string | null;

  message: string;

  jwt: string | null;

  status: boolean;

  fecha: string | null;

  cedula: number | null;

  user: string | null;

  username: string | null;

  foto: string | null;

}