import { Component, computed, inject, input, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { FilterDialog, type FilterGroup } from '../components/filter-dialog';
import { Icon } from '../components/icon';
import { ItemImage } from '../components/item-image';
import { StockBadge } from '../components/stock-badge';
import { InventoryService } from '../data/inventory.service';
import { filterAccessories, type Filters, filterTools, NO_FILTERS } from '../inventory-filter';
import { nameOf } from '../known-values';

@Component({
  selector: 'app-dashboard-page',
  imports: [FilterDialog, Icon, ItemImage, RouterLink, StockBadge, TranslocoDirective],
  templateUrl: './dashboard-page.html',
  styleUrls: ['../components/ui.css', './dashboard-page.css'],
})
export class DashboardPage {
  readonly #router = inject(Router);
  protected readonly inventory = inject(InventoryService);
  protected readonly language = inject(LanguageService);

  /** The `tab` query parameter. */
  readonly tab = input<string>();
  protected readonly showTools = computed(() => this.tab() !== 'accessories');

  protected readonly search = signal('');
  protected readonly filters = signal<Filters>(NO_FILTERS);
  protected readonly isFilterOpen = signal(false);

  // Category and battery options differ per tab, so they only apply to the visible one.
  protected readonly tools = computed(() => {
    const { brand } = this.filters();
    return filterTools(
      this.inventory.tools(),
      this.search(),
      this.showTools() ? this.filters() : { brand },
    );
  });
  protected readonly accessories = computed(() => {
    const { brand, category } = this.filters();
    return filterAccessories(
      this.inventory.accessories(),
      this.search(),
      this.showTools() ? { brand } : { brand, category },
    );
  });
  protected readonly resultCount = computed(
    () => (this.showTools() ? this.tools() : this.accessories()).length,
  );
  protected readonly activeFilterCount = computed(
    () => Object.values(this.filters()).filter((value) => value !== null).length,
  );

  protected nameOf(value: string): string {
    return nameOf(value, this.language.current());
  }

  protected resetFilters(): void {
    this.filters.set(NO_FILTERS);
  }

  protected changeTab(tab: 'tools' | 'accessories'): void {
    this.filters.update(({ brand }) => ({ ...NO_FILTERS, brand }));
    void this.#router.navigate(['/inventory'], {
      queryParams: tab === 'tools' ? {} : { tab },
      replaceUrl: true,
    });
  }

  protected filterGroups(t: (key: string) => string): FilterGroup[] {
    const tools = this.inventory.tools();
    const accessories = this.inventory.accessories();
    const group = (
      key: keyof Filters,
      items: { [K in keyof Filters]?: string | null }[],
    ): FilterGroup => ({
      title: t(`filter.${key}`),
      options: [
        { value: null, label: t('filter.all') },
        ...[...new Set(items.map((item) => item[key]))]
          .filter((value) => !!value)
          .map((value) => ({ value: value as string, label: this.nameOf(value as string) })),
      ],
      selected: this.filters()[key],
      select: (value) => this.filters.update((filters) => ({ ...filters, [key]: value })),
    });

    const brand = group('brand', [...tools, ...accessories]);
    if (!this.showTools()) return [brand, group('category', accessories)];
    return [
      brand,
      group('category', tools),
      group(
        'battery',
        tools.map((tool) => ({ battery: tool.batteryPlatform })),
      ),
    ];
  }
}
