import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';

import { TripDataService } from './trip-data.service';
import { Trip } from '../models/trip';
import { trips } from '../data/trips';

describe('TripDataService', () => {
  let service: TripDataService;
  let httpMock: HttpTestingController;
  const url = 'http://localhost:3000/api/trips';
  const mockTrips = trips as unknown as Trip[];

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()]
    });
    service = TestBed.inject(TripDataService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpMock.verify()); // fails if any unexpected request was made

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('getTrips() sends GET /api/trips and returns the list', () => {
    service.getTrips().subscribe(result => expect(result.length).toBe(3));
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush(mockTrips);
  });

  it('getTrip() sends GET /api/trips/:tripCode', () => {
    service.getTrip('GALR210214').subscribe(result => expect(result[0].name).toBe('Gale Reef'));
    const req = httpMock.expectOne(url + '/GALR210214');
    expect(req.request.method).toBe('GET');
    req.flush([mockTrips[0]]);
  });

  it('addTrip() sends POST /api/trips with the form data', () => {
    service.addTrip(mockTrips[1]).subscribe();
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.body.code).toBe('DAWR210315');
    req.flush(mockTrips[1]);
  });

  it('updateTrip() sends PUT /api/trips/:tripCode using the trip code', () => {
    const changed = { ...mockTrips[2], name: 'Claire Reef Updated' };
    service.updateTrip(changed).subscribe(result => expect(result.name).toBe('Claire Reef Updated'));
    const req = httpMock.expectOne(url + '/CLAR210621');
    expect(req.request.method).toBe('PUT');
    expect(req.request.body.name).toBe('Claire Reef Updated');
    req.flush(changed);
  });

  it('deleteTrip() sends DELETE /api/trips/:tripCode', () => {
    service.deleteTrip('GALR210214').subscribe();
    const req = httpMock.expectOne(url + '/GALR210214');
    expect(req.request.method).toBe('DELETE');
    req.flush(mockTrips[0]);
  });
});
