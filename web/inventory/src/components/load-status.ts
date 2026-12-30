import { Component, computed, inject, input } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts } from '@tool-vault/shared';
import type { Collection } from '../data/collection';

/** Says that a page is still loading, or why its data couldn't be loaded. Otherwise it is empty. */
@Component({
  selector: 'app-load-status',
  imports: [TranslocoDirective],
  template: `
    <ng-container *transloco="let t; prefix: 'inventory'">
      @if (failed().length > 0) {
        <div class="failure" role="alert">
          <p>{{ errorTexts.of(failed()[0].error(), 'inventory.errors') }}</p>
          <button type="button" class="button secondary" (click)="retry()">{{ t('retry') }}</button>
        </div>
      } @else if (isLoading()) {
        <p class="empty" role="status">{{ t('loading') }}</p>
      }
    </ng-container>
  `,
  styleUrl: './ui.css',
  styles: `
    .failure {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      margin-bottom: 16px;
      padding: 12px 16px;
      border-radius: 8px;
      background: #fee2e2;
      color: #991b1b;
    }
  `,
})
export class LoadStatus {
  protected readonly errorTexts = inject(ErrorTexts);

  readonly collections = input.required<Collection<{ id: string }>[]>();

  protected readonly failed = computed(() => this.collections().filter((item) => item.error()));
  protected readonly isLoading = computed(() =>
    this.collections().some((item) => !item.isLoaded()),
  );

  protected retry(): void {
    for (const collection of this.failed()) void collection.load();
  }
}
