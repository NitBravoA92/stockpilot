import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { CounterApi, CounterSession, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-sign-in',
  imports: [FormsModule],
  template: `
    <section class="sign-in-screen">
      <form class="card sign-in" (ngSubmit)="signIn()">
        <p class="eyebrow">Counter</p>
        <h1>StockPilot</h1>
        <p class="muted">Sign in to the shop you are working.</p>
        <div class="account-grid">
          @for (account of accounts; track account.username) {
            <button type="button" class="ghost" (click)="choose(account.username, account.password)">{{ account.username }}</button>
          }
        </div>
        <label>Username <input name="username" [ngModel]="username()" (ngModelChange)="username.set($event)" /></label>
        <label>Password <input type="password" name="password" [ngModel]="password()" (ngModelChange)="password.set($event)" /></label>
        <button type="submit">Open the counter</button>
      </form>
    </section>
  `
})
export class SignInPage {
  private readonly api = inject(CounterApi);
  private readonly store = inject(CounterStore);
  private readonly router = inject(Router);
  private readonly toasts = inject(Toasts);
  protected readonly accounts = [
    { username: 'maria', password: 'maria-secret', tenantCode: 'NORTH' },
    { username: 'north-admin', password: 'north-secret', tenantCode: 'NORTH' },
    { username: 'south-clerk', password: 'south-secret', tenantCode: 'SOUTH' }
  ];
  protected readonly username = signal('maria');
  protected readonly password = signal('maria-secret');

  constructor() {
    if (this.store.session()) {
      void this.router.navigateByUrl('/dashboard');
    }
  }

  protected choose(username: string, password: string): void {
    this.username.set(username);
    this.password.set(password);
  }

  protected signIn(): void {
    const account = this.accounts.find((candidate) => candidate.username === this.username().trim());
    if (!account || account.password !== this.password()) {
      this.toasts.push('info', 'Use one of the counter accounts.');
      return;
    }
    const session: CounterSession = {
      username: account.username,
      password: account.password,
      tenantCode: account.tenantCode
    };
    forkJoin({
      profile: this.api.sessionProfile(session),
      paymentMethods: this.api.paymentMethods(session)
    }).subscribe({
      next: ({ profile, paymentMethods }) => {
        this.store.session.set(session);
        this.store.profile.set(profile);
        this.store.paymentMethods.set(paymentMethods);
        this.store.sale.set(null);
        this.store.invoice.set(null);
        this.store.loadProducts();
        void this.router.navigateByUrl('/dashboard');
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
