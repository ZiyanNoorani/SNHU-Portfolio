import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthenticationService } from '../services/authentication.service';

// Route guard for the admin-only pages (add-trip, edit-trip).
// Typing /add-trip in the address bar while logged out sends you to /login.
export const authGuard: CanActivateFn = () => {
  const authenticationService = inject(AuthenticationService);
  const router = inject(Router);

  return authenticationService.isLoggedIn()
    ? true
    : router.parseUrl('/login');
};
