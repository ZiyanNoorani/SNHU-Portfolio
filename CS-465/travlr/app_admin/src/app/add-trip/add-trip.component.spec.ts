import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { of } from 'rxjs';

import { AddTripComponent } from './add-trip.component';
import { TripDataService } from '../services/trip-data.service';

describe('AddTripComponent', () => {
  let component: AddTripComponent;
  let fixture: ComponentFixture<AddTripComponent>;
  let tripService: jasmine.SpyObj<TripDataService>;

  const newTrip = {
    _id: null, code: 'MOCK261220', name: 'Mock Reef', length: '3 nights / 4 days',
    start: '2026-12-20', resort: 'Mock Resort, 4 stars', perPerson: '899.00',
    image: 'reef2.jpg', description: '<p>Mock trip for testing</p>'
  };

  beforeEach(async () => {
    tripService = jasmine.createSpyObj('TripDataService', ['addTrip']);
    tripService.addTrip.and.returnValue(of(newTrip as any));

    await TestBed.configureTestingModule({
      imports: [AddTripComponent],
      providers: [provideRouter([]), { provide: TripDataService, useValue: tripService }]
    }).compileComponents();

    fixture = TestBed.createComponent(AddTripComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('does not submit an empty form and shows required messages', () => {
    component.onSubmit();
    fixture.detectChanges();
    expect(tripService.addTrip).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('Trip Code is required');
    expect(fixture.nativeElement.querySelectorAll('.is-invalid').length).toBe(8);
  });

  it('posts a valid trip and returns to the listing', () => {
    const router = TestBed.inject(Router);
    spyOn(router, 'navigate');
    component.addForm.setValue(newTrip);
    component.onSubmit();
    expect(tripService.addTrip).toHaveBeenCalledWith(newTrip as any);
    expect(router.navigate).toHaveBeenCalledWith(['']);
  });
});
