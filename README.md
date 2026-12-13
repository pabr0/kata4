# Kata 4 · Fibonacci Web Service with Javalin

Software Engineering 2 · School of Computer Engineering (ULPGC)

Pablo Campos Rico

## Goal

A Java micro-project to practise **publishing a domain operation as a web service**: a small **Javalin** server exposes the Fibonacci series through an HTTP route and returns it as JSON with **Gson**. The Javalin code is an input adapter: it reads the request, calls the use case and writes the HTTP response. The model and the use case do not depend on Javalin or Gson, they only know the ports (`Input`, `Output`, `SeriesSerializer`).

## Structure

```text
kata4/
├── pom.xml                                        # Maven + Javalin, Gson and slf4j-simple
├── .gitignore
└── src/main/java/software/ulpgc/katas/
    ├── Main.java                                  # Starts Javalin, registers the route, maps errors to 400
    ├── architecture/
    │   ├── model/
    │   │   └── Series.java                        # Immutable series of numbers (record)
    │   ├── ports/
    │   │   ├── Input.java                         # Request parameters
    │   │   ├── Output.java                        # Result of the use case
    │   │   └── SeriesSerializer.java              # Series -> text
    │   └── domain/
    │       ├── UseCase.java                       # execute(Input) -> Output
    │       └── CalculateFibonacciSeriesUseCase.java
    └── infraestructure/
        └── adapters/
            ├── JavalinContextInput.java           # Input from the Javalin Context
            └── JsonSeriesSerializer.java          # Writes the series as JSON with Gson
```

- **Base package:** `software.ulpgc.katas`.
- **`Series`** (`record`): an `int[]` of values. `put(value)` returns a new series with the value added, so the record stays immutable.
- **`Input`** (`interface`): `get(key)` returns a `Parameter` with `asString()` and `asInteger()`.
    - **`JavalinContextInput`**: reads the query parameter from the Javalin `Context`. If the value is missing or is not a number, `asInteger()` throws `NumberFormatException`.
- **`Output`** (`interface`): `result()` returns the text of the response.
- **`SeriesSerializer`** (`interface`): `serialize(Series)`.
    - **`JsonSeriesSerializer`**: uses Gson.
- **`CalculateFibonacciSeriesUseCase`**: reads `n`, checks that it is between 0 and 46 (from 47 on the result does not fit in an `int`), builds the first `n` Fibonacci numbers and serializes them.
- **`Main`**: starts the server on port **8081**, registers `GET /fibonacci` and sets `Content-Type: application/json`. If the use case throws an `IllegalArgumentException` (`n` missing, not a number or out of range) it answers `400`. The HTTP code is decided here, in the adapter, so the domain does not know anything about HTTP.

## How to run

1. Open the project in IntelliJ with **JDK 27**.
2. Reload Maven so the dependencies are downloaded:
    - Javalin 7.2.4 (web server)
    - Gson 2.15.0 (JSON)
    - slf4j-simple 2.0.20 (logs of Javalin in the console)
3. Run `software.ulpgc.katas.Main`.

The server starts at `http://localhost:8081`:

```text
[main] INFO io.javalin.Javalin - Listening on http://localhost:8081/
```

## API

| Method | Route | Input | Success | Error |
|---|---|---|---|---|
| `GET` | `/fibonacci` | query parameter `n` (integer from 0 to 46) | `200` JSON with the first `n` numbers of the series | `400` if `n` is missing, is not a number or is out of range |

### Examples

Valid request:

```bash
curl -i "http://localhost:8081/fibonacci?n=5"
```
```text
HTTP/1.1 200 OK
Content-Type: application/json

{"values":[0,1,1,2,3]}
```

Invalid request:

```bash
curl -i "http://localhost:8081/fibonacci?n=abc"
```
```text
HTTP/1.1 400 Bad Request
Content-Type: application/json

{"error":"n must be an integer between 0 and 46"}
```

The same `400` is returned for `?n=-1`, `?n=47` or when `n` is missing.

> On Windows PowerShell use `curl.exe` instead of `curl`, or just open the URL in the browser.

## Verification

Manual tests with `curl` against the running server, checking the status code, the `Content-Type` and the JSON body:

| Request | Status | Body |
|---|---|---|
| `/fibonacci?n=5` | `200` | `{"values":[0,1,1,2,3]}` |
| `/fibonacci?n=0` | `200` | `{"values":[]}` |
| `/fibonacci?n=abc` | `400` | `{"error":"n must be an integer between 0 and 46"}` |
| `/fibonacci?n=-1` | `400` | same error |
| `/fibonacci?n=47` | `400` | same error |
| `/fibonacci` | `400` | same error |

## Repetitions

The kata was repeated several times keeping the same domain (Fibonacci), the same route and the same separation in ports and adapters. Small variation: <!-- TODO -->.

Commits:

| Commit | Description |
|---|---|
| `Project created and dependencies added` | Maven project setup |
| `model created` | `Series` |
| `ports created` | `Input`, `Output` and `SeriesSerializer` |
| `domain created` | `UseCase` and `CalculateFibonacciSeriesUseCase` |
| `add dependencies` | Javalin, Gson and slf4j-simple |
| `adapters and Main created` | `JavalinContextInput`, `JsonSeriesSerializer` and `Main` |
| `Merge branch 'develop'` | `develop` → `master` |
| `docs: add README` | Documentation |

## Video

▶ [Watch the video](https://youtu.be/F7WqnDOTlpU)
