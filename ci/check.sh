#!/usr/bin/env bash
source ci/lib.sh
# Mailpit приймає листи замість Gmail і показує їх у вебінтерфейсі
docker run -d --rm -p 1025:1025 -p 8025:8025 axllent/mailpit >/dev/null
export MAIL_HOST=localhost MAIL_PORT=1025 MAIL_AUTH=false MAIL_STARTTLS=false MAIL_TO=reader@example.com
start java -jar web/target/web-1.0.0.jar
{
  check 200 GET '/api/books?q=java'
} | tee out/requests.txt
python3 ci/screenshots.py
[ "$(grep -c 'Email sent' out/app.log)" = 2 ]
