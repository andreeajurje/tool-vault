import type { LocalizedText } from '@tool-vault/shared';

/** Brand, category and battery platform can be codes from known-values.ts or the user's own text. */
export interface Tool {
  id: string;
  brand: string;
  name: string;
  code: string;
  category: string;
  batteryPlatform: string;
  image?: string;
  description?: string;
  warrantyMonths?: number;
  manualUrl?: string;
  compatibleAccessories?: { id: string; name: string; code: string }[];
}

export interface Accessory {
  id: string;
  brand?: string;
  name: string;
  code?: string;
  category: string;
  stock: number;
  minStock?: number;
  compatibleWith: string;
  /** In RON. */
  price?: number;
  description?: string;
  image?: string;
}

export interface ToolDetails {
  purchaseDate: string;
  serialNumber: string;
  assignedTeam: LocalizedText;
  currentJobSite: LocalizedText;
  lastUsedHoursAgo: number;
  status: 'inUse';
  history: {
    id: string;
    date: string;
    title: LocalizedText;
    subtitle: LocalizedText;
    type: 'checkout' | 'service' | 'warranty' | 'purchase';
  }[];
}

export interface WarrantyAlert {
  id: string;
  toolName: string;
  daysLeft: number;
}

export interface NewArrival {
  id: string;
  title: LocalizedText;
  image: string;
}

export const isLowStock = ({ stock, minStock = 0 }: Accessory) => minStock > 0 && stock <= minStock;
