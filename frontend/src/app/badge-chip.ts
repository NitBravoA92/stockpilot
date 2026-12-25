import { Component, computed, input } from '@angular/core';
import { badgeTone } from './badge';

@Component({
  selector: 'app-badge',
  template: `<span class="badge" [attr.data-tone]="tone()">{{ label() }}</span>`
})
export class BadgeChip {
  readonly code = input.required<string>();
  readonly label = input.required<string>();
  protected readonly tone = computed(() => badgeTone(this.code()));
}
