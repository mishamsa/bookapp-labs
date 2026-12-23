"""Знімає справжній вивід терміналу і, за потреби, сторінки: name=/path."""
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


def terminal_shots(page):
    terminal(page, "requests.png", read("requests.txt"))
    # Записи самого застосунку: класи з пакетів sumdu.edu.ua
    log = [l for l in read("app.log") if re.match(r"\S+ +(INFO|WARN|ERROR) +app ", l)]
    terminal(page, "log.png", log)
    tests = [l for l in read("tests.log") if re.search(r"Tests run:.* in |SUCCESS|FAIL", l) and " app " not in l]
    terminal(page, "tests.png", ["$ mvn install"] + tests)


if __name__ == "__main__":
    sys.path.insert(0, "ci")
    with sync_playwright() as p:
        browser = p.chromium.launch(channel="chrome")
        import scenario
        scenario.run(browser, BASE, OUT)
        terminal_shots(browser.new_page(viewport={"width": 1000, "height": 300}))
        if hasattr(scenario, "logs"):
            page = browser.new_page(viewport={"width": 1000, "height": 300})
            for name, lines in scenario.logs(read("app.log")).items():
                terminal(page, f"{name}.png", lines)
        browser.close()
