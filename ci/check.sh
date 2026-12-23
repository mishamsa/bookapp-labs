#!/usr/bin/env bash
source ci/lib.sh
export ADMIN_PASSWORD=ci-only-password PGPASSWORD=mpf_pass
start docker run --rm --name app --network host -e PORT=8080 -e ADMIN_PASSWORD \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/mpf_labs \
  -e SPRING_DATASOURCE_USERNAME=mpf_user -e SPRING_DATASOURCE_PASSWORD=mpf_pass mpf-labs-web
{
  check 200 GET /actuator/health
  check 401 GET /api/books
  check 200 GET '/api/books?q=java' -u "admin:$ADMIN_PASSWORD"
} | tee out/requests.txt
python3 ci/screenshots.py
Q="SELECT username, role, enabled FROM users; SELECT id, title, author FROM books ORDER BY id DESC LIMIT 3; SELECT c.id, u.username, b.title, c.text FROM comments c JOIN users u ON u.id = c.user_id JOIN books b ON b.id = c.book_id;"
{ echo '$ psql mpf_labs'; psql -h localhost -U mpf_user -d mpf_labs -c "$Q"; } | tee out/psql.txt
python3 - <<'P'
import sys
sys.path.insert(0, "ci")
from screenshots import read, terminal
from playwright.sync_api import sync_playwright
with sync_playwright() as p:
    page = p.chromium.launch(channel="chrome").new_page(viewport={"width": 1000, "height": 300})
    terminal(page, "psql.png", read("psql.txt"))
P
grep -q student out/psql.txt && grep -q 'Лісова пісня' out/psql.txt
docker stop app >/dev/null
