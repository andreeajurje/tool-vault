import type { NativeFederationResult } from '@angular-architects/native-federation';
import { provideBrowserGlobalErrorListeners } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import { provideRouter, TitleStrategy, withComponentInputBinding } from '@angular/router';
import { provideI18n } from '@tool-vault/shared';
import { App } from './app/app';
import { FEDERATION } from './app/micro-frontends';
import { routes } from './app/routes';
import { TranslatedTitleStrategy } from './app/translated-title-strategy';
import { TranslationLoader } from './app/translation-loader';

export const bootstrap = (federation: NativeFederationResult) =>
  bootstrapApplication(App, {
    providers: [
      provideBrowserGlobalErrorListeners(),
      provideRouter(routes, withComponentInputBinding()),
      provideI18n(TranslationLoader),
      { provide: FEDERATION, useValue: federation },
      { provide: TitleStrategy, useExisting: TranslatedTitleStrategy },
    ],
  });
