# loomtest

Benchmark comparing **Spring MVC (JDBC blocking)**, **Virtual Threads (Java 21 / Project Loom)** and **Spring WebFlux (R2DBC reactive)** under high concurrency.

> Can Virtual Threads really replace reactive programming? I ran the test myself to find out.

---

## Context

Java 21 introduced Virtual Threads via Project Loom, promising to bring blocking code (like JDBC) to the same scalability level as reactive frameworks like Spring WebFlux. Instead of taking this claim at face value, I built a benchmark to test it concretely.

---

## Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 |
| Database | AWS Aurora PostgreSQL Serverless v2 (0.5–2 ACUs) |
| Load testing | k6 |
| Machine | Dell Latitude 3420 — Intel i3-1115G4 (4 cores), 7.5 GiB RAM, Arch Linux |

---

## How it works

A single Spring Boot project exposes two endpoints:

- `GET /mvc` — Spring MVC + JDBC (blocking), toggled with/without virtual threads via `spring.threads.virtual.enabled`
- `GET /reactive` — Spring WebFlux + R2DBC (fully reactive)

Each endpoint queries 100 rows from an Aurora PostgreSQL table with a `pg_sleep(0.1)` clause — simulating 100ms of real I/O latency on the database side.

```sql
SELECT id, author, framework FROM loom WHERE pg_sleep(0.1) IS NOT NULL
```

### Three configurations tested

| Config | Description |
|---|---|
| JDBC blocking | Spring MVC + JDBC, virtual threads disabled, Hikari pool max=50 |
| Virtual Threads | Spring MVC + JDBC, `spring.threads.virtual.enabled=true`, Hikari pool max=50 |
| WebFlux R2DBC | Spring WebFlux + R2DBC, virtual threads enabled, default R2DBC pool |

---

## Load test scenario (k6)

```js
stages: [
  { duration: '10s', target: 100 },   // ramp up to 100 users
  { duration: '20s', target: 500 },   // ramp up to 500 users
  { duration: '20s', target: 1000 },  // ramp up to 1000 users
  { duration: '10s', target: 0 },     // ramp down
]
```

Each configuration was run **3 times** and results were averaged.

---

## Results

### Average across 3 runs

| Metric | JDBC blocking | Virtual Threads | WebFlux R2DBC |
|---|---|---|---|
| Throughput | 5.5 req/s | 15.1 req/s | **90.8 req/s** |
| Error rate | 34.8% | 76.4% | **0%** |
| Avg response time | 41.3s | 30.6s | **5.3s** |
| Requests completed | ~494 | ~1,354 | **~5,940** |

### JDBC Blocking — k6 runs

![JDBC Test 1](src/main/resources/images/jdbc-test1.png)
![JDBC Test 2](src/main/resources/images/jdbc-test2.png)
![JDBC Test 3](src/main/resources/images/jdbc-test3.png)

### Virtual Threads — k6 runs

![Virtual Thread 1](src/main/resources/images/jdbc-virtual-thread-1.png)
![Virtual Thread 2](src/main/resources/images/jdbc-virtual-thread-2.png)
![Virtual Thread 3](src/main/resources/images/jdbc-virtual-thread-3.png)

### WebFlux R2DBC — k6 runs

![WebFlux 1](src/main/resources/images/webflux-1.png)
![WebFlux 2](src/main/resources/images/webflux-2.png)
![WebFlux 3](src/main/resources/images/webflux-3.png)

### Key observations

**JDBC blocking** saturates quickly. Tomcat (max 200 threads) fills up fast — each thread is blocked for at least 100ms waiting for the DB. The remaining requests queue up and time out.

**Virtual Threads** process 3x more requests than plain JDBC and respond 30% faster — but the error rate is worse (76% vs 35%). The reason: virtual threads accept far more incoming requests, but HikariCP still has only 50 connections. More requests accepted = more requests waiting for a DB connection = more timeouts. Virtual Threads move the bottleneck from Tomcat to HikariCP.

**WebFlux R2DBC** handles everything without errors. During the 100ms `pg_sleep`, no thread is occupied — the reactive scheduler uses that time to process other requests. R2DBC connections are non-blocking so the pool is never the bottleneck.

---

## Conclusion

Virtual Threads reduce the gap between blocking and reactive code, but they don't eliminate it. Under high concurrency with real I/O latency:

- Virtual Threads still depend on a blocking connection pool (HikariCP) — increasing `maximum-pool-size` would improve results, but at the cost of more DB connections
- WebFlux + R2DBC handles the load natively without configuration tuning, because I/O never blocks a thread

Virtual Threads are a real step forward for applications that don't need the full reactive stack. But for I/O-bound, high-concurrency applications, WebFlux + R2DBC with Spring Boot 4 remains superior — based on this test.

I've been developing reactively for a while on my project Sehydi, and this test is very very interesting.

---

## Run it yourself

### Prerequisites
- Java 21
- Maven
- PostgreSQL (local or remote)
- k6

### Setup

```bash
git clone https://github.com/massiresogore/loomtest.git
cd loomtest
```

Update `src/main/resources/application.yml` with your DB credentials.

Create the table:

```sql
CREATE TABLE loom (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    author VARCHAR(255) NOT NULL,
    framework VARCHAR(255) NOT NULL
);

INSERT INTO loom (author, framework)
SELECT 'author_' || i, 'framework_' || i
FROM generate_series(1, 100) AS i;
```

### Run JDBC blocking test

In `application.yml`, set `spring.threads.virtual.enabled=false` and uncomment the datasource/hikari config.
In `test.js`, use `/mvc` endpoint.

```bash
mvn spring-boot:run
k6 run test.js
```

### Run Virtual Threads test

Set `spring.threads.virtual.enabled=true`, keep JDBC config.

```bash
mvn spring-boot:run
k6 run test.js
```

### Run WebFlux R2DBC test

Comment out the datasource block, uncomment r2dbc config.
In `test.js`, use `/reactive` endpoint.

```bash
mvn spring-boot:run
k6 run test.js
```

---

## Results may vary

Your results will depend on your machine, network latency to the DB, and DB instance size. Feel free to share your numbers — it would be interesting to compare across different setups.

---

## Author

**Massiré Sogore** — [LinkedIn](https://www.linkedin.com/in/massiresogore) · [GitHub](https://github.com/massiresogore)