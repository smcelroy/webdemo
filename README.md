# webdemo: Spring Boot + Spring Batch + React + OAuth 2.0

A small refresher project. One Spring Boot app (Java 21, Gradle) with:

| Piece | Where | Try it |
|---|---|---|
| Spring Batch job: `persons.csv` -> uppercase last name -> `PERSON` table in H2 | `batch/PersonImportJobConfig.java`, `controller/BatchController.java` | `POST /api/batch/import-people`, then `GET /api/people` |
| OAuth 2.0 protected endpoint (JWT resource server, needs scope `demo.read`) | `configuration/SecurityConfig.java`, `controller/SecureController.java` | `GET /api/secure/hello` with `Authorization: Bearer <token>` |
| Token issuer for local use (embedded Spring Authorization Server) | `application.properties` (client `demo-client` / `demo-secret`) | `POST /oauth2/token` |
| React + Vite UI, tab **Batch + OAuth demo** | `frontend/src/DemoTab.jsx` | http://localhost:5173 |

Paths above are under `src/main/java/com/example/webdemo/`. Everything outside `/api/secure/**` stays public, so the
Near Miss game below keeps working.

## Run it

**Backend.** In IntelliJ, open the folder as a Gradle project and run `WebdemoApplication` (or `./gradlew bootRun`,
`gradlew.bat bootRun` on Windows). It listens on http://localhost:8080.
Note: the Gradle build also runs `npm install` + `npm run build` for the frontend, so Node must be on your PATH.
To skip that: `./gradlew bootRun -x buildFrontend -x npmInstall`.

**Frontend (dev).** `cd frontend && npm install && npm run dev`, open http://localhost:5173, pick the
**Batch + OAuth demo** tab. Vite forwards `/api` and `/oauth2` to port 8080.

**Tests.** `./gradlew test -x buildFrontend -x npmInstall` runs `DemoFlowTests`, which exercise the batch job,
the 401 without a token, and the full token -> secured call flow.

## Spring Batch, by curl

```bash
curl -X POST http://localhost:8080/api/batch/import-people
# {"jobExecutionId":1,"status":"COMPLETED","peopleInDb":12}
curl http://localhost:8080/api/people
```

The job has two steps: `clearPeople` (a tasklet that empties the table so re-runs don't duplicate) and
`importPeople` (reader -> processor -> writer, 5 items per chunk). Each run gets a timestamp job parameter,
because Spring Batch won't re-run a completed job instance with identical parameters.
`spring.batch.job.enabled=false` stops Boot from running it at startup. The BATCH_* metadata tables live in
the same H2 file DB (`./data/nearmiss`); look at them with any H2 client, e.g. `SELECT * FROM BATCH_JOB_EXECUTION`.

## OAuth 2.0, by curl

```bash
# 1. Get an access token (client credentials grant)
curl -u demo-client:demo-secret -d grant_type=client_credentials -d scope=demo.read \
     http://localhost:8080/oauth2/token
# -> {"access_token":"eyJ...","scope":"demo.read","token_type":"Bearer","expires_in":299}

# 2. Call the protected endpoint
curl -H "Authorization: Bearer eyJ..." http://localhost:8080/api/secure/hello   # 200
curl http://localhost:8080/api/secure/hello                                     # 401
```

How it fits together: the app plays two OAuth roles. As the **authorization server** it signs JWTs with an RSA
key pair generated at startup (so tokens stop working after a restart). As the **resource server** it checks
each bearer token's signature against that key, its expiry, and that `scope` contains `demo.read`
(Spring maps it to the authority `SCOPE_demo.read`).

Demo shortcuts, not for production:
- The client secret is in plain text and the React page sends it from the browser. A real SPA uses the
  Authorization Code + PKCE flow, so the user logs in and no secret lives in the browser.
- In real life the token issuer is separate (Keycloak, Okta, Auth0, Entra ID). To switch, delete the
  `spring.security.oauth2.authorizationserver.*` properties and the first filter chain in `SecurityConfig`, drop
  the authorization-server dependency, and set
  `spring.security.oauth2.resourceserver.jwt.issuer-uri=<your issuer>`. The resource server side doesn't change.

## Other leftovers in this folder

`pom.xml` (an old Maven build for Near Miss), `src/main/resources/{package.json,webpack.config.js,src,public}`
(an earlier webpack React template), `src/main/src/` and `configuration/BatchConfig.java` (a commented-out
batch sketch, now implemented as `batch/PersonImportJobConfig.java`) are not used by the Gradle build.

---

# Near Miss

Vocabulary retrieval game: clues in labeled categories, you type the word.
Spring Boot 3 (Java 17) + H2 file database on the back, React 18 + Vite on the front.

## Run in development (two processes)
1. Open `pom.xml` in IntelliJ as a project and run `NearMissApplication` (serves the API on http://localhost:8080).
2. In a terminal: `cd frontend && npm install && npm run dev`, then open http://localhost:5173.
   Vite proxies `/api` to Spring Boot.

## Run as one app
`cd frontend && npm install && npm run build` writes the UI into `src/main/resources/static`.
Then run `NearMissApplication` and open http://localhost:8080.

## Where things are
- `src/main/resources/words.json`: the word list. Each entry has:
  `word`, `tier` (1 = highest utility), `acceptedStem` (any answer starting with it counts, so word forms pass),
  `clues` (an object keyed by category: purpose, mechanism, participants, characteristic, cause, analogy,
  limits, magnitude, opposite, notThis, collocates, sentenceFrame, register, emotion, decomposition;
  a category left out shows as "not relevant"), and `nearMisses` (fair wrong answers: any answer starting with
  `answerStartsWith` gets the `explanation` instead of a plain "not it").
- `ProgressService`: the scheduling rules (boxes 0-3, gaps 3/8/16/30 cards, a miss returns in 3).
- `ApiController`: `GET /api/words`, `GET /api/progress`, `POST /api/grade {word, level}`, `POST /api/reset`.
- Progress is stored in `./data/nearmiss` (H2 file), single user, no login.
