import { Component, computed, DOCUMENT, inject, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts } from '@tool-vault/shared';
import { LanguageSwitch } from './language-switch';
import { Session } from './session';

@Component({
  selector: 'app-root',
  imports: [LanguageSwitch, RouterLink, RouterLinkActive, RouterOutlet, TranslocoDirective],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  readonly #router = inject(Router);
  readonly #document = inject(DOCUMENT);
  protected readonly session = inject(Session);
  protected readonly errorTexts = inject(ErrorTexts);

  /** True until the first page is shown. */
  protected readonly isStarting = computed(() => !this.#router.lastSuccessfulNavigation());
  protected readonly logOutError = signal<unknown>(undefined);

  protected async logOut(): Promise<void> {
    this.logOutError.set(undefined);
    try {
      await this.session.logOut();
      // Loads the page again, so no data of the user stays in memory.
      this.#document.location.assign('/login');
    } catch (error) {
      this.logOutError.set(error);
    }
  }
}
