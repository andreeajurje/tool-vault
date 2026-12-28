import { TestBed } from '@angular/core/testing';
import { InventoryService } from './inventory.service';

describe('InventoryService', () => {
  const create = () => {
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({ providers: [InventoryService] });
    return TestBed.inject(InventoryService);
  };
  const stockOf = (service: InventoryService, id: string) =>
    service.accessories().find((item) => item.id === id)?.stock;

  beforeEach(() => sessionStorage.clear());

  it('changes the stock of one accessory only', async () => {
    const service = create();
    await service.adjustStock('a1', -1);
    await service.adjustStock('a1', 10);
    expect(stockOf(service, 'a1')).toBe(23);
    expect(stockOf(service, 'a2')).toBe(3);
  });

  it('never lets the stock go below zero', async () => {
    const service = create();
    await service.adjustStock('a5', -5);
    expect(stockOf(service, 'a5')).toBe(0);
  });

  it('puts new items first and keeps every change after a reload', async () => {
    const service = create();
    await service.adjustStock('a1', 1);
    await service.addTool({ name: 'Tester', brand: '', code: '', category: '', batteryPlatform: '' });
    TestBed.tick();

    const reloaded = create();
    expect(stockOf(reloaded, 'a1')).toBe(15);
    expect(reloaded.tools()[0].name).toBe('Tester');
    expect(reloaded.toolDetails(reloaded.tools()[0].id)).toBeUndefined();
  });

  it('uses the sample data when the stored data is damaged', () => {
    vi.spyOn(console, 'error').mockImplementation(() => {});
    sessionStorage.setItem('inventory_tools', '{');
    expect(create().tools()).toHaveLength(10);
    vi.restoreAllMocks();
  });
});
