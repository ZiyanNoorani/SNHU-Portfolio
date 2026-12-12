import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of, throwError } from 'rxjs';

import { TripListingComponent } from './trip-listing.component';
import { TripDataService } from '../services/trip-data.service';
import { AuthenticationService } from '../services/authentication.service';
import { trips } from '../data/trips';

describe('TripListingComponent', () => {
  let component: TripListingComponent;
  let fixture: ComponentFixture<TripListingComponent>;
  let tripService: jasmine.SpyObj<TripDataService>;
  let authService: jasmine.SpyObj<AuthenticationService>;

  beforeEach(async () => {
    // Mock service: returns the local trips.ts data instead of calling the API
    tripService = jasmine.createSpyObj('TripDataService', ['getTrips', 'deleteTrip']);
    tripService.getTrips.and.returnValue(of(trips as any));

    // Mock login state: logged in unless a test says otherwise
    authService = jasmine.createSpyObj('AuthenticationService', ['isLoggedIn']);
    authService.isLoggedIn.and.returnValue(true);

    await TestBed.configureTestingModule({
      imports: [TripListingComponent],
      providers: [provideRouter([]), { provide: AuthenticationService, useValue: authService }]
    })
    // the component lists TripDataService in its own providers, so override it there
    .overrideComponent(TripListingComponent, {
      set: { providers: [{ provide: TripDataService, useValue: tripService }] }
    })
    .compileComponents();

    fixture = TestBed.createComponent(TripListingComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads trips from the service on init', () => {
    expect(tripService.getTrips).toHaveBeenCalled();
    expect(component.trips.length).toBe(3);
    expect(component.message).toBe('There are 3 trips available.');
  });

  it('renders one trip card per trip', () => {
    const cards = fixture.nativeElement.querySelectorAll('app-trip-card');
    expect(cards.length).toBe(3);
    expect(fixture.nativeElement.textContent).toContain("Dawson's Reef");
  });

  it('shows a message when the database has no trips', () => {
    tripService.getTrips.and.returnValue(of([]));
    component.ngOnInit();
    expect(component.message).toBe('There were no trips retrieved from the database');
  });

  it('shows an error message when the API is down', () => {
    tripService.getTrips.and.returnValue(throwError(() => new Error('offline')));
    component.ngOnInit();
    expect(component.message).toContain('Could not reach the trips API');
  });

  it('Add Trip button routes to add-trip', () => {
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    fixture.nativeElement.querySelector('button.btn-info').click();
    expect(router.navigate).toHaveBeenCalledWith(['add-trip']);
  });

  it('hides the Add Trip button when logged out', () => {
    authService.isLoggedIn.and.returnValue(false);
    fixture.componentRef.changeDetectorRef.markForCheck();
    fixture.detectChanges();
    const buttons = Array.from(fixture.nativeElement.querySelectorAll('button')) as HTMLElement[];
    expect(buttons.some(b => b.textContent?.includes('Add Trip'))).toBeFalse();
  });

  it('reloads the list after a card reports a delete', () => {
    tripService.getTrips.calls.reset();
    component.onTripDeleted();
    expect(tripService.getTrips).toHaveBeenCalledTimes(1);
  });
});
