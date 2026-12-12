import { TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';

import { AuthenticationService } from './authentication.service';
import { TripDataService } from './trip-data.service';
import { User } from '../models/user';
import { fakeJwt, inOneHour, oneMinuteAgo } from '../utils/fake-jwt';

describe('AuthenticationService', () => {
  let service: AuthenticationService;
  let tripService: jasmine.SpyObj<TripDataService>;
  const user = { name: '', email: 'admin@travlr.com' } as User;

  beforeEach(() => {
    localStorage.removeItem('travlr-token');
    tripService = jasmine.createSpyObj('TripDataService', ['login', 'register']);
    TestBed.configureTestingModule({
      providers: [{ provide: TripDataService, useValue: tripService }]
    });
    service = TestBed.inject(AuthenticationService);
  });

  afterEach(() => localStorage.removeItem('travlr-token'));

  it('is logged out with no token', () => {
    expect(service.getToken()).toBe('');
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('is logged in with an unexpired token', () => {
    service.saveToken(fakeJwt({ email: 'admin@travlr.com', name: 'Admin', exp: inOneHour() }));
    expect(service.isLoggedIn()).toBeTrue();
    expect(localStorage.getItem('travlr-token')).toBeTruthy();
  });

  it('is logged out with an expired token', () => {
    service.saveToken(fakeJwt({ email: 'admin@travlr.com', exp: oneMinuteAgo() }));
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('is logged out with a damaged token instead of throwing', () => {
    service.saveToken('not-a-real-token');
    expect(service.isLoggedIn()).toBeFalse();
  });

  it('reads base64url payloads (names with - or _ characters)', () => {
    service.saveToken(fakeJwt({ email: 'a@b.c', name: '~~~???>>>', exp: inOneHour() }));
    expect(service.isLoggedIn()).toBeTrue();
    expect(service.getCurrentUser().name).toBe('~~~???>>>');
  });

  it('getCurrentUser() returns the email and name from the token', () => {
    service.saveToken(fakeJwt({ email: 'admin@travlr.com', name: 'Admin', exp: inOneHour() }));
    expect(service.getCurrentUser()).toEqual({ email: 'admin@travlr.com', name: 'Admin' } as User);
  });

  it('logout() removes the token', () => {
    service.saveToken(fakeJwt({ exp: inOneHour() }));
    service.logout();
    expect(service.isLoggedIn()).toBeFalse();
    expect(localStorage.getItem('travlr-token')).toBeNull();
  });

  it('login() saves the token the API returns', () => {
    const token = fakeJwt({ email: 'admin@travlr.com', exp: inOneHour() });
    tripService.login.and.returnValue(of({ token }));
    service.login(user, 'pw').subscribe();
    expect(tripService.login).toHaveBeenCalledWith(user, 'pw');
    expect(service.getToken()).toBe(token);
  });

  it('login() saves nothing when the API rejects the password', () => {
    tripService.login.and.returnValue(throwError(() => ({ status: 401 })));
    service.login(user, 'wrong').subscribe({ error: () => {} });
    expect(service.isLoggedIn()).toBeFalse();
  });
});
