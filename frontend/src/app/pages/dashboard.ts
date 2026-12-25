import { Component, inject, signal } from '@angular/core';
import { CounterApi, CounterSummary, formatMoney, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-dashboard',
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Counter</p>
        <h1>Dashboard</h1>
      </div>
    </header>
    @if (summary(); as current) {
      <section class="metrics">
        <article class="card metric">
          <p class="eyebrow">Completed sales</p>
          <strong>{{ money(current.completedTotalMinor) }}</strong>
        </article>
        <article class="card metric">
          <p class="eyebrow">Invoices</p>
          <strong>{{ current.invoiceCount }}</strong>
        </article>
      </section>
      <div class="split">
        <article class="card">
          <h2>Sales</h2>
          @for (bucket of current.salesByStatus; track bucket.code) {
            <div class="bar-row">
              <span>{{ bucket.label }}</span>
              <div class="bar-track"><div class="bar" [style.width.%]="share(bucket.count, current.salesByStatus)"></div></div>
              <span>{{ bucket.count }}</span>
            </div>
          }
        </article>
        <article class="card">
          <h2>Stock on hand</h2>
          @for (bucket of current.stockOnHand; track bucket.code) {
            <div class="bar-row">
              <span>{{ bucket.label }}</span>
              <div class="bar-track"><div class="bar" [style.width.%]="share(bucket.count, current.stockOnHand)"></div></div>
              <span>{{ bucket.count }}</span>
            </div>
          } @empty {
            <p class="empty">No products yet.</p>
          }
        </article>
      </div>
    }
  `
})
export class DashboardPage {
  private readonly api = inject(CounterApi);
  private readonly store = inject(CounterStore);
  private readonly toasts = inject(Toasts);
  protected readonly summary = signal<CounterSummary | null>(null);
  protected readonly money = formatMoney;

  constructor() {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.dashboard(session).subscribe({
      next: (summary) => this.summary.set(summary),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected share(count: number, buckets: { count: number }[]): number {
    const largest = Math.max(...buckets.map((bucket) => bucket.count), 1);
    return count === 0 ? 0 : Math.max(6, (count / largest) * 100);
  }
}
