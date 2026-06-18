# Basic Proxy Caching Server

A multi-threaded HTTP proxy caching server built from scratch in Java — no frameworks, no libraries, just raw sockets and logic.

---

## What it does

This proxy server sits between a client and the internet. Instead of the client connecting directly to a website, all requests go through this proxy. Responses are cached in memory so repeated requests are served instantly without hitting the network again.

```
Client → Proxy Server → Real Server (first request)
Client → Proxy Server → Cache      (subsequent requests)
```

---

## Features

- **HTTP Proxy** — forwards client requests to real servers and returns responses
- **In-memory caching** — stores responses in a HashMap so repeated requests skip the network
- **Cache expiry (TTL)** — cached responses expire after 10 minutes to prevent stale content
- **Thread pool** — handles 10 clients simultaneously using `ExecutorService`
- **Request logging** — writes every request with timestamp, thread name, and cache status to `proxy.log`

---

## Project Structure

```
src/
  HttpServer.java      — main server, request handling, proxy logic, cache
  CacheEntry.java      — stores response bytes + timestamp, handles expiry check
  ProxyLogger.java     — writes timestamped logs to proxy.log
```

---

## How to Run

**Requirements:** Java 21+

**1. Clone the repository**
```bash
git clone https://github.com/satyaki05/Basicproxycachingserver.git
cd Basicproxycachingserver
```

**2. Compile**
```bash
javac src/*.java -d out/
```

**3. Run**
```bash
java -cp out/ HttpServer
```

Server starts on port `8000`.

---

## How to Test

Open a second terminal and use curl with the `-x` flag to route requests through the proxy:

```bash
# First request — CACHE MISS, fetches from real server
curl -x http://localhost:8000 http://example.com

# Second request — CACHE HIT, served from memory
curl -x http://localhost:8000 http://example.com
```

**To test cache expiry**, wait 10 minutes (or temporarily change TTL to 10 seconds in `CacheEntry.java`) then make another request — you'll see `CACHE EXPIRED` in the logs.

---

## Sample Log Output

```
[2026-06-18 21:25:00] [pool-1-thread-1] CACHE MISS    http://example.com/
[2026-06-18 21:25:01] [pool-1-thread-1] CACHED        http://example.com/
[2026-06-18 21:25:04] [pool-1-thread-2] CACHE HIT     http://example.com/
[2026-06-18 21:25:26] [pool-1-thread-3] CACHE MISS    http://wikipedia.org/
[2026-06-18 21:25:27] [pool-1-thread-3] CACHED        http://wikipedia.org/
```

---

## What I Learned

- How HTTP works at the byte level — request lines, headers, response codes
- How `ServerSocket` and `Socket` work in Java for TCP communication
- How a proxy sits between client and server using two simultaneous socket connections
- How in-memory caching reduces network trips and speeds up repeated requests
- How `ExecutorService` and thread pools handle concurrent clients
- How `synchronized` blocks prevent race conditions when multiple threads share data
- How to write logs to a file using `FileWriter`

---

## Limitations

- HTTP only — HTTPS (`https://`) is not supported yet
- Cache is stored in RAM — restarting the server clears all cached responses
- No LRU eviction — cache grows until TTL expires entries

---

## Next Steps

- [ ] HTTPS support via `SSLSocket` and `CONNECT` method
- [ ] LRU eviction — limit cache size and remove least recently used entries
- [ ] Cache statistics — track hit rate, total requests, bytes saved

---

## Author

[satyaki05](https://github.com/satyaki05)
