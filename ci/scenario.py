"""Дії користувача у браузері та скріншоти сторінок."""


def run(browser, base, out):
    def shot(page, name):
        page.screenshot(path=out / f"{name}.png", full_page=True)

    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    page.goto(base + "/books/add")
    page.fill("#title", "")
    page.fill("#author", "Леся Українка")
    page.fill("#year", "тисяча")
    page.click("text=Зберегти")
    shot(page, "form-error")
    page.fill("#title", "Лісова пісня")
    page.fill("#year", "1911")
    shot(page, "form")
    page.click("text=Зберегти")
    page.wait_for_url("**/books?sort=*")
    shot(page, "books")
    page.goto(base + "/books?q=щось")
    shot(page, "empty")

    english = browser.new_page(viewport={"width": 1000, "height": 300}, locale="en-US")
    english.goto(base + "/books")
    shot(english, "books-en")
    english.goto(base + "/books/add")
    shot(english, "form-en")
