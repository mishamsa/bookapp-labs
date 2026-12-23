INSERT INTO books (title, author, pub_year) VALUES
    ('Кобзар', 'Тарас Шевченко', 1840),
    ('Захар Беркут', 'Іван Франко', 1883),
    ('Тіні забутих предків', 'Михайло Коцюбинський', 1911),
    ('Місто', 'Валер''ян Підмогильний', 1928),
    ('Тигролови', 'Іван Багряний', 1944),
    ('Clean Code', 'Robert Martin', 2008),
    ('Effective Java', 'Joshua Bloch', 2018);
-- Відгук дводенної давнини: на ньому видно правило 24 годин
INSERT INTO comments (book_id, author, text, created_at) VALUES
    (1, 'Андрій', 'Класика, яку варто перечитувати.', DATEADD('DAY', -2, CURRENT_TIMESTAMP));
