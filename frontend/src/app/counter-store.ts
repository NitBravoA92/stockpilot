import { Injectable, inject, signal } from '@angular/core';
import { CodedLabel, CounterApi, CounterProfile, CounterSession, Invoice, Product, Sale, readCounterFailure } from './counter-api';
import { Toasts } from './toasts';

@Injectable({ providedIn: 'root' })
export class CounterStore {
  readonly session = signal<CounterSession | null>(null);
  readonly profile = signal<CounterProfile | null>(null);
  readonly products = signal<Product[]>([]);
  readonly paymentMethods = signal<CodedLabel[]>([]);
  readonly sale = signal<Sale | null>(null);
  readonly invoice = signal<Invoice | null>(null);
  private readonly api = inject(CounterApi);
  private readonly toasts = inject(Toasts);

  loadProducts(): void {
    const session = this.session();
    if (!session) {
      return;
    }
    this.api.listProducts(session).subscribe({
      next: (products) => this.products.set(products),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  clear(): void {
    this.session.set(null);
    this.profile.set(null);
    this.products.set([]);
    this.paymentMethods.set([]);
    this.sale.set(null);
    this.invoice.set(null);
  }
}
