import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { LoginComponent } from './login.component';
import { AuthenticationService } from '../services/authentication.service';

describe('LoginComponent', () => {
  let component: LoginComponent;
  let fixture: ComponentFixture<LoginComponent>;
  let authService: jasmine.SpyObj<AuthenticationService>;
  let router: Router;

  beforeEach(async () => {
    authService = jasmine.createSpyObj('AuthenticationService', ['login']);

    await TestBed.configureTestingModule({
      imports: [LoginComponent],
      providers: [provideRouter([]), { provide: AuthenticationService, useValue: authService }]
    }).compileComponents();

    router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    fixture = TestBed.createComponent(LoginComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('asks for both fields before calling the API', () => {
    component.credentials = { email: 'admin@travlr.com', password: '' };
    component.onLoginSubmit();
    expect(authService.login).not.toHaveBeenCalled();
    expect(component.formError()).toContain('required');
  });

  it('goes to the trip list after a successful login', () => {
    authService.login.and.returnValue(of({ token: 'abc.def.ghi' }));
    component.credentials = { email: 'admin@travlr.com', password: 'pw' };
    component.onLoginSubmit();
    expect(authService.login).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['']);
  });

  it('shows an error and stays put on a wrong password', () => {
    authService.login.and.returnValue(throwError(() => ({ status: 401 })));
    component.credentials = { email: 'admin@travlr.com', password: 'wrong' };
    component.onLoginSubmit();
    fixture.detectChanges();
    expect(router.navigate).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Incorrect email or password');
    expect(component.credentials.password).toBe('');
  });
});
