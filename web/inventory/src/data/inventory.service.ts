import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { todayOf } from '../dates';
import type {
  Accessory,
  AccessoryInput,
  Maintenance,
  Tool,
  ToolActivity,
  ToolInput,
} from '../types';
import { Collection } from './collection';
import { SAMPLE_NEW_ARRIVALS } from './sample-dashboard';
import { SAMPLE_TOOL_ACTIVITY } from './sample-tool-activity';

const API = '/api/inventory';

/** Ids of the tools that the inventory service creates as sample data start with this. */
const SAMPLE_TOOL_ID = '00000000-0000-4000-8100-';

/**
 * The only source of inventory data. Changes fail with the error of the request, for the caller to
 * show.
 */
@Injectable()
export class InventoryService {
  readonly #http = inject(HttpClient);
  readonly #today = signal(todayOf(new Date()));
  #lastStockChange: Promise<unknown> = Promise.resolve();

  readonly tools = new Collection(() => firstValueFrom(this.#http.get<Tool[]>(`${API}/tools`)));
  readonly accessories = new Collection(() =>
    firstValueFrom(this.#http.get<Accessory[]>(`${API}/accessories`)),
  );
  readonly newArrivals = signal(SAMPLE_NEW_ARRIVALS).asReadonly();
  readonly today = this.#today.asReadonly();

  /** Every page calls this when it opens, so it shows changes made on other devices. */
  refresh(): void {
    this.#today.set(todayOf(new Date()));
    void this.tools.load();
    void this.accessories.load();
  }

  /** Sample data until the history comes from events. Tools the user adds have none. */
  toolActivity(toolId: string): ToolActivity | undefined {
    return toolId.startsWith(SAMPLE_TOOL_ID) ? SAMPLE_TOOL_ACTIVITY : undefined;
  }

  async addTool(tool: ToolInput): Promise<void> {
    this.tools.put(await firstValueFrom(this.#http.post<Tool>(`${API}/tools`, tool)));
  }

  async updateTool(id: string, tool: ToolInput): Promise<void> {
    this.tools.put(await firstValueFrom(this.#http.put<Tool>(`${API}/tools/${id}`, tool)));
  }

  /** Plans maintenance, sends a tool to maintenance or brings it back. */
  async setMaintenance(id: string, maintenance: Maintenance): Promise<void> {
    const change = this.#http.put<Tool>(`${API}/tools/${id}/maintenance`, maintenance);
    this.tools.put(await firstValueFrom(change));
  }

  async addAccessory(accessory: AccessoryInput): Promise<void> {
    const creation = this.#http.post<Accessory>(`${API}/accessories`, accessory);
    this.accessories.put(await firstValueFrom(creation));
  }

  /**
   * Changes the stock by a positive or negative amount. Fails if there isn't enough. Changes are
   * sent one after the other, so after quick clicks the last answer has the final stock.
   */
  adjustStock(accessoryId: string, change: number): Promise<void> {
    const adjustment = this.#http.post<Accessory>(
      `${API}/accessories/${accessoryId}/stock-adjustments`,
      { change },
    );
    const result = this.#lastStockChange.then(async () =>
      this.accessories.put(await firstValueFrom(adjustment)),
    );
    this.#lastStockChange = result.catch(() => {});
    return result;
  }

  /** Simulated lookup: every barcode gives the same product until a real one exists. */
  async lookupBarcode(
    _barcode: string,
  ): Promise<Record<'brand' | 'name' | 'category' | 'toolType' | 'batteryPlatform', string>> {
    await new Promise((resolve) => setTimeout(resolve, 800));
    return {
      brand: 'DeWalt',
      name: '20V MAX XR Brushless Impact Driver',
      category: 'category.powerTools',
      toolType: 'impactDriver',
      batteryPlatform: '20V MAX',
    };
  }
}
