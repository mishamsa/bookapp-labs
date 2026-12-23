"""Знімає сторінки застосунку та справжній вивід терміналу."""
import html
import re
import sys
from pathlib import Path
from playwright.sync_api import sync_playwright

OUT = Path("out")
BASE = "http://localhost:8080"


def read(name):
    return re.sub(r"\x1b\[[0-9;]*m", "", (OUT / name).read_text(encoding="utf-8")).splitlines()


def terminal(page, name, lines):
    page.set_content(
        "<body style='margin:0;background:#1e1e1e'><pre style='margin:0;padding:16px;color:#ddd;"
        "font:14px/1.45 monospace;white-space:pre-wrap;overflow-wrap:anywhere'>"
        + html.escape("\n".join(lines)) + "</pre></body>")
    page.screenshot(path=OUT / name, full_page=True)


with sync_playwright() as p:
    browser = p.chromium.launch(channel="chrome")
    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    if sys.argv[1] == "pages":
        for name, path in {"books": "/books?sort=title", "search": "/books?q=іван", "book": "/books/1"}.items():
            page.goto(BASE + path)
            page.screenshot(path=OUT / f"{name}.png", full_page=True)
    else:
        terminal(page, "requests.png", read("requests.txt"))
        log = [l for l in read("app.log") if re.match(r"\d\d:\d\d:\d\d\.\d+ (INFO|WARN|ERROR)", l)
               or re.match(r"(Caused by|sumdu\.edu\.ua\.persistence\.\w+Exception)", l)]
        terminal(page, "log.png", log)
        tests = [l for l in read("tests.log") if re.search(r"Tests run|Running|Reactor Summary|SUCCESS|FAIL", l)]
        terminal(page, "tests.png", ["$ mvn install"] + tests)
    browser.close()
