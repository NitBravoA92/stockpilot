import { Component, inject, signal } from '@angular/core';
import { CounterApi, Invoice, formatMoney, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-invoice',
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Billing</p>
        <h1>Invoices</h1>
      </div>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>Number</th>
            <th>Sale</th>
            <th>Total</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (invoice of invoices(); track invoice.id) {
            <tr>
              <td>{{ invoice.invoiceNumber }}</td>
              <td>#{{ invoice.saleId }}</td>
              <td>{{ money(invoice.totalMinor) }}</td>
              <td><button type="button" class="ghost small" (click)="download(invoice)">Download PDF</button></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">No invoices yet. Finish a sale on the register, then issue the invoice there.</td></tr>
          }
        </tbody>
      </table>
    </div>
  `
})
export class InvoicePage {
  private readonly api = inject(CounterApi);
  private readonly store = inject(CounterStore);
  private readonly toasts = inject(Toasts);
  protected readonly invoices = signal<Invoice[]>([]);
  protected readonly money = formatMoney;

  constructor() {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.listInvoices(session).subscribe({
      next: (invoices) => this.invoices.set(invoices),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected download(invoice: Invoice): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.downloadPdf(session, invoice.id).subscribe({
      next: (file) => {
        const url = URL.createObjectURL(file);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${invoice.invoiceNumber}.pdf`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
