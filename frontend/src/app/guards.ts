import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { CounterStore } from './counter-store';

export const signedIn: CanActivateFn = () => {
  const store = inject(CounterStore);
  if (store.session()) {
    return true;
  }
  return inject(Router).createUrlTree(['/sign-in']);
};
