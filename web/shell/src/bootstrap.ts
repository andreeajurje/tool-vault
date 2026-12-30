import type { NativeFederationResult } from '@angular-architects/native-federation';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideBrowserGlobalErrorListeners } from '@angular/core';
import { bootstrapApplication } from '@angular/platform-browser';
import {
  provideRouter,
  TitleStrategy,
  withComponentInputBinding,
  withInMemoryScrolling,
} from '@angular/router';
import { provideI18n } from '@tool-vault/shared';
import { App } from './app/app';
import { FEDERATION } from './app/micro-frontends';
import { routes } from './app/routes';
import { sessionInterceptor } from './app/session';
import { TranslatedTitleStrategy } from './app/translated-title-strategy';
import { TranslationLoader } from './app/translation-loader';

export const bootstrap = (federation: NativeFederationResult) =>
  bootstrapApplication(App, {
    providers: [
      provideBrowserGlobalErrorListeners(),
      // Micro frontends use this client too.
      provideHttpClient(withInterceptors([sessionInterceptor])),
      provideRouter(
        routes,
        withComponentInputBinding(),
        // New pages start at the top, and going back returns to the same place.
        withInMemoryScrolling({ scrollPositionRestoration: 'enabled' }),
      ),
      provideI18n(TranslationLoader),
      { provide: FEDERATION, useValue: federation },
      { provide: TitleStrategy, useExisting: TranslatedTitleStrategy },
    ],
  });
