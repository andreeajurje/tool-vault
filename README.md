# Tool Vault

Job management for an electrician: tools, stock, quotes, projects and repairs. The web app is in
Romanian and English.

## Run it

Requires Node.js 24.15 or newer.

```bash
cd web
npm install
npm start
```

Open http://localhost:4200. The one command starts the shell and every micro frontend.

Run these in `web/`:

| Command | What it does |
|---|---|
| `npm start` | Starts the whole web app with live reload |
| `npm run start:shell` | Starts only the shell, on port 4200 |
| `npm run start:inventory` | Starts only the inventory micro frontend, on port 4201 |
| `npm run lint` | Checks the code style, accessibility rules and forbidden imports |
| `npm test` | Runs all tests once |
| `npm run build` | Builds the shell and every micro frontend into `web/dist` |
| `npm run build:shell`, `npm run build:inventory` | Builds only one of them |
| `npm run preview` | Serves the production build on http://localhost:4300. Build first, because `npm start` replaces it |

## How the web app fits together

- The shell loads each micro frontend at runtime with Native Federation, the first time its section
  is opened. `web/shell/public/micro-frontends.json` says where each one is. If one can't be loaded,
  the shell shows a message in its place and the rest keeps working.
- Micro frontends expose their routes and never import from each other or from the shell. Lint
  checks this. Code they all need is in `web/shared`.
- Inventory data is sample data kept in `sessionStorage`, behind
  `web/inventory/src/data/inventory.service.ts`. The REST API will replace it.

## Languages

- The header switches between Romanian and English, and the browser remembers the choice.
- Texts are in `src/i18n/ro.json` and `src/i18n/en.json` of the shell and of each micro frontend. A
  test fails if a text exists in only one language.
- A text with a number has plural forms: `one`, `few` and `other` in Romanian (1 unealtă, 2 unelte,
  20 de unelte), `one` and `other` in English. Use `LanguageService.plural` to pick the form.

## Folder structure

```
web/                  Angular web app, split into micro frontends
  shell/              Page frame, language switch and loading of micro frontends
  inventory/          Tools and accessories
  shared/             Code used by the shell and the micro frontends
  quotes/             Quotes and projects (planned)
  interventions/      Clients and repairs (planned)
services/             Backend microservices (planned)
  gateway/            Secured REST API and live notifications
  catalogue/          Operations, prices, required tools and materials
  quoting/            Quotes, projects and later additions
  inventory/          Tools, stock, maintenance and warranty
  interventions/      Clients, repairs and service sheets
  notifications/      Maintenance, warranty and stock alerts
functions/            FaaS jobs (planned)
infra/                Docker Compose, nginx, Redis, RabbitMQ, Kafka (planned)
docs/                 Implementation plan, C4 and UML diagrams, tutorial (planned)
```
