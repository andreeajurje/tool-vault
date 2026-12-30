// Serves the production build on one address, with the same paths as the development server.
import { createReadStream } from 'node:fs';
import { stat } from 'node:fs/promises';
import { createServer, request as sendRequest } from 'node:http';
import { extname, join, normalize, sep } from 'node:path';
import { fileURLToPath } from 'node:url';
import { GATEWAY_URL } from './gateway.mjs';

const PORT = 4300;
const DIST = fileURLToPath(new URL('../dist/', import.meta.url));
const TYPES = {
  '.css': 'text/css',
  '.html': 'text/html',
  '.js': 'text/javascript',
  '.json': 'application/json',
  '.svg': 'image/svg+xml',
};

const isFile = async (path) => {
  try {
    return (await stat(path)).isFile();
  } catch {
    return false;
  }
};

if (!(await isFile(join(DIST, 'shell/browser/index.html')))) {
  console.error('No production build found. Run "npm run build" first.');
  process.exit(1);
}

function forwardToGateway(request, response) {
  const forwarded = sendRequest(
    new URL(request.url, GATEWAY_URL),
    { method: request.method, headers: request.headers },
    (answer) => {
      response.writeHead(answer.statusCode, answer.headers);
      answer.pipe(response);
    },
  );
  forwarded.on('error', () => {
    if (!response.headersSent) response.writeHead(502);
    response.end();
  });
  request.pipe(forwarded);
}

createServer(async (request, response) => {
  const { pathname } = new URL(request.url, 'http://localhost');
  if (pathname.startsWith('/api/')) {
    forwardToGateway(request, response);
    return;
  }
  const remote = /^\/mfe\/([a-z]+)\/(.*)$/.exec(pathname);
  const root = join(DIST, remote ? remote[1] : 'shell', 'browser');
  let file = normalize(join(root, remote ? remote[2] : pathname));
  if (!file.startsWith(root + sep) || !(await isFile(file))) {
    // Addresses without a file extension are pages, which the shell handles.
    if (remote || extname(pathname)) {
      response.writeHead(404).end();
      return;
    }
    file = join(root, 'index.html');
  }
  response.writeHead(200, { 'Content-Type': TYPES[extname(file)] ?? 'application/octet-stream' });
  createReadStream(file).pipe(response);
}).listen(PORT, 'localhost', () => console.log(`Production build: http://localhost:${PORT}`));
