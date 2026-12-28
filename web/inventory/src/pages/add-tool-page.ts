import { Component, effect, inject, signal, untracked } from '@angular/core';
import { form, FormField, FormRoot, pattern, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService } from '@tool-vault/shared';
import { BarcodeScannerDialog } from '../components/barcode-scanner-dialog';
import { Icon } from '../components/icon';
import { InventoryService } from '../data/inventory.service';
import { nameOf, toStoredValue } from '../known-values';

@Component({
  selector: 'app-add-tool-page',
  imports: [BarcodeScannerDialog, FormField, FormRoot, Icon, RouterLink, TranslocoDirective],
  templateUrl: './add-tool-page.html',
  styleUrl: '../components/ui.css',
  styles: `
    .code-row {
      display: flex;
      align-items: flex-end;
      gap: 10px;
    }

    .code-row label {
      flex: 1;
      min-width: 0;
    }
  `,
})
export class AddToolPage {
  readonly #inventory = inject(InventoryService);
  readonly #language = inject(LanguageService);
  readonly #router = inject(Router);

  readonly #model = signal({ code: '', name: '', brand: '', category: '', batteryPlatform: '' });
  protected readonly form = form(
    this.#model,
    (path) => {
      required(path.name);
      pattern(path.name, /\S/);
    },
    {
      submission: {
        action: () => this.#save(),
        onInvalid: (field) => field().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  protected readonly isScannerOpen = signal(false);
  protected readonly lookup = signal<'idle' | 'loading' | 'failed'>('idle');

  constructor() {
    // A category the app knows is shown in the current language, also after a language switch.
    effect(() => {
      const language = this.#language.current();
      untracked(() =>
        this.#model.update((tool) => ({
          ...tool,
          category: nameOf(toStoredValue('category', tool.category), language),
        })),
      );
    });
  }

  protected async lookUp(code: string): Promise<void> {
    this.isScannerOpen.set(false);
    this.#model.update((tool) => ({ ...tool, code }));
    this.lookup.set('loading');
    try {
      const product = await this.#inventory.lookupBarcode(code);
      const category = nameOf(product.category, this.#language.current());
      this.#model.update((tool) => ({ ...tool, ...product, category }));
      this.lookup.set('idle');
    } catch (error) {
      console.error('Failed to look up barcode:', error);
      this.lookup.set('failed');
    }
  }

  async #save(): Promise<undefined> {
    const tool = this.#model();
    await this.#inventory.addTool({
      name: tool.name.trim(),
      code: tool.code.trim(),
      brand: toStoredValue('brand', tool.brand) || 'brand.generic',
      category: toStoredValue('category', tool.category) || 'category.general',
      batteryPlatform: toStoredValue('platform', tool.batteryPlatform),
    });
    await this.#router.navigate(['/inventory']);
  }
}
