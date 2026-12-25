import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { CounterStore } from './counter-store';
import { Toasts } from './toasts';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private readonly router = inject(Router);
  protected readonly store = inject(CounterStore);
  protected readonly toasts = inject(Toasts);

  protected signOut(): void {
    this.store.clear();
    void this.router.navigateByUrl('/sign-in');
  }

  protected dismiss(id: number): void {
    this.toasts.dismiss(id);
  }
}
