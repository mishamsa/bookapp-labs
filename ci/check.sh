#!/usr/bin/env bash
source ci/lib.sh
start java -jar web/target/web-1.0.0.jar
{
  check 200 GET '/api/books?q=java&sort=year,desc'
  json  201 POST /api/books '{"title":"Лісова пісня","author":"Леся Українка","year":1911}'
  json  201 POST /api/comments '{"bookId":8,"userId":3,"text":"Чудова драма!"}'
  check 200 GET /api/books/8
  check 204 DELETE /api/books/8
  check 404 GET /api/books/8
  check 409 DELETE /api/books/1/comments/1
} | tee out/requests.txt
python3 ci/screenshots.py
