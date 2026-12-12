import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { NavbarComponent } from './navbar.component';
import { AuthenticationService } from '../services/authentication.service';

describe('NavbarComponent', () => {
  let fixture: ComponentFixture<NavbarComponent>;
  let authService: jasmine.SpyObj<AuthenticationService>;

  beforeEach(async () => {
    authService = jasmine.createSpyObj('AuthenticationService', ['isLoggedIn', 'getCurrentUser', 'logout']);
    authService.getCurrentUser.and.returnValue({ email: 'admin@travlr.com', name: 'Admin' });

    await TestBed.configureTestingModule({
      imports: [NavbarComponent],
      providers: [provideRouter([]), { provide: AuthenticationService, useValue: authService }]
    }).compileComponents();

    fixture = TestBed.createComponent(NavbarComponent);
  });

  it('shows Log In when logged out', () => {
    authService.isLoggedIn.and.returnValue(false);
    fixture.detectChanges();
    const text = fixture.nativeElement.textContent;
    expect(text).toContain('Log In');
    expect(text).not.toContain('Log Out');
  });

  it('shows the user email and Log Out when logged in', () => {
    authService.isLoggedIn.and.returnValue(true);
    fixture.detectChanges();
    const text = fixture.nativeElement.textContent;
    expect(text).toContain('admin@travlr.com');
    expect(text).toContain('Log Out');
    expect(text).not.toContain('Log In');
  });

  it('Log Out clears the token and returns to the trip list', () => {
    authService.isLoggedIn.and.returnValue(true);
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    fixture.detectChanges();
    const logout = Array.from(fixture.nativeElement.querySelectorAll('a.nav-link') as NodeListOf<HTMLElement>)
      .find(a => a.textContent?.includes('Log Out'))!;
    logout.click();
    expect(authService.logout).toHaveBeenCalled();
    expect(router.navigate).toHaveBeenCalledWith(['']);
  });
});
