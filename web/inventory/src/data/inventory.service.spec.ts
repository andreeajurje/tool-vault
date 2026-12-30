import { HttpErrorResponse, provideHttpClient, withInterceptors } from '@angular/common/http';
import { TestBed } from '@angular/core/testing';
import { FakeApi } from '../../testing/fake-api';
import { createTool, SAMPLE_TOOL_ID } from '../../testing/fixtures';
import { InventoryService } from './inventory.service';

describe('InventoryService', () => {
  let api: FakeApi;
  let service: InventoryService;

  const stockOf = (id: string) =>
    service.accessories.items().find((item) => item.id === id)?.stock;

  beforeEach(async () => {
    api = new FakeApi();
    TestBed.configureTestingModule({
      providers: [InventoryService, provideHttpClient(withInterceptors([api.interceptor]))],
    });
    service = TestBed.inject(InventoryService);
    await Promise.all([service.tools.load(), service.accessories.load()]);
  });

  it('changes the stock of one accessory only', async () => {
    await service.adjustStock('a1', -1);
    await service.adjustStock('a1', 10);
    expect(stockOf('a1')).toBe(23);
    expect(stockOf('a2')).toBe(3);
  });

  it('refuses to take more than there is, and still accepts later changes', async () => {
    const results = await Promise.allSettled([
      service.adjustStock('a5', -2),
      service.adjustStock('a5', -1),
      service.adjustStock('a5', 4),
    ]);
    expect(results.map((result) => result.status)).toEqual(['fulfilled', 'rejected', 'fulfilled']);
    expect(stockOf('a5')).toBe(4);
  });

  it('puts new tools first and replaces changed ones in place', async () => {
    await service.addTool(createTool({ name: 'Tester' }));
    expect(service.tools.items()[0].name).toBe('Tester');
    await service.updateTool('HR2470', createTool({ id: 'HR2470', name: 'Changed' }));
    expect(service.tools.items().at(-1)?.name).toBe('Changed');
    expect(service.tools.items()).toHaveLength(11);
  });

  it('does not undo a change with an older list', async () => {
    const loading = service.accessories.load();
    await service.adjustStock('a1', 1);
    await loading;
    expect(stockOf('a1')).toBe(15);
  });

  it('keeps the old items when loading again fails, and recovers', async () => {
    api.failure = { status: 503, code: 'service.unavailable' };
    await service.tools.load();
    expect(service.tools.error()).toBeInstanceOf(HttpErrorResponse);
    expect(service.tools.items()).toHaveLength(10);

    api.failure = undefined;
    await service.tools.load();
    expect(service.tools.error()).toBeUndefined();
  });

  it('has a sample history only for the sample tools', () => {
    expect(service.toolActivity(SAMPLE_TOOL_ID)).toBeDefined();
    expect(service.toolActivity('new')).toBeUndefined();
  });
});
