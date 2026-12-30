import { HttpErrorResponse, type HttpInterceptorFn, HttpResponse } from '@angular/common/http';
import { delay, mergeMap, of, throwError } from 'rxjs';
import type { Accessory, Maintenance, Tool } from '../src/types';
import { ACCESSORIES, createAccessory, createTool, TOOLS } from './fixtures';

/** Stands in for the inventory service behind the gateway, with the same paths and error codes. */
export class FakeApi {
  tools = structuredClone(TOOLS);
  accessories = structuredClone(ACCESSORIES);
  /** Every request that changes data, such as `PUT tools/1`. */
  readonly changes: { request: string; body: unknown }[] = [];
  /** Makes requests fail with this status and code. */
  failure: { status: number; code?: string } | undefined;

  readonly interceptor: HttpInterceptorFn = (request) => {
    const path = request.url.replace('/api/inventory/', '');
    if (request.method !== 'GET') {
      this.changes.push({ request: `${request.method} ${path}`, body: request.body });
    }
    // The answer comes later, like a real one.
    return of(null).pipe(
      delay(1),
      mergeMap(() => {
        try {
          if (this.failure) throw this.failure;
          const body = structuredClone(this.#answer(request.method, path.split('/'), request.body));
          return of(new HttpResponse({ status: 200, body }));
        } catch (failure) {
          const { status, code } = failure as { status: number; code?: string };
          const error = code ? { code, fields: [] } : null;
          return throwError(() => new HttpErrorResponse({ status, error }));
        }
      }),
    );
  };

  #answer(method: string, [list, id, action]: string[], body: unknown): unknown {
    if (method === 'GET') return list === 'tools' ? this.tools : this.accessories;
    if (method === 'POST' && !id) {
      const created = { ...(body as object), id: 'new' };
      if (list === 'tools') this.tools.unshift(createTool(created));
      else this.accessories.unshift(createAccessory(created));
      return list === 'tools' ? this.tools[0] : this.accessories[0];
    }
    if (list === 'accessories') return this.#adjustStock(id, (body as { change: number }).change);
    const tool = this.#find(this.tools, id, 'tool.notFound');
    if (action === 'maintenance') tool.maintenance = body as Maintenance;
    else Object.assign(tool, body as Partial<Tool>);
    return tool;
  }

  #adjustStock(id: string, change: number): Accessory {
    const accessory = this.#find(this.accessories, id, 'accessory.notFound');
    if (accessory.stock + change < 0) throw { status: 409, code: 'stock.insufficient' };
    accessory.stock += change;
    return accessory;
  }

  #find<T extends { id: string }>(items: T[], id: string, code: string): T {
    const item = items.find((candidate) => candidate.id === id);
    if (!item) throw { status: 404, code };
    return item;
  }
}
