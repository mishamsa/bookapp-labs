"""Дії користувача у браузері та скріншоти сторінок і листів."""
MAILPIT = "http://localhost:8025"


def add_book(page, base, title, author, year):
    page.goto(base + "/books/add")
    page.fill("#title", title)
    page.fill("#author", author)
    page.fill("#year", year)


def run(browser, base, out):
    def shot(page, name, **options):
        page.screenshot(path=out / f"{name}.png", **options)

    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    mail = browser.new_page(viewport={"width": 1280, "height": 820}, locale="uk-UA")
    for name, book in {
        "mail-old": ("Лісова пісня", "Леся Українка", "1911"),
        "mail-new": ("Effective Java, 3rd edition", "Joshua Bloch", "2018"),
    }.items():
        add_book(page, base, *book)
        if name == "mail-old":
            shot(page, "form", full_page=True)
        page.click("text=Зберегти")
        page.wait_for_url("**/books?sort=*")
        mail.goto(MAILPIT + "/view/latest")
        mail.wait_for_timeout(4000)  # лист і логотип завантажуються окремими запитами
        shot(mail, name)
    shot(page, "books", full_page=True)
