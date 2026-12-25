import { Component, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { BadgeChip } from '../badge-chip';
import { CounterApi, Sale, formatMoney, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-sales',
  imports: [BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Register</p>
        <h1>Sales</h1>
      </div>
      <button type="button" (click)="openSale()">Open sale</button>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Sale</th>
            <th>Status</th>
            <th>Payment</th>
            <th>Total</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (sale of sales(); track sale.id) {
            <tr>
              <td>#{{ sale.id }}</td>
              <td><app-badge [code]="sale.status" [label]="sale.statusLabel" /></td>
              <td>{{ sale.paymentMethodLabel || '—' }}</td>
              <td>{{ money(sale.totalMinor) }}</td>
              <td class="actions">
                @if (sale.status === 'DRAFT') {
                  <button type="button" class="ghost small" (click)="continueSale(sale)">Continue</button>
                  <button type="button" class="ghost small" (click)="cancel(sale)">Cancel</button>
                }
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">No sales for this shop yet.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class SalesPage {
  private readonly api = inject(CounterApi);
  private readonly store = inject(CounterStore);
  private readonly toasts = inject(Toasts);
  private readonly router = inject(Router);
  protected readonly sales = signal<Sale[]>([]);
  protected readonly money = formatMoney;

  constructor() {
    this.load();
  }

  protected openSale(): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.openSale(session).subscribe({
      next: (sale) => {
        this.store.sale.set(sale);
        this.store.invoice.set(null);
        void this.router.navigateByUrl('/sale');
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected continueSale(sale: Sale): void {
    this.store.sale.set(sale);
    this.store.invoice.set(null);
    void this.router.navigateByUrl('/sale');
  }

  protected cancel(sale: Sale): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.cancelSale(session, sale.id).subscribe({
      next: (updated) => {
        if (this.store.sale()?.id === updated.id) {
          this.store.sale.set(updated);
        }
        this.toasts.push('success', `Sale #${updated.id} is ${updated.statusLabel.toLowerCase()}.`);
        this.load();
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  private load(): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.listSales(session).subscribe({
      next: (sales) => this.sales.set(sales),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
