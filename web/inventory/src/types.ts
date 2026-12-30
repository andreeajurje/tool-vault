import type { LocalizedText } from '@tool-vault/shared';

// Tools and accessories have the shape of the REST API. `null` means the value isn't known.

/** Brand, category and battery platform can be codes from known-values.ts or the user's own text. */
export interface Tool {
  id: string;
  brand: string;
  name: string;
  code: string | null;
  category: string;
  /** A code such as `rotaryHammer`, see tool-types.ts. */
  toolType: string;
  batteryPlatform: string | null;
  image: string | null;
  description: string | null;
  manualUrl: string | null;
  serialNumber: string | null;
  /** An ISO date such as 2026-09-12, like every other date. */
  purchaseDate: string | null;
  warrantyMonths: number | null;
  compatibleAccessories: { name: string; code: string | null }[];
  maintenance: Maintenance;
}

export interface Maintenance {
  status: 'available' | 'inMaintenance';
  /** An available tool has one if service is planned. */
  dropOffDate: string | null;
  pickUpDate: string | null;
}

/** What the user can edit. Maintenance has its own actions. */
export type ToolInput = Omit<Tool, 'id' | 'maintenance'>;

export interface Accessory {
  id: string;
  brand: string | null;
  name: string;
  code: string | null;
  category: string;
  stock: number;
  /** At or below this stock it is time to reorder. 0 means never. */
  minStock: number;
  compatibleWith: string | null;
  /** In RON. */
  price: number | null;
  description: string | null;
  image: string | null;
}

export type AccessoryInput = Pick<Accessory, 'name' | 'category' | 'stock' | 'compatibleWith'>;

export interface ToolActivity {
  assignedTeam: LocalizedText;
  currentJobSite: LocalizedText;
  lastUsedHoursAgo: number;
  history: {
    id: string;
    date: string;
    title: LocalizedText;
    subtitle: LocalizedText;
    type: 'checkout' | 'service' | 'warranty' | 'purchase';
  }[];
}

export interface NewArrival {
  id: string;
  title: LocalizedText;
  image: string;
}

export const isLowStock = ({ stock, minStock }: Accessory) => minStock > 0 && stock <= minStock;
