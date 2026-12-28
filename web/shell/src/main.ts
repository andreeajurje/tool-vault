import { initFederation } from '@angular-architects/native-federation';

// Micro frontends are loaded when they are first opened, so the shell starts without them.
initFederation({}, { hostRemoteEntry: { url: './remoteEntry.json' } })
  .then(async (federation) => (await import('./bootstrap')).bootstrap(federation))
  .catch((error: unknown) => console.error('Failed to start the app:', error));
