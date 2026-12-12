import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptorsFromDi } from '@angular/common/http';

import { routes } from './app.routes';
import { authInterceptProvider } from './utils/jwt.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    // lets TripDataService talk to the Express API; withInterceptorsFromDi()
    // lets HttpClient use the class-based JwtInterceptor registered below
    provideHttpClient(withInterceptorsFromDi()),
    authInterceptProvider
  ]
};
