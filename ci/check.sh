#!/usr/bin/env bash
source ci/lib.sh
start java -jar web/target/web-1.0.0.jar
{
  check 200 GET '/books?q=java'
  check 200 GET /books/1
  json  201 POST /books '{"title":"Лісова пісня","author":"Леся Українка","year":1912}'
  json  200 PUT /books/8 '{"title":"Лісова пісня","author":"Леся Українка","year":1911}'
  json  201 POST /comments '{"bookId":8,"author":"Олена","text":"Чудова драма!"}'
  check 200 GET /books/8
  check 204 DELETE /books/8/comments/2
  check 204 DELETE /books/8
  check 404 GET /books/8
  check 409 DELETE /books/1/comments/1
  json  400 POST /books '{"title":"","author":"A","year":2000}'
  check 405 DELETE /books
} | tee out/requests.txt
python3 ci/screenshots.py
