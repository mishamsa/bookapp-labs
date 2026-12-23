#!/usr/bin/env bash
source ci/lib.sh
start mvn -B -ntp -pl web exec:java
{
  check 200 GET '/api/books?q=java'
  check 200 GET '/api/books?page=1&size=5&sort=year,desc'
  check 200 GET /api/books/1
  json  201 POST /api/books/1/comments '{"author":"Олена","text":"Чудове видання!"}'
  check 200 GET /api/books/1/comments
  check 204 DELETE /api/books/1/comments/2
  check 409 DELETE /api/books/1/comments/1
  check 400 GET '/api/books?size=abc'
  check 404 GET /api/books/999
} | tee out/requests.txt
python3 ci/screenshots.py
