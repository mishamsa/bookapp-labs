"""Перевірка коментарів у браузері під адміністратором."""


def run(browser, base, out):
    def shot(name):
        page.screenshot(path=out / f"{name}.png", full_page=True)

    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    page.goto(base + "/login")
    page.fill("input[name=username]", "admin")
    page.fill("input[name=password]", "admin123")
    page.click("#submit")

    def comment(text):
        page.goto(base + "/books/2")
        page.fill("textarea[name=text]", text)
        page.click("text=Додати відгук")
        page.wait_for_load_state()

    comment("Виграй у казино!")
    shot("text-error")
    comment("Цей коментар буде видалено.")
    page.click("text=Видалити >> nth=-1")
    page.wait_for_load_state()
    shot("deleted")
    page.goto(base + "/books/1")
    page.click("text=Видалити >> nth=-1")
    page.wait_for_load_state()
    shot("too-old")
