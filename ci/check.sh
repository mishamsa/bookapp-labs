#!/usr/bin/env bash
source ci/lib.sh
start java -jar web/target/web-1.0.0.jar
{
  check 200 GET '/api/books?q=java'
  check 200 GET /api/books
  check 303 POST /comments -d bookId=1 --data-urlencode author=Олена --data-urlencode 'text=Чудове видання!'
  check 200 GET /api/books/1
  check 409 POST /comments/delete -d bookId=1 -d commentId=1
  check 404 GET /api/books/999
} | tee out/requests.txt
python3 ci/screenshots.py books=/books book=/books/1
