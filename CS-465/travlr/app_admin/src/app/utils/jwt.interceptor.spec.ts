import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { authInterceptProvider } from './jwt.interceptor';
import { AuthenticationService } from '../services/authentication.service';

describe('JwtInterceptor', () => {
  let http: HttpClient;
  let httpMock: HttpTestingController;
  let authService: jasmine.SpyObj<AuthenticationService>;
  const api = 'http://localhost:3000/api';

  beforeEach(() => {
    authService = jasmine.createSpyObj('AuthenticationService', ['isLoggedIn', 'getToken']);
    authService.getToken.and.returnValue('abc.def.ghi');
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptorsFromDi()),
        provideHttpClientTesting(),
        authInterceptProvider,
        { provide: AuthenticationService, useValue: authService }
      ]
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify());

  it('adds the Bearer token to API calls when logged in', () => {
    authService.isLoggedIn.and.returnValue(true);
    http.put(api + '/trips/GALR210214', {}).subscribe();
    const req = httpMock.expectOne(api + '/trips/GALR210214');
    expect(req.request.headers.get('Authorization')).toBe('Bearer abc.def.ghi');
    req.flush({});
  });

  it('adds no header when logged out', () => {
    authService.isLoggedIn.and.returnValue(false);
    http.post(api + '/trips', {}).subscribe();
    const req = httpMock.expectOne(api + '/trips');
    expect(req.request.headers.has('Authorization')).toBeFalse();
    req.flush({});
  });

  it('skips the header on /login and /register', () => {
    authService.isLoggedIn.and.returnValue(true);
    http.post(api + '/login', {}).subscribe();
    http.post(api + '/register', {}).subscribe();
    expect(httpMock.expectOne(api + '/login').request.headers.has('Authorization')).toBeFalse();
    expect(httpMock.expectOne(api + '/register').request.headers.has('Authorization')).toBeFalse();
  });
});
