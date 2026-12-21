#!/bin/bash

PROXY_URL="http://localhost:3000"

echo "================================"
echo " Round-Robin Load Balancing Test"
echo "================================"

for i in $(seq 1 5); do
  echo "Request $i:"
  curl -s "$PROXY_URL/"
  echo
done

echo
echo "================================"
echo " Token Bucket Rate Limiting Test"
echo "================================"

echo "Waiting 6 seconds for bucket refill..."
sleep 6

for i in $(seq 1 6); do
  echo "Request $i:"
  curl -s -o /dev/null -w "HTTP Status: %{http_code}\n" "$PROXY_URL/"
done

echo
echo "================================"
echo " Token Refill Test"
echo "================================"

sleep 1
curl -i "$PROXY_URL/"
