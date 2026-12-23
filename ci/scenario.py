"""Реєстрація, підтвердження пошти, робота під USER і ADMIN."""
MAILPIT = "http://localhost:8025"


def login(page, base, username, password):
    page.goto(base + "/login")
    page.fill("input[name=username]", username)
    page.fill("input[name=password]", password)
    page.click("#submit")


def run(browser, base, out):
    def shot(page, name, **options):
        page.screenshot(path=out / f"{name}.png", **options)

    def new_page():
        return browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")

    page = new_page()
    page.goto(base + "/books")
    shot(page, "login", full_page=True)
    page.goto(base + "/register")
    page.fill("input[name=username]", "reader")
    page.fill("input[name=email]", "reader@example.com")
    page.fill("input[name=password]", "secret-123")
    shot(page, "register", full_page=True)
    page.click("#submit")
    page.wait_for_url("**/login?check")

    mail = browser.new_page(viewport={"width": 1280, "height": 640}, locale="uk-UA")
    mail.goto(MAILPIT + "/view/latest")
    mail.wait_for_timeout(2500)
    shot(mail, "mail")
    mail.goto(MAILPIT + "/view/latest.html")
    page.goto(mail.get_attribute("a", "href"))
    shot(page, "confirmed", full_page=True)

    login(page, base, "reader", "secret-123")
    page.goto(base + "/books/1")
    page.fill("textarea[name=text]", "Коментар звичайного користувача.")
    page.click("text=Додати відгук")
    page.wait_for_load_state()
    shot(page, "user", full_page=True)
    page.goto(base + "/books/add")
    shot(page, "forbidden", full_page=True)
    page.click("text=Вийти")
    page.wait_for_url("**/login?logout")

    login(page, base, "admin", "wrong-password")
    login(page, base, "admin", "admin123")
    page.goto(base + "/books/1")
    shot(page, "admin", full_page=True)
