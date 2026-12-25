import { Component, ElementRef, inject, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { CounterApi, Product, formatMoney, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-catalog',
  imports: [FormsModule, BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Catalog</p>
        <h1>Products</h1>
      </div>
      <button type="button" (click)="openCreate()">Add product</button>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>SKU</th>
            <th>Name</th>
            <th>Price</th>
            <th>Status</th>
            <th></th>
          </tr>
        </thead>
        <tbody>
          @for (product of store.products(); track product.id) {
            <tr>
              <td>{{ product.sku }}</td>
              <td>{{ product.productName }}</td>
              <td>{{ money(product.unitPriceMinor) }}</td>
              <td><app-badge [code]="product.availabilityCode" [label]="product.availabilityLabel" /></td>
              <td class="actions">
                <button type="button" class="ghost small" (click)="openEdit(product)">Edit</button>
                <button type="button" class="ghost small" (click)="toggle(product)">
                  {{ product.isActive ? 'Deactivate' : 'Activate' }}
                </button>
              </td>
            </tr>
          } @empty {
            <tr><td colspan="5" class="empty">The catalog is empty for this shop.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <dialog #editor>
      <form (ngSubmit)="save()">
        <h2>{{ editingId == null ? 'Add product' : 'Edit product' }}</h2>
        @if (editingId == null) {
          <label>SKU <input name="sku" [(ngModel)]="sku" /></label>
        }
        <label>Name <input name="productName" [(ngModel)]="productName" /></label>
        <label>Price <input name="unitPrice" [(ngModel)]="unitPrice" /></label>
        <div class="actions">
          <button type="submit">Save</button>
          <button type="button" class="ghost" (click)="closeEditor()">Cancel</button>
        </div>
      </form>
    </dialog>
  `
})
export class CatalogPage {
  private readonly api = inject(CounterApi);
  private readonly toasts = inject(Toasts);
  private readonly editor = viewChild<ElementRef<HTMLDialogElement>>('editor');
  protected readonly store = inject(CounterStore);
  protected readonly money = formatMoney;
  protected sku = '';
  protected productName = '';
  protected unitPrice = '2.50';
  protected editingId: number | null = null;

  constructor() {
    this.store.loadProducts();
  }

  protected openCreate(): void {
    this.editingId = null;
    this.sku = '';
    this.productName = '';
    this.unitPrice = '2.50';
    this.editor()?.nativeElement.showModal();
  }

  protected openEdit(product: Product): void {
    this.editingId = product.id;
    this.productName = product.productName;
    this.unitPrice = formatMoney(product.unitPriceMinor);
    this.editor()?.nativeElement.showModal();
  }

  protected closeEditor(): void {
    this.editor()?.nativeElement.close();
  }

  protected save(): void {
    const session = this.store.session();
    const unitPriceMinor = Math.round(Number(this.unitPrice) * 100);
    if (!session || !this.productName.trim() || Number.isNaN(unitPriceMinor)) {
      this.toasts.push('info', 'Name and price are required.');
      return;
    }
    const request = this.editingId == null
      ? this.api.createProduct(session, {
          sku: this.sku.trim(),
          productName: this.productName.trim(),
          unitPriceMinor,
          isActive: true
        })
      : this.api.reviseProduct(session, this.editingId, this.productName.trim(), unitPriceMinor);
    request.subscribe({
      next: (product) => {
        this.toasts.push('success', `${product.productName} is ${product.availabilityLabel.toLowerCase()} in the catalog.`);
        this.closeEditor();
        this.store.loadProducts();
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }

  protected toggle(product: Product): void {
    const session = this.store.session();
    if (!session) {
      return;
    }
    this.api.changeAvailability(session, product.id, !product.isActive).subscribe({
      next: (updated) => {
        this.toasts.push('success', `${updated.productName} is ${updated.availabilityLabel.toLowerCase()}.`);
        this.store.loadProducts();
      },
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
