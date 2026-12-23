#!/usr/bin/env bash
# Запускає застосунок, перевіряє ендпоїнти й робить скріншоти в out/
set -euo pipefail
mvn -B -ntp -pl web jetty:run > out/app.log 2>&1 &
trap 'kill %1 2>/dev/null || true' EXIT
B=localhost:8080
for _ in $(seq 60); do curl -sf $B/api/books >/dev/null && break; sleep 2; done

check() { # очікуваний код, опис, далі аргументи curl
  local want=$1 title=$2; shift 2
  local got; got=$(curl -s -o /tmp/body -w '%{http_code}' "$@")
  echo "\$ $title"; echo "HTTP $got $(head -c 400 /tmp/body)"
  [ "$got" = "$want" ] || { echo "expected $want"; exit 1; }
}
{
  check 200 'GET /api/books?q=java' "$B/api/books?q=java"
  check 200 'GET /api/books?page=1&size=5&sort=year,desc' "$B/api/books?page=1&size=5&sort=year,desc"
  check 303 'POST /comments bookId=1 author=Олена' $B/comments -d bookId=1 --data-urlencode author=Олена --data-urlencode 'text=Чудове видання!'
  check 303 'POST /comments/delete bookId=1 commentId=2 (новий відгук)' $B/comments/delete -d bookId=1 -d commentId=2
  check 409 'POST /comments/delete bookId=1 commentId=1 (старий відгук)' $B/comments/delete -d bookId=1 -d commentId=1
  check 400 'GET /books?size=abc' "$B/books?size=abc"
  check 404 'GET /books/999' $B/books/999
} | tee out/requests.txt
curl -sf $B/comments -d bookId=1 --data-urlencode author=Іван --data-urlencode 'text=Раджу всім <b>читачам</b>.'
python3 ci/screenshots.py pages
# Справжній збій БД: видаляємо таблицю через друге підключення (AUTO_SERVER)
java -cp "$(find ~/.m2 -name 'h2-2.2.224.jar')" org.h2.tools.Shell -url 'jdbc:h2:file:./data/books;AUTO_SERVER=TRUE' -user sa -password '' -sql 'DROP TABLE comments'
check 500 'GET /books/1 (таблицю comments видалено)' $B/books/1 | tee -a out/requests.txt
python3 ci/screenshots.py terminal
