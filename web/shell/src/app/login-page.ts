import { Component, inject, input, signal } from '@angular/core';
import { form, FormField, FormRoot, pattern, required } from '@angular/forms/signals';
import { Router } from '@angular/router';
import { TranslocoDirective } from '@jsverse/transloco';
import { ErrorTexts } from '@tool-vault/shared';
import { Session } from './session';

@Component({
  selector: 'app-login-page',
  imports: [FormField, FormRoot, TranslocoDirective],
  templateUrl: './login-page.html',
  styleUrl: './login-page.css',
})
export class LoginPage {
  readonly #session = inject(Session);
  readonly #router = inject(Router);
  protected readonly errorTexts = inject(ErrorTexts);

  /** Query parameters. */
  readonly returnUrl = input<string>();
  readonly expired = input<string>();

  protected readonly error = signal<unknown>(undefined);

  readonly #model = signal({ email: '', password: '' });
  protected readonly form = form(
    this.#model,
    (path) => {
      required(path.email);
      pattern(path.email, /\S/);
      required(path.password);
    },
    {
      submission: {
        action: () => this.#logIn(),
        onInvalid: (field) => field().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  async #logIn(): Promise<undefined> {
    this.error.set(undefined);
    const { email, password } = this.#model();
    try {
      await this.#session.logIn(email.trim(), password);
      await this.#router.navigateByUrl(this.returnUrl() ?? '/');
    } catch (error) {
      this.error.set(error);
    }
  }
}
