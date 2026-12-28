import { fromPackageJson, mappingsFromWorkspace } from '@angular-architects/native-federation/config';

/**
 * Federation settings that the shell and every micro frontend have in common. Shared packages are
 * loaded once, so all of them use the same Angular, router and Transloco instances.
 */
export const common = {
  shared: fromPackageJson().patch(['@angular/*'], { includeSecondaries: { keepAll: true } }),
  sharedMappings: mappingsFromWorkspace({ singleton: true }).filter(['@tool-vault/shared']).get(),
  skip: ['rxjs/ajax', 'rxjs/fetch', 'rxjs/testing', 'rxjs/webSocket'],
  features: { denseChunking: true, denseExternals: true },
};
