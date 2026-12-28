import { withNativeFederation } from '@angular-architects/native-federation/config';
import { common } from '../federation.shared.mjs';

export default withNativeFederation({
  ...common,
  name: 'inventory',
  exposes: { './routes': './inventory/src/routes.ts' },
});
