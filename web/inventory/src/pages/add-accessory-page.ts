import { Component, effect, inject, signal, untracked } from '@angular/core';
import {
  form,
  FormField,
  FormRoot,
  maxLength,
  pattern,
  required,
  validate,
} from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts, LanguageService } from '@tool-vault/shared';
import { Icon } from '../components/icon';
import { InventoryService } from '../data/inventory.service';
import { nameOf, toStoredValue } from '../known-values';

const MAX_STOCK = 1_000_000;

@Component({
  selector: 'app-add-accessory-page',
  imports: [FormField, FormRoot, Icon, RouterLink, TranslocoDirective],
  templateUrl: './add-accessory-page.html',
  styleUrl: '../components/ui.css',
})
export class AddAccessoryPage {
  readonly #inventory = inject(InventoryService);
  readonly #language = inject(LanguageService);
  readonly #router = inject(Router);
  protected readonly errorTexts = inject(ErrorTexts);

  protected readonly error = signal<unknown>(undefined);

  readonly #model = signal<{
    name: string;
    category: string;
    stock: number | null;
    compatibleWith: string;
  }>({
    name: '',
    category: nameOf('category.batteries', this.#language.current()),
    stock: 1,
    compatibleWith: '20V MAX',
  });
  // The limits are those of the inventory service.
  protected readonly form = form(
    this.#model,
    (path) => {
      required(path.name);
      pattern(path.name, /\S/);
      maxLength(path.name, 200);
      maxLength(path.category, 100);
      maxLength(path.compatibleWith, 200);
      validate(path.stock, ({ value }) => {
        const stock = value();
        return stock !== null && Number.isInteger(stock) && stock >= 0 && stock <= MAX_STOCK
          ? undefined
          : { kind: 'wholeNumber' };
      });
    },
    {
      submission: {
        action: () => this.#save(),
        onInvalid: (field) => field().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  constructor() {
    // A category the app knows is shown in the current language, also after a language switch.
    effect(() => {
      const language = this.#language.current();
      untracked(() =>
        this.#model.update((item) => ({
          ...item,
          category: nameOf(toStoredValue('category', item.category), language),
        })),
      );
    });
  }

  async #save(): Promise<undefined> {
    const item = this.#model();
    this.error.set(undefined);
    try {
      await this.#inventory.addAccessory({
        name: item.name.trim(),
        category: toStoredValue('category', item.category) || 'category.general',
        stock: item.stock ?? 0,
        compatibleWith: item.compatibleWith.trim() || null,
      });
      await this.#router.navigate(['/inventory'], { queryParams: { tab: 'accessories' } });
    } catch (error) {
      this.error.set(error);
    }
  }
}
