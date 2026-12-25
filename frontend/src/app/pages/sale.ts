import { Component, effect, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { CounterApi, formatMoney, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-sale',
  imports: [FormsModule, BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Register</p>
        <h1>Register</h1>
      </div>
      @if (store.sale(); as sale) {
        <app-badge [code]="sale.status" [label]="sale.statusLabel" />
      }
    </header>
    @if (!store.sale()) {
      <section class="card">
        <p>Open a sale before adding lines.</p>
        <button type="button" (click)="openSale()">Open sale</button>
      </section>
    } @else {
      <div class="split">
        <form class="card" (ngSubmit)="addLine()">
          <label>Product
            <select name="productId" [(ngModel)]="productId">
              @for (product of store.products(); track product.id) {
                <option [ngValue]="product.id">{{ product.productName }}</option>
              }
            </select>
          </label>
          <label>Quantity <input type="number" name="quantity" [(ngModel)]="quantity" /></label>
          <button type="submit">Add line</button>
        </form>
        <section class="card">
          <h2>{{ money(store.sale()!.totalMinor) }}</h2>
          @for (line of store.sale()!.lines; track line.productId) {
            <p class="row"><span>{{ line.sku }} × {{ line.quantity }}</span><span>{{ money(line.unitPriceMinor * line.quantity) }}</span></p>
          } @empty {
            <p class="empty">No lines yet.</p>
          }
          <label>Payment
            <select name="paymentMethod" [(ngModel)]="paymentMethod">
              @for (method of store.paymentMethods(); track method.code) {
                <option [value]="method.code">{{ method.label }}</option>
              }
            </select>
          </label>
          <div class="actions">
            <button type="button" (click)="complete()">Take payment</button>
            @if (store.sale()!.paymentMethodLabel) {
              <app-badge [code]="store.sale()!.paymentMethod!" [label]="store.sale()!.paymentMethodLabel!" />
            }
          </div>
          @if (store.sale()!.status === 'COMPLETED') {
            <button type="button" class="ghost" (click)="issue()">Issue invoice</button>
          }
        </section>
      </div>
    }
  `
})
export class SalePage {
  private readonly api = inject(CounterApi);
  private readonly toasts = inject(Toasts);
  protected readonly store = inject(CounterStore);
  protected readonly money = formatMoney;
  protected productId: number | null = null;
  protected quantity = 1;
  protected paymentMethod = '';

  constructor() {
    this.store.loadProducts();
    effect(() => {
      const products = this.store.products();
      if (this.productId == null && products[0]) {
        this.productId = products[0].id;
      }
      const methods = this.store.paymentMethods();
      if (!this.paymentMethod && methods[0]) {
        this.paymentMethod = methods[0].code;
      }
    });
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
        this.toasts.push('success', `The sale is ${sale.statusLabel.toLowerCase()}.`);
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected addLine(): void {
    const session = this.store.session();
    const sale = this.store.sale();
    if (!session || !sale || this.productId == null) {
      return;
    }
    this.api.addLine(session, sale.id, this.productId, this.quantity).subscribe({
      next: (updated) => this.store.sale.set(updated),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected complete(): void {
    const session = this.store.session();
    const sale = this.store.sale();
    if (!session || !sale) {
      return;
    }
    this.api.completeSale(session, sale.id, this.paymentMethod).subscribe({
      next: (updated) => {
        this.store.sale.set(updated);
        this.toasts.push('success', `The sale is ${updated.statusLabel.toLowerCase()}.`);
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected issue(): void {
    const session = this.store.session();
    const sale = this.store.sale();
    if (!session || !sale) {
      return;
    }
    this.api.createInvoice(session, sale.id).subscribe({
      next: (invoice) => {
        this.store.invoice.set(invoice);
        this.toasts.push('success', `Invoice ${invoice.invoiceNumber} is ready.`);
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
