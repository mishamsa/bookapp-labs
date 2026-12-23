#!/usr/bin/env bash
source ci/lib.sh
start java -jar web/target/web-1.0.0.jar
{
  check 200 GET '/api/books?q=java'
  check 404 GET /api/books/999
} | tee out/requests.txt
python3 ci/screenshots.py
