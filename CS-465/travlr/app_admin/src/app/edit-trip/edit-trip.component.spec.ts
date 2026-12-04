import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';

import { EditTripComponent } from './edit-trip.component';
import { TripDataService } from '../services/trip-data.service';
import { trips } from '../data/trips';

describe('EditTripComponent', () => {
  let component: EditTripComponent;
  let fixture: ComponentFixture<EditTripComponent>;
  let tripService: jasmine.SpyObj<TripDataService>;
  const mockTrip: any = { _id: 'abc123', ...trips[1] }; // Dawson's Reef

  beforeEach(async () => {
    localStorage.setItem('tripCode', mockTrip.code);
    tripService = jasmine.createSpyObj('TripDataService', ['getTrip', 'updateTrip']);
    tripService.getTrip.and.returnValue(of([mockTrip]));
    tripService.updateTrip.and.callFake((t: any) => of(t));

    await TestBed.configureTestingModule({
      imports: [EditTripComponent],
      providers: [provideRouter([]), { provide: TripDataService, useValue: tripService }]
    }).compileComponents();

    fixture = TestBed.createComponent(EditTripComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => localStorage.removeItem('tripCode'));

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('loads the stashed trip into the form', () => {
    expect(tripService.getTrip).toHaveBeenCalledWith('DAWR210315');
    expect(component.editForm.value.name).toBe("Dawson's Reef");
    expect(component.message).toBe('Trip: DAWR210315 retrieved');
  });

  it('converts the ISO start date so the date picker can show it', () => {
    expect(component.editForm.value.start).toBe('2021-03-15');
    const dateInput: HTMLInputElement = fixture.nativeElement.querySelector('input[type=date]');
    expect(dateInput.value).toBe('2021-03-15');
  });

  it('keeps the trip code read-only', () => {
    const codeInput: HTMLInputElement = fixture.nativeElement.querySelector('input[formControlName=code]');
    expect(codeInput.readOnly).toBeTrue();
  });

  it('sends the changed trip with PUT and returns to the listing', () => {
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    component.editForm.patchValue({ perPerson: '1299.00' });
    component.onSubmit();
    const sent: any = tripService.updateTrip.calls.mostRecent().args[0];
    expect(sent.code).toBe('DAWR210315');
    expect(sent.perPerson).toBe('1299.00');
    expect(router.navigate).toHaveBeenCalledWith(['']);
  });

  it('does not submit when a required field is cleared', () => {
    component.editForm.patchValue({ name: '' });
    component.onSubmit();
    expect(tripService.updateTrip).not.toHaveBeenCalled();
  });
});
