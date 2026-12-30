import {
  Component,
  computed,
  effect,
  inject,
  input,
  type OnInit,
  signal,
  untracked,
} from '@angular/core';
import {
  form,
  FormField,
  FormRoot,
  maxLength,
  pattern,
  required,
  validate,
} from '@angular/forms/signals';
import { Router } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts, LanguageService } from '@tool-vault/shared';
import { BarcodeScannerDialog } from '../components/barcode-scanner-dialog';
import { Icon } from '../components/icon';
import { InventoryService } from '../data/inventory.service';
import { nameOf, toStoredValue } from '../known-values';
import { toolTypeOptions } from '../tool-types';
import type { Tool, ToolInput } from '../types';

const MAX_WARRANTY_MONTHS = 1200;

@Component({
  selector: 'app-tool-form',
  imports: [BarcodeScannerDialog, FormField, FormRoot, Icon, TranslocoDirective],
  templateUrl: './tool-form.html',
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
export class ToolForm implements OnInit {
  readonly #inventory = inject(InventoryService);
  readonly #language = inject(LanguageService);
  readonly #router = inject(Router);
  protected readonly errorTexts = inject(ErrorTexts);

  /** The tool to edit. Without it, the form adds a new one. */
  readonly tool = input<Tool>();

  readonly #model = signal<{
    code: string;
    name: string;
    brand: string;
    toolType: string;
    category: string;
    batteryPlatform: string;
    serialNumber: string;
    purchaseDate: string;
    warrantyMonths: number | null;
  }>({
    code: '',
    name: '',
    brand: '',
    toolType: '',
    category: '',
    batteryPlatform: '',
    serialNumber: '',
    purchaseDate: '',
    warrantyMonths: null,
  });
  // The limits are those of the inventory service.
  protected readonly form = form(
    this.#model,
    (path) => {
      required(path.name);
      pattern(path.name, /\S/);
      maxLength(path.name, 200);
      required(path.toolType);
      for (const field of [path.code, path.brand, path.category, path.batteryPlatform]) {
        maxLength(field, 100);
      }
      maxLength(path.serialNumber, 100);
      validate(path.warrantyMonths, ({ value }) => {
        const months = value();
        return months === null ||
          (Number.isInteger(months) && months >= 0 && months <= MAX_WARRANTY_MONTHS)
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

  protected readonly toolTypes = computed(() =>
    toolTypeOptions(this.#language.current(), this.tool()?.toolType ?? ''),
  );
  protected readonly isScannerOpen = signal(false);
  protected readonly lookup = signal<'idle' | 'loading' | 'failed'>('idle');
  protected readonly error = signal<unknown>(undefined);

  constructor() {
    // Values the app knows are shown in the current language, also after a language switch.
    effect(() => {
      this.#language.current();
      untracked(() => this.#model.update((tool) => this.#withNames(tool)));
    });
  }

  ngOnInit(): void {
    const tool = this.tool();
    if (!tool) return;
    this.#model.set(
      this.#withNames({
        code: tool.code ?? '',
        name: tool.name,
        brand: tool.brand,
        toolType: tool.toolType,
        category: tool.category,
        batteryPlatform: tool.batteryPlatform ?? '',
        serialNumber: tool.serialNumber ?? '',
        purchaseDate: tool.purchaseDate ?? '',
        warrantyMonths: tool.warrantyMonths,
      }),
    );
  }

  protected async lookUp(code: string): Promise<void> {
    this.isScannerOpen.set(false);
    this.#model.update((tool) => ({ ...tool, code }));
    this.lookup.set('loading');
    try {
      const product = await this.#inventory.lookupBarcode(code);
      this.#model.update((tool) => this.#withNames({ ...tool, ...product }));
      this.lookup.set('idle');
    } catch (error) {
      console.error('Failed to look up barcode:', error);
      this.lookup.set('failed');
    }
  }

  #withNames<T extends Record<'brand' | 'category' | 'batteryPlatform', string>>(tool: T): T {
    const language = this.#language.current();
    return {
      ...tool,
      brand: nameOf(toStoredValue('brand', tool.brand), language),
      category: nameOf(toStoredValue('category', tool.category), language),
      batteryPlatform: nameOf(toStoredValue('platform', tool.batteryPlatform), language),
    };
  }

  async #save(): Promise<undefined> {
    const existing = this.tool();
    const values = this.#model();
    const tool: ToolInput = {
      name: values.name.trim(),
      code: values.code.trim() || null,
      brand: toStoredValue('brand', values.brand) || 'brand.generic',
      toolType: values.toolType,
      category: toStoredValue('category', values.category) || 'category.general',
      batteryPlatform: toStoredValue('platform', values.batteryPlatform) || null,
      serialNumber: values.serialNumber.trim() || null,
      purchaseDate: values.purchaseDate || null,
      warrantyMonths: values.warrantyMonths,
      // The form doesn't show these, but saving replaces the whole tool.
      image: existing?.image ?? null,
      description: existing?.description ?? null,
      manualUrl: existing?.manualUrl ?? null,
      compatibleAccessories: existing?.compatibleAccessories ?? [],
    };
    this.error.set(undefined);
    try {
      if (existing) {
        await this.#inventory.updateTool(existing.id, tool);
        await this.#router.navigate(['/inventory/tools', existing.id]);
      } else {
        await this.#inventory.addTool(tool);
        await this.#router.navigate(['/inventory']);
      }
    } catch (error) {
      this.error.set(error);
    }
  }
}
