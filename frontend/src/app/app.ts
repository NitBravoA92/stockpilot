import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CounterApi, CounterSession, Invoice, Product, Sale, formatMoney, readCounterFailure } from './counter-api';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly counterApi = inject(CounterApi);

  protected readonly accounts = [
    { username: 'maria', password: 'maria-secret', tenantCode: 'NORTH' },
    { username: 'north-admin', password: 'north-secret', tenantCode: 'NORTH' },
    { username: 'south-clerk', password: 'south-secret', tenantCode: 'SOUTH' }
  ];

  protected readonly username = signal('maria');
  protected readonly password = signal('maria-secret');
  protected readonly session = signal<CounterSession | null>(null);
  protected readonly notice = signal('');
  protected readonly products = signal<Product[]>([]);
  protected readonly sale = signal<Sale | null>(null);
  protected readonly invoice = signal<Invoice | null>(null);
  protected readonly money = formatMoney;

  protected sku = '';
  protected productName = '';
  protected unitPrice = '2.50';
  protected quantityReceived = 5;
  protected stockProductId: number | null = null;
  protected lineProductId: number | null = null;
  protected lineQuantity = 1;
  protected paymentMethod = 'CASH';

  protected chooseAccount(username: string, password: string): void {
    this.username.set(username);
    this.password.set(password);
  }

  protected signIn(): void {
    const account = this.accounts.find((candidate) => candidate.username === this.username().trim());
    if (!account || account.password !== this.password()) {
      this.notice.set('Use one of the counter accounts.');
      return;
    }
    const nextSession: CounterSession = {
      username: account.username,
      password: account.password,
      tenantCode: account.tenantCode
    };
    this.session.set(nextSession);
    this.notice.set('');
    this.sale.set(null);
    this.invoice.set(null);
    this.loadProducts();
  }

  protected signOut(): void {
    this.session.set(null);
    this.products.set([]);
    this.sale.set(null);
    this.invoice.set(null);
  }

  protected loadProducts(): void {
    const current = this.session();
    if (!current) {
      return;
    }
    this.counterApi.listProducts(current).subscribe({
      next: (products) => this.products.set(products),
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected createProduct(): void {
    const current = this.session();
    if (!current) {
      return;
    }
    const unitPriceMinor = Math.round(Number(this.unitPrice) * 100);
    this.counterApi.createProduct(current, {
      sku: this.sku,
      productName: this.productName,
      unitPriceMinor,
      isActive: true
    }).subscribe({
      next: (product) => {
        this.stockProductId = product.id;
        this.lineProductId = product.id;
        this.notice.set(`${product.sku} is in the catalog.`);
        this.loadProducts();
      },
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected receiveStock(): void {
    const current = this.session();
    if (!current || this.stockProductId == null) {
      return;
    }
    this.counterApi.receiveStock(current, this.stockProductId, this.quantityReceived).subscribe({
      next: (receipt) => this.notice.set(`On hand: ${receipt.quantityOnHand}.`),
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected openSale(): void {
    const current = this.session();
    if (!current) {
      return;
    }
    this.counterApi.openSale(current).subscribe({
      next: (sale) => {
        this.sale.set(sale);
        this.invoice.set(null);
        this.notice.set(`Sale ${sale.id} is open.`);
      },
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected addLine(): void {
    const current = this.session();
    const sale = this.sale();
    if (!current || !sale || this.lineProductId == null) {
      return;
    }
    this.counterApi.addLine(current, sale.id, this.lineProductId, this.lineQuantity).subscribe({
      next: (updated) => this.sale.set(updated),
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected completeSale(): void {
    const current = this.session();
    const sale = this.sale();
    if (!current || !sale) {
      return;
    }
    this.counterApi.completeSale(current, sale.id, this.paymentMethod).subscribe({
      next: (updated) => {
        this.sale.set(updated);
        this.notice.set(`Sale ${updated.id} is ${updated.status}.`);
      },
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected createInvoice(): void {
    const current = this.session();
    const sale = this.sale();
    if (!current || !sale) {
      return;
    }
    this.counterApi.createInvoice(current, sale.id).subscribe({
      next: (created) => {
        this.invoice.set(created);
        this.notice.set(`Invoice ${created.invoiceNumber} is ready.`);
      },
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }

  protected downloadPdf(): void {
    const current = this.session();
    const invoice = this.invoice();
    if (!current || !invoice) {
      return;
    }
    this.counterApi.downloadPdf(current, invoice.id).subscribe({
      next: (file) => {
        const url = URL.createObjectURL(file);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${invoice.invoiceNumber}.pdf`;
        link.click();
        URL.revokeObjectURL(url);
      },
      error: (error: unknown) => this.notice.set(readCounterFailure(error))
    });
  }
}
