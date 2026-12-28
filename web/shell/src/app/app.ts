import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageSwitch } from './language-switch';

@Component({
  selector: 'app-root',
  imports: [LanguageSwitch, RouterLink, RouterLinkActive, RouterOutlet, TranslocoDirective],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  readonly #router = inject(Router);

  /** True until the first page is shown. */
  protected readonly isStarting = computed(() => !this.#router.lastSuccessfulNavigation());
}
