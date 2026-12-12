import { InjectionToken } from '@angular/core';

// Token used to inject the browser's localStorage into our services.
// The JWT is kept here under the key 'travlr-token'.
export const BROWSER_STORAGE = new InjectionToken<Storage>('Browser Storage', {
  providedIn: 'root',
  factory: () => localStorage
});

export class Storage {
}
