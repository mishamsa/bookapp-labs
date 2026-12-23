"""Дії користувача у браузері та скріншоти."""
import re


def run(browser, base, out):
    def shot(page, name, **options):
        page.screenshot(path=out / f"{name}.png", **options)

    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    page.goto(base + "/books")
    shot(page, "books", full_page=True)
    page.goto(base + "/books/1")
    page.select_option("select[name=userId]", label="olena")
    page.fill("textarea[name=text]", "Додано через форму, збережено через Hibernate.")
    page.click("text=Додати відгук")
    page.wait_for_load_state()
    shot(page, "book", full_page=True)
    page.click("text=olena >> nth=0")
    page.wait_for_url("**/users/*/comments")
    shot(page, "user", full_page=True)

    console = browser.new_page(viewport={"width": 1200, "height": 640}, locale="en-US")
    console.goto(base + "/h2-console")
    console.fill("input[name=url]", "jdbc:h2:file:./data/library;AUTO_SERVER=TRUE")
    console.fill("input[name=user]", "sa")
    console.click("input[type=submit]")
    console.wait_for_timeout(1500)
    query = console.frame(name="h2query")
    query.fill("textarea", 'SELECT "installed_rank", "version", "description", "success" FROM "flyway_schema_history";')
    query.click("input[value=Run]")
    console.wait_for_timeout(1000)
    shot(console, "h2-flyway")
    query.fill("textarea", "SELECT c.id, b.title, u.username, c.text FROM comments c JOIN books b ON b.id = c.book_id JOIN users u ON u.id = c.user_id;")
    query.click("input[value=Run]")
    console.wait_for_timeout(1000)
    shot(console, "h2-comments")


def logs(lines):
    flyway = [l for l in lines if re.search(r"DbMigrate|DbValidate|HikariPool.*Start completed", l)]
    start = max(i for i, l in enumerate(lines) if "insert" in l and i > 0 and lines[i - 1].startswith("Hibernate:"))
    return {"hibernate": flyway + ["..."] + [l for l in lines[start - 1:start + 45]]}
