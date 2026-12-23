#!/usr/bin/env bash
source ci/lib.sh
docker run -d --rm -p 1025:1025 -p 8025:8025 axllent/mailpit >/dev/null
export MAIL_HOST=localhost MAIL_PORT=1025 MAIL_AUTH=false MAIL_STARTTLS=false CONFIRM_EMAIL=true
start java -jar web/target/web-1.0.0.jar
{
  echo '# гість';  check 401 GET /api/books
  echo '# роль USER';  check 403 GET /api/books -u olena:olena123
  echo '# роль ADMIN'; check 200 GET '/api/books?q=java' -u admin:admin123
  json 201 POST /api/books '{"title":"Лісова пісня","author":"Леся Українка","year":1911}' -u admin:admin123
} | tee out/requests.txt
python3 ci/screenshots.py
