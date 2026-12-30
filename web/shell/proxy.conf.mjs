import { GATEWAY_URL } from '../tools/gateway.mjs';

export default {
  '/api': { target: GATEWAY_URL },
  '/mfe/inventory': {
    target: 'http://localhost:4201',
    pathRewrite: { '^/mfe/inventory': '' },
  },
};
