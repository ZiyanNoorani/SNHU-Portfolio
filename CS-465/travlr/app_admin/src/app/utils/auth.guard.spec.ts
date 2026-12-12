import { TestBed } from '@angular/core/testing';
import { provideRouter, Router, UrlTree } from '@angular/router';

import { authGuard } from './auth.guard';
import { AuthenticationService } from '../services/authentication.service';

describe('authGuard', () => {
  let authService: jasmine.SpyObj<AuthenticationService>;
  const runGuard = () =>
    TestBed.runInInjectionContext(() => authGuard({} as any, {} as any));

  beforeEach(() => {
    authService = jasmine.createSpyObj('AuthenticationService', ['isLoggedIn']);
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthenticationService, useValue: authService }]
    });
  });

  it('lets a logged-in user through', () => {
    authService.isLoggedIn.and.returnValue(true);
    expect(runGuard()).toBeTrue();
  });

  it('sends a logged-out user to /login', () => {
    authService.isLoggedIn.and.returnValue(false);
    const result = runGuard() as UrlTree;
    expect(TestBed.inject(Router).serializeUrl(result)).toBe('/login');
  });
});
