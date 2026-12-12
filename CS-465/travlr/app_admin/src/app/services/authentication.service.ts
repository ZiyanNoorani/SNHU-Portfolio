import { Inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { BROWSER_STORAGE } from '../storage';
import { User } from '../models/user';
import { AuthResponse } from '../models/auth-response';
import { TripDataService } from '../services/trip-data.service';

@Injectable({
  providedIn: 'root'
})
export class AuthenticationService {

  // The current JWT, mirrored from localStorage into a signal.
  // Any template that calls isLoggedIn() reads this signal, so the
  // navbar and the Add/Edit/Delete buttons redraw the moment you log
  // in or out.
  private token = signal<string>('');

  // Setup our storage and service access
  constructor(
    @Inject(BROWSER_STORAGE) private storage: Storage,
    private tripDataService: TripDataService
  ) {
    this.token.set(this.storage.getItem('travlr-token') ?? '');
  }

  // Variable to handle Authentication Responses
  authResp: AuthResponse = new AuthResponse();

  // Get our token from our Storage provider.
  // NOTE: For this application we have decided that we will name
  // the key for our token 'travlr-token'
  public getToken(): string {
    // Make sure we return a string even if we don't have a token
    return this.token() || '';
  }

  // Save our token to our Storage provider.
  public saveToken(token: string): void {
    this.storage.setItem('travlr-token', token);
    this.token.set(token);
  }

  // Logout of our application and remove the JWT from Storage
  public logout(): void {
    this.storage.removeItem('travlr-token');
    this.token.set('');
  }

  // Decode the middle (payload) section of a JWT.
  // JWTs use base64url, so '-' and '_' are swapped back before atob().
  // Returns null if the token is malformed.
  private decodePayload(token: string): any {
    try {
      const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(atob(base64));
    } catch {
      return null;
    }
  }

  // Boolean to determine if we are logged in and the token is
  // still valid. Even if we have a token we will still have to
  // reauthenticate if the token has expired
  public isLoggedIn(): boolean {
    const token: string = this.getToken();
    if (token) {
      const payload = this.decodePayload(token);
      return !!payload && payload.exp > (Date.now() / 1000);
    } else {
      return false;
    }
  }

  // Retrieve the current user. This function should only be called
  // after the calling method has checked to make sure that the user
  // isLoggedIn.
  public getCurrentUser(): User {
    const { email, name } = this.decodePayload(this.getToken()) ?? {};
    return { email, name } as User;
  }

  // Login method that uses the login method in tripDataService.
  // The token is saved as soon as the API answers. The Observable is
  // returned so the caller can react to success (navigate) or failure
  // (show an error) instead of waiting on a timer.
  public login(user: User, passwd: string): Observable<AuthResponse> {
    return this.tripDataService.login(user, passwd)
      .pipe(tap((value: AuthResponse) => {
        this.authResp = value;
        this.saveToken(this.authResp.token);
      }));
  }

  // Register method that uses the register method in
  // tripDataService. The API logs a new user in immediately upon
  // registration, so the token is saved the same way as login.
  public register(user: User, passwd: string): Observable<AuthResponse> {
    return this.tripDataService.register(user, passwd)
      .pipe(tap((value: AuthResponse) => {
        this.authResp = value;
        this.saveToken(this.authResp.token);
      }));
  }
}
