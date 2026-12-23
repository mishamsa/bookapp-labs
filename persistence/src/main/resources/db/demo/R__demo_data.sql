-- Тестові користувачі та відгуки, лише для локального запуску.
-- Паролі захешовано BCrypt: admin / admin123, olena / olena123, ivan / ivan1234
INSERT INTO users (username, password, role)
SELECT * FROM (VALUES
    ('admin', '$2a$10$EklNFyc8uoNqb5XBHscFuesssCKHcNycdSYJFeP5EQnjCWzOhk7Ii', 'ADMIN'),
    ('olena', '$2a$10$t9Xo0KUghWbbVfcN2lVND.QK5sX3TtuW1AApWzxGUlBCGsfkXCJge', 'USER'),
    ('ivan', '$2a$10$NDgopF4DX17Hl89bTnSRl.9Bemr99YKfT9Sq3ciF/50agQGITEQqm', 'USER')
) AS seed (username, password, role)
WHERE NOT EXISTS (SELECT 1 FROM users);

-- Другий відгук старший за 24 години, видалити його не можна
INSERT INTO comments (book_id, user_id, text, created_at)
SELECT b.id, u.id, seed.text, CURRENT_TIMESTAMP - seed.age_days * INTERVAL '1' DAY
FROM (VALUES
    ('Кобзар', 'olena', 'Класика, яку варто перечитувати.', 2),
    ('Clean Code', 'olena', 'Корисні поради щодо назв і функцій.', 3),
    ('Тигролови', 'ivan', 'Пригоди не відпускають до останньої сторінки.', 1)
) AS seed (title, username, text, age_days)
JOIN books b ON b.title = seed.title
JOIN users u ON u.username = seed.username
WHERE NOT EXISTS (SELECT 1 FROM comments);
