# Scalability and Traffic Management

## Overview

This project demonstrates two backend scalability concepts:

1.  **Round-Robin Load Balancing:** Distributes incoming requests
    alternately across two backend servers.
2.  **Token Bucket Rate Limiting:** Limits the number of requests a
    client can make based on an available token balance.

A Node.js proxy server receives client requests, applies rate limiting,
and forwards allowed requests to one of the backend servers.

## Configuration

  Service          Port
  -------------- ------
  Backend 1        4001
  Backend 2        4002
  Proxy server     3000

## How to Run

Open three separate terminal windows from the `Backend-Training`
repository.

### 1. Start Backend 1

``` bash
cd scalability-traffic-management
PORT=4001 node backend.js
```

### 2. Start Backend 2

``` bash
cd scalability-traffic-management
PORT=4002 node backend.js
```

### 3. Start the Proxy Server

``` bash
cd scalability-traffic-management
node proxy.js
```

The proxy listens on `http://localhost:3000` and forwards allowed
requests to the two backend servers.

## Feature 1: Round-Robin Load Balancing

The proxy distributes requests alternately between the two backend servers. The first request goes to Backend 1 (`4001`), the second to Backend 2 (`4002`) and the pattern repeats.

### Test

Run this command from another terminal:

``` bash
for i in $(seq 1 5); do
  echo "Request $i:"
  curl -s http://localhost:3000/
  echo
done
```

### Expected Behaviour

    Request Backend
  --------- --------------------
          1 Backend 1 (`4001`)
          2 Backend 2 (`4002`)
          3 Backend 1 (`4001`)
          4 Backend 2 (`4002`)
          5 Backend 1 (`4001`)

Each successful response includes the backend port, making it possible to verify the distribution.

## Feature 2: Token Bucket Rate Limiting

The proxy applies a token bucket rate limiter to incoming client requests.

Configuration:

-   Bucket capacity: 5 tokens
-   Initial token count: 5
-   Refill rate: 1 token per second
-   Each allowed request consumes 1 token
-   A request is rejected when fewer than 1 token is available

When the client has no available token, the proxy returns HTTP `429 Too Many Requests`. Rejected requests are not forwarded to a backend.

### Test

Allow the bucket to refill before starting the test:

``` bash
sleep 6
```

Send six requests:

``` bash
for i in $(seq 1 6); do
  echo "Request $i:"
  curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" http://localhost:3000/
done
```

### Expected Behaviour

-   Requests 1--5: HTTP `200`
-   Request 6: HTTP `429`

### Test Token Refill

After the burst test, wait one second and send another request:

``` bash
sleep 1
curl -i http://localhost:3000/
```

Expected result: HTTP `200` once a token has refilled.

## Notes

-   Keep both backend servers and the proxy running while testing.
-   The token bucket is stored in memory. Restarting the proxy resets the in-memory bucket state.
-   The rate limiter identifies clients using the client address observed by the proxy.
