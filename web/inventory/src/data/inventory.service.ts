import { effect, Injectable, signal, type WritableSignal } from '@angular/core';
import type { Accessory, Tool, ToolDetails } from '../types';
import { SAMPLE_ACCESSORIES } from './sample-accessories';
import { SAMPLE_NEW_ARRIVALS, SAMPLE_WARRANTY_ALERTS } from './sample-dashboard';
import { SAMPLE_TOOL_DETAILS } from './sample-tool-details';
import { SAMPLE_TOOLS } from './sample-tools';

/**
 * The only source of inventory data. It uses sample data and sessionStorage until the REST API
 * replaces them. Changes are asynchronous so that callers won't have to change then.
 */
@Injectable()
export class InventoryService {
  readonly #tools = sessionSignal<Tool[]>('inventory_tools', SAMPLE_TOOLS);
  readonly #accessories = sessionSignal<Accessory[]>('inventory_accessories', SAMPLE_ACCESSORIES);

  readonly tools = this.#tools.asReadonly();
  readonly accessories = this.#accessories.asReadonly();
  readonly warrantyAlerts = signal(SAMPLE_WARRANTY_ALERTS).asReadonly();
  readonly newArrivals = signal(SAMPLE_NEW_ARRIVALS).asReadonly();

  /** Only the sample tools have details, not the tools the user adds. */
  toolDetails(toolId: string): ToolDetails | undefined {
    return SAMPLE_TOOLS.some((tool) => tool.id === toolId) ? SAMPLE_TOOL_DETAILS : undefined;
  }

  async addTool(tool: Omit<Tool, 'id'>): Promise<void> {
    this.#tools.update((tools) => [{ ...tool, id: `t_${Date.now()}` }, ...tools]);
  }

  async addAccessory(accessory: Omit<Accessory, 'id'>): Promise<void> {
    this.#accessories.update((items) => [{ ...accessory, id: `a_${Date.now()}` }, ...items]);
  }

  /** Changes the stock by a positive or negative amount. Stock never goes below zero. */
  async adjustStock(accessoryId: string, change: number): Promise<void> {
    this.#accessories.update((items) =>
      items.map((item) =>
        item.id === accessoryId ? { ...item, stock: Math.max(0, item.stock + change) } : item,
      ),
    );
  }

  /** Simulated lookup: every barcode gives the same product until a real one exists. */
  async lookupBarcode(
    _barcode: string,
  ): Promise<Pick<Tool, 'brand' | 'name' | 'category' | 'batteryPlatform'>> {
    await new Promise((resolve) => setTimeout(resolve, 800));
    return {
      brand: 'DeWalt',
      name: '20V MAX XR Brushless Impact Driver',
      category: 'category.powerTools',
      batteryPlatform: '20V MAX',
    };
  }
}

/** A signal whose value survives a page reload. Must be called in an injection context. */
function sessionSignal<T>(key: string, initialValue: T): WritableSignal<T> {
  const value = signal(initialValue);
  try {
    const stored = sessionStorage.getItem(key);
    if (stored !== null) value.set(JSON.parse(stored) as T);
  } catch (error) {
    console.error(`Failed to read ${key} from sessionStorage:`, error);
  }
  effect(() => {
    try {
      sessionStorage.setItem(key, JSON.stringify(value()));
    } catch (error) {
      console.error(`Failed to write ${key} to sessionStorage:`, error);
    }
  });
  return value;
}
