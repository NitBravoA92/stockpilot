import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { BadgeChip } from '../badge-chip';
import { CounterApi, StockLevel, readCounterFailure } from '../counter-api';
import { CounterStore } from '../counter-store';
import { Toasts } from '../toasts';

@Component({
  selector: 'app-receiving',
  imports: [FormsModule, BadgeChip],
  template: `
    <header class="page-head">
      <div>
        <p class="eyebrow">Stock</p>
        <h1>On hand</h1>
      </div>
      <button type="button" (click)="openReceive()">Receive stock</button>
    </header>
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>SKU</th>
            <th>Product</th>
            <th>On hand</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          @for (level of levels(); track level.productId) {
            <tr>
              <td>{{ level.sku }}</td>
              <td>{{ level.productName }}</td>
              <td>{{ level.quantityOnHand }}</td>
              <td><app-badge [code]="level.availabilityCode" [label]="level.availabilityLabel" /></td>
            </tr>
          } @empty {
            <tr><td colspan="4" class="empty">No products to stock yet.</td></tr>
          }
        </tbody>
      </table>
    </div>
    <dialog #editor>
      <form (ngSubmit)="receive()">
        <h2>Receive stock</h2>
        <label>Product
          <select name="productId" [(ngModel)]="productId">
            @for (level of levels(); track level.productId) {
              <option [ngValue]="level.productId">{{ level.productName }}</option>
            }
          </select>
        </label>
        <label>Quantity received <input type="number" name="quantity" [(ngModel)]="quantity" /></label>
        <div class="actions">
          <button type="submit">Receive</button>
          <button type="button" class="ghost" (click)="closeEditor()">Cancel</button>
        </div>
      </form>
    </dialog>
  `
})
export class ReceivingPage {
  private readonly api = inject(CounterApi);
  private readonly store = inject(CounterStore);
  private readonly toasts = inject(Toasts);
  private readonly editor = viewChild<ElementRef<HTMLDialogElement>>('editor');
  protected readonly levels = signal<StockLevel[]>([]);
  protected productId: number | null = null;
  protected quantity = 5;

  constructor() {
    this.load();
  }

  protected openReceive(): void {
    this.productId = this.levels()[0]?.productId ?? null;
    this.editor()?.nativeElement.showModal();
  }

  protected closeEditor(): void {
    this.editor()?.nativeElement.close();
  }

  protected receive(): void {
    const session = this.store.session();
    if (!session || this.productId == null || this.quantity < 1) {
      this.toasts.push('info', 'Choose a product and a quantity.');
      return;
    }
    this.api.receiveStock(session, this.productId, this.quantity).subscribe({
      next: (receipt) => {
        this.toasts.push('success', `Stock is in. ${receipt.quantityOnHand} on hand.`);
        this.closeEditor();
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
    this.api.listStock(session).subscribe({
      next: (levels) => this.levels.set(levels),
      error: (error: unknown) => this.toasts.push('error', readCounterFailure(error))
    });
  }
}
