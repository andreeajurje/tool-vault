import { HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { TranslocoService } from '@jsverse/transloco';

/** The code of a failed request: the one the backend sent, or one that says why there is none. */
export function errorCodeOf(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) return 'internal.error';
  if (error.status === 0) return 'network.unavailable';
  const code = (error.error as { code?: unknown } | null)?.code;
  if (typeof code === 'string') return code;
  // Without a code, the answer came from a proxy that couldn't reach the gateway.
  return error.status >= 500 ? 'service.unavailable' : 'internal.error';
}

/** Turns errors into text. Call it inside `*transloco`, so it runs again when the language changes. */
@Injectable({ providedIn: 'root' })
export class ErrorTexts {
  readonly #transloco = inject(TranslocoService);

  /**
   * @param prefix where the caller keeps the texts of its own codes, such as `inventory.errors`.
   *     Codes that any service can return are in the shared translation files.
   */
  of(error: unknown, prefix: string): string {
    const code = errorCodeOf(error);
    const texts = this.#transloco.getTranslation(this.#transloco.activeLang()) as Record<string, string>;
    return (
      texts[`${prefix}.${code}`] ??
      texts[`shared.errors.${code}`] ??
      texts['shared.errors.internal.error'] ??
      ''
    );
  }
}
