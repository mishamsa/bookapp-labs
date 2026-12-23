#!/usr/bin/env bash
source ci/lib.sh
start java -jar web/target/web-1.0.0.jar
A=(-u admin:admin123)
now=$(date -u +%Y-%m-%dT%H:%M:%SZ)
{
  json  201 POST /api/comments '{"bookId":3,"text":"Свіжий коментар"}' "${A[@]}"
  check 204 DELETE "/api/books/3/comments/4?createdAt=$now" "${A[@]}"
  check 400 DELETE "/api/books/0/comments/1?createdAt=$now" "${A[@]}"
  check 400 DELETE /api/books/1/comments/1 "${A[@]}"
  check 400 DELETE '/api/books/1/comments/1?createdAt=2024-01-01T00:00:00Z' "${A[@]}"
  echo '# старий коментар із підробленим часом'
  check 400 DELETE "/api/books/1/comments/1?createdAt=$now" "${A[@]}"
  check 404 GET /api/books/999 "${A[@]}"
  json  400 POST /api/comments '{"bookId":3,"text":"Це спам"}' "${A[@]}"
} | tee out/requests.txt
python3 ci/screenshots.py
