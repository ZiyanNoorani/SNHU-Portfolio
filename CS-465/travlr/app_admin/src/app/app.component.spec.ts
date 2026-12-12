import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { AppComponent } from './app.component';

describe('AppComponent', () => {
  beforeEach(async () => {
    localStorage.removeItem('travlr-token'); // start logged out

    await TestBed.configureTestingModule({
      imports: [AppComponent],
      // the navbar's AuthenticationService needs HttpClient (through TripDataService)
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()]
    }).compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(AppComponent);
    expect(fixture.componentInstance).toBeTruthy();
  });

  it('renders the navbar with a Log In link when logged out', () => {
    const fixture = TestBed.createComponent(AppComponent);
    fixture.detectChanges();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('app-navbar')).toBeTruthy();
    expect(compiled.querySelector('.navbar-brand img')?.getAttribute('alt')).toBe('Travlr Getaways');
    expect(compiled.textContent).toContain('Log In');
    expect(compiled.textContent).not.toContain('Log Out');
  });
});
