import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  tone: 'success' | 'error' | 'info';
  text: string;
}

@Injectable({ providedIn: 'root' })
export class Toasts {
  readonly items = signal<Toast[]>([]);
  private nextId = 1;

  push(tone: Toast['tone'], text: string): void {
    const id = this.nextId++;
    this.items.update((current) => [...current, { id, tone, text }]);
    window.setTimeout(() => this.dismiss(id), 4600);
  }

  dismiss(id: number): void {
    this.items.update((current) => current.filter((toast) => toast.id !== id));
  }
}
