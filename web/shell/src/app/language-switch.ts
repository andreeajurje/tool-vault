import { Component, inject } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';
import { LanguageService, LANGUAGES } from '@tool-vault/shared';

// Each language is named in that language, so people find theirs whatever the current one is.
const NAMES = { ro: 'Română', en: 'English' };

@Component({
  selector: 'app-language-switch',
  imports: [TranslocoDirective],
  template: `
    <div *transloco="let t" class="switch" role="group" [attr.aria-label]="t('language')">
      @for (code of languages; track code) {
        <button
          type="button"
          [lang]="code"
          [title]="names[code]"
          [attr.aria-label]="names[code]"
          [attr.aria-pressed]="language.current() === code"
          (click)="language.use(code)"
        >
          {{ code.toUpperCase() }}
        </button>
      }
    </div>
  `,
  styles: `
    :host {
      margin-left: auto;
    }

    .switch {
      display: flex;
      padding: 3px;
      border-radius: 8px;
      background: #e2e8f0;
    }

    button {
      min-width: 40px;
      min-height: 34px;
      border: 0;
      border-radius: 6px;
      background: none;
      color: #475569;
      font-size: 13px;
      font-weight: 600;
    }

    button[aria-pressed='true'] {
      background: #fff;
      box-shadow: 0 1px 2px rgb(0 0 0 / 10%);
      color: #1e293b;
    }
  `,
})
export class LanguageSwitch {
  protected readonly language = inject(LanguageService);
  protected readonly languages = LANGUAGES;
  protected readonly names = NAMES;
}
