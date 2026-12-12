import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';

import { TripCardComponent } from './trip-card.component';
import { TripDataService } from '../services/trip-data.service';
import { AuthenticationService } from '../services/authentication.service';
import { trips } from '../data/trips';

describe('TripCardComponent', () => {
  let component: TripCardComponent;
  let fixture: ComponentFixture<TripCardComponent>;
  let tripService: jasmine.SpyObj<TripDataService>;
  let authService: jasmine.SpyObj<AuthenticationService>;
  const mockTrip: any = trips[0]; // Gale Reef

  beforeEach(async () => {
    tripService = jasmine.createSpyObj('TripDataService', ['deleteTrip']);
    tripService.deleteTrip.and.returnValue(of(mockTrip));

    // Mock login state: logged in unless a test says otherwise
    authService = jasmine.createSpyObj('AuthenticationService', ['isLoggedIn']);
    authService.isLoggedIn.and.returnValue(true);

    await TestBed.configureTestingModule({
      imports: [TripCardComponent],
      providers: [
        provideRouter([]),
        { provide: TripDataService, useValue: tripService },
        { provide: AuthenticationService, useValue: authService }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(TripCardComponent);
    component = fixture.componentInstance;
    component.trip = mockTrip;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('renders the trip name, resort, price, and image', () => {
    const el: HTMLElement = fixture.nativeElement;
    expect(el.querySelector('.card-header')?.textContent).toContain('Gale Reef');
    expect(el.textContent).toContain('Emerald Bay, 3 stars');
    expect(el.textContent).toContain('$799.00');
    expect(el.querySelector('img')?.getAttribute('src')).toBe('assets/images/reef1.jpg');
  });

  it('shows Edit Trip and Delete buttons when logged in', () => {
    const text = fixture.nativeElement.textContent;
    expect(text).toContain('Edit Trip');
    expect(text).toContain('Delete');
  });

  it('hides Edit Trip and Delete buttons when logged out', () => {
    authService.isLoggedIn.and.returnValue(false);
    fixture.componentRef.changeDetectorRef.markForCheck();
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelectorAll('button').length).toBe(0);
  });

  it('editTrip() stashes the trip code and routes to edit-trip', () => {
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    component.editTrip(mockTrip);
    expect(localStorage.getItem('tripCode')).toBe('GALR210214');
    expect(router.navigate).toHaveBeenCalledWith(['edit-trip']);
  });

  it('deleteTrip() calls the service and emits tripDeleted when confirmed', () => {
    spyOn(window, 'confirm').and.returnValue(true);
    let emitted = '';
    component.tripDeleted.subscribe(code => emitted = code);
    component.deleteTrip(mockTrip);
    expect(tripService.deleteTrip).toHaveBeenCalledWith('GALR210214');
    expect(emitted).toBe('GALR210214');
  });

  it('deleteTrip() does nothing when the user cancels', () => {
    spyOn(window, 'confirm').and.returnValue(false);
    component.deleteTrip(mockTrip);
    expect(tripService.deleteTrip).not.toHaveBeenCalled();
  });
});
