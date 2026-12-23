"""Реєстрація, вхід, книга і коментар у контейнері з PostgreSQL."""
import os
import re


def run(browser, base, out):
    def shot(name):
        page.screenshot(path=out / f"{name}.png", full_page=True)

    def login(username, password):
        page.goto(base + "/login")
        page.fill("input[name=username]", username)
        page.fill("input[name=password]", password)
        page.click("#submit")
        page.wait_for_url("**/books")

    page = browser.new_page(viewport={"width": 1000, "height": 300}, locale="uk-UA")
    page.goto(base + "/register")
    page.fill("input[name=username]", "student")
    page.fill("input[name=email]", "student@example.com")
    page.fill("input[name=password]", "secret-123")
    page.click("#submit")
    page.wait_for_url("**/login?registered")
    shot("registered")
    login("student", "secret-123")
    shot("books")
    page.goto(base + "/books/1")
    page.fill("textarea[name=text]", "Коментар збережено в PostgreSQL.")
    page.click("text=Додати відгук")
    page.wait_for_load_state()
    shot("comment")
    page.goto(base + "/books/add")
    shot("forbidden")
    page.click("text=Вийти")
    page.wait_for_url("**/login?logout")
    login("admin", os.environ["ADMIN_PASSWORD"])
    page.goto(base + "/books/add")
    page.fill("#title", "Лісова пісня")
    page.fill("#author", "Леся Українка")
    page.fill("#year", "1911")
    page.click("text=Зберегти")
    page.wait_for_url("**/books?sort=*")
    shot("added")


def logs(lines):
    keep = r"Tomcat started|HikariPool.*(Start completed|Added)|Database:|DbMigrate|DbValidate|Started AppInit|Administrator created|JPA EntityManagerFactory"
    return {"startup": [l for l in lines if re.search(keep, l)]}
