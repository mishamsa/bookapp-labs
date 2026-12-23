-- Початкові дані додаються лише в порожні таблиці
INSERT INTO books (title, author, pub_year)
SELECT * FROM (VALUES
    ('Кобзар', 'Тарас Шевченко', 1840),
    ('Захар Беркут', 'Іван Франко', 1883),
    ('Тіні забутих предків', 'Михайло Коцюбинський', 1911),
    ('Місто', 'Валер''ян Підмогильний', 1928),
    ('Тигролови', 'Іван Багряний', 1944),
    ('Clean Code', 'Robert Martin', 2008),
    ('Effective Java', 'Joshua Bloch', 2018)
) AS seed (title, author, pub_year)
WHERE NOT EXISTS (SELECT 1 FROM books);
-- Відгук дводенної давнини: на ньому видно правило 24 годин
INSERT INTO comments (book_id, author, text, created_at)
SELECT 1, 'Андрій', 'Класика, яку варто перечитувати.', DATEADD('DAY', -2, CURRENT_TIMESTAMP)
WHERE NOT EXISTS (SELECT 1 FROM comments);
