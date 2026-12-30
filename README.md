# Tool Vault

Job management for an electrician: tools, stock, quotes, projects and repairs. The web app is in
Romanian and English.

## Run the web app

Requires Node.js 24.15 or newer, and the backend, see [Run the backend](#run-the-backend).

```bash
cd web
npm install
npm start
```

Open http://localhost:4200 and log in with the email and password you chose for the backend. The one
command starts the shell and every micro frontend, and forwards `/api` to the gateway on
http://localhost:8080. If you changed `GATEWAY_PORT`, set the environment variable `GATEWAY_URL` to the
new address before `npm start` or `npm run preview`.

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

## Run the backend

Requires Docker Desktop. Run these in `infra/`:

1. Create your settings file:

   ```bash
   cp .env.example .env
   ```

2. Create the hash of the password you want to log in with. The first run also builds the containers'
   images, which takes a few minutes:

   ```bash
   docker compose run --rm --no-deps gateway hash-password
   ```

3. Create the other secrets:

   ```bash
   docker compose run --rm --no-deps gateway generate-secrets
   ```

4. In `.env`, fill in `USER_EMAIL` and replace the empty lines with the output of steps 2 and 3. Keep
   the single quotes around the hash.
5. Start everything and wait until it is healthy:

   ```bash
   docker compose up --build --detach --wait
   ```

Open http://localhost:8080/api/docs to read and try the API. Log in there with `POST /api/auth/login`,
and the browser keeps the session cookie for the other requests.

| Command | What it does |
|---|---|
| `docker compose logs gateway inventory` | Shows the logs. If a service doesn't start, a wrong value in `.env` is reported here |
| `docker compose down` | Stops everything and keeps the data |
| `docker compose down --volumes` | Stops everything and **deletes the data**. Needed to change a database password |

To run the backend tests, start Docker Desktop and have Java 17. In `services/`, run
`.\mvnw.cmd verify` on Windows, or `sh mvnw verify` on Linux and macOS.

## How the web app fits together

- The shell loads each micro frontend at runtime with Native Federation, the first time its section
  is opened. `web/shell/public/micro-frontends.json` says where each one is. If one can't be loaded,
  the shell shows a message in its place and the rest keeps working.
- Micro frontends expose their routes and never import from each other or from the shell. Lint
  checks this. Code they all need is in `web/shared`.
- The shell owns the login. It asks the gateway who is logged in before it loads a micro frontend, and
  sends the user to the login page when any request says that the session has ended.
- Micro frontends call the REST API with Angular's `HttpClient`. In the inventory, only
  `web/inventory/src/data/inventory.service.ts` does that.
- The warranty and maintenance rules are in `web/inventory/src/tool-dates.ts`. A warranty that ends on a
  day the month doesn't have ends on its last day: 31 January plus one month is 28 or 29 February.
- A tool with a drop-off date in the future is only planned for maintenance and stays available until
  the user confirms that it was dropped off.
- Still sample data: the news on the main page, the history and current assignment of the first ten
  tools, and the product found by the barcode scanner.

## How the backend fits together

- Only the gateway can be reached from outside the containers. PostgreSQL is also available on this
  computer, on port 5432, for development.
- Login sets a cookie with a token that lasts one hour. The gateway checks it and forwards the token,
  and each service checks it again. Logging out deletes the cookie, but the token itself stays valid
  until it expires.
- Requests that change data need an `Origin` header from `ALLOWED_ORIGINS`. Browsers send it
  themselves; other clients, such as curl, must add it.
- After 5 failed logins from one address within a minute, more are refused until the minute is over.
- Every error looks like this. The web app turns the codes into text:

  ```json
  { "code": "validation.failed", "fields": [{ "field": "name", "code": "required" }] }
  ```

- Each service has its own database and changes it with Flyway, in `src/main/resources/db/migration`.
  The inventory starts with sample tools and accessories.

| Module in `services/` | What it does |
|---|---|
| `shared` | Token verification, the error format and API docs settings |
| `gateway` | Login, and forwarding `/api/inventory` to the inventory service |
| `inventory` | Tools, maintenance, accessories and stock |

## Languages

- The header switches between Romanian and English, and the browser remembers the choice.
- Texts are in `src/i18n/ro.json` and `src/i18n/en.json` of the shell and of each micro frontend. A
  test fails if a text exists in only one language.
- Texts for error codes are under `errors`: common codes in `web/shared/src/i18n`, and the codes of one
  feature in the files of the part that uses it.
- A text with a number has plural forms: `one`, `few` and `other` in Romanian (1 unealtă, 2 unelte,
  20 de unelte), `one` and `other` in English. Use `LanguageService.plural` to pick the form.

## Folder structure

```
web/                  Angular web app, split into micro frontends
  shell/              Page frame, login, language switch and loading of micro frontends
  inventory/          Tools, maintenance and accessories
  shared/             Code used by the shell and the micro frontends
  quotes/             Quotes and projects (planned)
  interventions/      Clients and repairs (planned)
services/             Backend microservices
  shared/             Code used by the gateway and the services
  gateway/            Login and secured REST API. Live notifications are planned
  inventory/          Tools, stock and maintenance
  catalogue/          Operations, prices, required tools and materials (planned)
  quoting/            Quotes, projects and later additions (planned)
  interventions/      Clients, repairs and service sheets (planned)
  notifications/      Maintenance, warranty and stock alerts (planned)
functions/            FaaS jobs (planned)
infra/                Docker Compose and PostgreSQL. nginx, Redis, RabbitMQ and Kafka are planned
docs/                 Implementation plan, C4 and UML diagrams, tutorial (planned)
```
