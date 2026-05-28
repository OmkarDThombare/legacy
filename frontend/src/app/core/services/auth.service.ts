import { Injectable, signal, computed } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Router } from '@angular/router';

import { environment } from '../../../environments/environment';

import {
  LoginRequest,
  LoginResponse,
  RegisterRequest,
  UserResponse
} from '../models/auth.model';

import {
  Observable,
  tap
} from 'rxjs';

import { jwtDecode } from 'jwt-decode';

@Injectable({
  providedIn: 'root'
})

export class AuthService {

  private apiUrl =
    `${environment.apiUrl}/auth`;

  currentUserSignal =
    signal<LoginResponse | null>(null);

  isAuthenticated =
    computed(() => !!this.currentUserSignal());

  currentUserRole =
    computed(() =>
      this.currentUserSignal()?.role || null
    );

  currentUserEmail =
    computed(() =>
      this.currentUserSignal()?.email || null
    );

  currentUserId =
    computed(() =>
      this.currentUserSignal()?.id || null
    );

  constructor(
    private http: HttpClient,
    private router: Router
  ) {

    this.autoLogin();
  }

  register(
    request: RegisterRequest
  ): Observable<UserResponse> {

    return this.http.post<UserResponse>(
      `${this.apiUrl}/register`,
      request
    );
  }

  login(
    request: LoginRequest
  ): Observable<LoginResponse> {

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/login`,
      request
    ).pipe(

      tap(response => {

        this.handleAuthentication(response);
      })
    );
  }

  updateProfile(
    request: RegisterRequest
  ): Observable<UserResponse> {

    const email =
      this.currentUserSignal()?.email;

    return this.http.put<UserResponse>(
      `${this.apiUrl}/profile?email=${email}`,
      request
    ).pipe(

      tap(updatedUser => {

        const current =
          this.currentUserSignal();

        if (current) {

          const updated: LoginResponse = {

            ...current,

            fullName:
              updatedUser.fullName,

            email:
              updatedUser.email
          };

          localStorage.setItem(
            'user',
            JSON.stringify(updated)
          );

          this.currentUserSignal.set(updated);
        }
      })
    );
  }

  getProfile(): Observable<UserResponse> {

    const email =
      this.currentUserSignal()?.email;

    return this.http.get<UserResponse>(
      `${this.apiUrl}/profile?email=${email}`
    );
  }

  getAllUsers():
    Observable<UserResponse[]> {

    return this.http.get<UserResponse[]>(
      `${this.apiUrl}/users`
    );
  }

  simulateTimeShift(
    userId: number,
    daysBack: number
  ): Observable<any> {

    return this.http.post(
      `${this.apiUrl}/users/${userId}/simulate-shift`,
      null,
      {
        params: {
          daysBack: daysBack.toString()
        }
      }
    );
  }

  logout(): void {

    localStorage.removeItem('token');

    localStorage.removeItem('user');

    this.currentUserSignal.set(null);

    this.router.navigate(['/login']);
  }

  getToken(): string | null {

    return localStorage.getItem('token');
  }

  private handleAuthentication(
    response: LoginResponse
  ): void {

    localStorage.setItem(
      'token',
      response.token
    );

    localStorage.setItem(
      'user',
      JSON.stringify(response)
    );

    this.currentUserSignal.set(response);
  }

  private autoLogin(): void {

    const token =
      this.getToken();

    const userJson =
      localStorage.getItem('user');

    if (!token || !userJson) {
      return;
    }

    try {

      const decoded: any =
        jwtDecode(token);

      const isExpired =
        decoded.exp * 1000 < Date.now();

      if (isExpired) {

        this.logout();

        return;
      }

      const user: LoginResponse =
        JSON.parse(userJson);

      this.currentUserSignal.set(user);

    } catch (e) {

      this.logout();
    }
  }

  hasRole(
    allowedRoles: string[]
  ): boolean {

    const userRole =
      this.currentUserRole();

    if (!userRole) {
      return false;
    }

    return allowedRoles.includes(userRole);
  }
}