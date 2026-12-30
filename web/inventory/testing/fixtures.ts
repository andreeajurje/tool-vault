import type { Accessory, Tool } from '../src/types';

export const createTool = (values: Partial<Tool> = {}): Tool => ({
  id: 'tool',
  brand: 'DeWalt',
  name: 'Hammer Drill',
  code: null,
  category: 'category.drills',
  toolType: 'hammerDrill',
  batteryPlatform: null,
  image: null,
  description: null,
  manualUrl: null,
  serialNumber: null,
  purchaseDate: null,
  warrantyMonths: null,
  compatibleAccessories: [],
  maintenance: { status: 'available', dropOffDate: null, pickUpDate: null },
  ...values,
});

export const createAccessory = (values: Partial<Accessory> = {}): Accessory => ({
  id: 'accessory',
  brand: null,
  name: 'Battery',
  code: null,
  category: 'category.batteries',
  stock: 0,
  minStock: 0,
  compatibleWith: null,
  price: null,
  description: null,
  image: null,
  ...values,
});

/** One of the sample tools of the inventory service, which have a sample history. */
export const SAMPLE_TOOL_ID = '00000000-0000-4000-8100-000000000001';

const tool = (code: string, name: string, brand: string, category: string, platform: string) =>
  createTool({ id: code, code, name, brand, category, batteryPlatform: platform });

export const TOOLS: Tool[] = [
  createTool({
    id: SAMPLE_TOOL_ID,
    code: 'DCD796B',
    batteryPlatform: '20V MAX',
    serialNumber: 'DW-1',
    purchaseDate: '2024-03-15',
    warrantyMonths: 36,
    description: 'Compact',
    compatibleAccessories: [{ name: '20V MAX Charger', code: 'DCB115' }],
  }),
  tool('DCF887B', '3-Speed Impact Driver', 'DeWalt', 'category.drills', '20V MAX'),
  tool('DCS570B', 'Circular Saw', 'DeWalt', 'category.saws', '20V MAX'),
  tool('DCG405B', 'Angle Grinder', 'DeWalt', 'category.grinders', '20V MAX'),
  tool('DCS356B', 'Multi-Tool', 'DeWalt', 'category.rotary', '20V MAX'),
  tool('XPH14Z', 'Hammer Drill', 'Makita', 'category.drills', '18V LXT'),
  tool('XDT16Z', '4-Speed Impact Driver', 'Makita', 'category.drills', '18V LXT'),
  tool('XSH06Z', 'Circular Saw', 'Makita', 'category.saws', '18V LXT'),
  tool('XAG04Z', 'Angle Grinder', 'Makita', 'category.grinders', '18V LXT'),
  tool('HR2470', 'Rotary Hammer', 'Makita', 'category.rotary', 'platform.corded'),
];

const accessory = (
  id: string,
  code: string,
  brand: string,
  category: string,
  stock: number,
  minStock: number,
  compatibleWith: string,
) => createAccessory({ id, code, name: code, brand, category, stock, minStock, compatibleWith });

export const ACCESSORIES: Accessory[] = [
  accessory('a1', 'DCB205', 'DeWalt', 'category.batteries', 14, 5, '20V MAX Tools'),
  accessory('a2', 'A-93681', 'Makita', 'category.blades', 3, 8, '7-1/4" Circular Saws'),
  accessory('a3', 'DWA2T30P', 'DeWalt', 'category.blades', 22, 10, '1/4" Hex Drivers'),
  accessory('a4', 'DC18RD', 'Makita', 'category.batteries', 6, 3, '18V LXT Batteries'),
  accessory('a5', 'DW4712', 'DeWalt', 'category.blades', 2, 5, '4-1/2" Angle Grinders'),
  accessory('a6', 'DWST17807', 'DeWalt', 'category.storage', 8, 4, 'TSTAK System'),
];
