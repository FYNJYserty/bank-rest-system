-- Вставка пользователей с хэшами паролей (BCrypt)
-- Пароли: admin123, user123, maria123
INSERT INTO Users (id, username, password_hash, role, first_name, last_name) VALUES
(1, 'admin', '$2a$12$e/LOnHPCw4ipfOca9T7/auG4xP0UVhIdFngVvSIBYZEWvgci36HCO', 'ADMIN', 'Admin', 'Admin'),
(2, 'ivan', '$2a$12$vaS0.o0piKQC6FJiWUpK..EiKLxP0wiBnxgYYiXpqQKcbWpCD5/yK', 'USER', 'Ivan', 'Petrov'),
(3, 'maria', '$2a$12$fvbfOHpJsI2vrAnDrPWhIOkPwVjwt4RAO9sz8HdtHNNI6S8RBv5cK', 'USER', 'Maria', 'Ivanova');

-- Вставка карт с ЗАШИФРОВАННЫМИ номерами (имитация)
-- Реальные номера: 1234567890123456, 2345678901234567 и т.д.
-- В реальном приложении здесь должен быть результат работы AES-шифрования
INSERT INTO Card (id, user_id, card_number_encrypted, cardholder_name, cardholder_surname, expiry_date, status, balance) VALUES
(1, 1, '$2a$12$OJJx529vZMyd9tRTO9i1f.jwtcPJ/9ugnbwAvWf5sBiKjLUd/AOBi', 'Admin', 'Admin', '2025-12-01', 'ACTIVE', 15000.00),
(2, 1, '$2a$12$sa/PPlYrR90ILSkvveuBi.QBqbJDOFnYPulqL72BmpG8Zzks0wJ6S', 'Admin', 'Admin', '2024-03-01', 'BLOCKED', 500.00),
(3, 2, '$2a$12$av0wgEXxMCJQFV4az8xaWeX5B7AmvXuZiF/808PyuL.fPxEdUh3xO', 'Ivan', 'Petrov', '2026-06-01', 'ACTIVE', 7500.50),
(4, 2, '$2a$12$iE1aEBrYd0UpDg8wtyr39et3A1xIxz4tG/Ag2nE60BNo.Gz12uSmC', 'Ivan', 'Petrov', '2023-01-01', 'EXPIRED', 100.00),
(5, 3, '$2a$12$uynlTf1mlOqfQzHyFZzUw.yobIxWLFdIcIVWfjnaKhG7hutXtxfuO', 'Maria', 'Ivanova', '2027-09-01', 'ACTIVE', 25000.75),
(6, 3, '$2a$12$woQsCi0yca3bUfZbllQA/e86NQFhj0KWxZBLtGguGPUYmGB4XF8/6', 'Maria', 'Ivanova', '2024-12-01', 'ACTIVE', 1200.30);

-- Вставка тестовых транзакций (переводов между картами)
INSERT INTO Transaction (id, from_card_id, to_card_id, amount, timestamp, status) VALUES
(1, 1, 3, 1000.00, '2024-01-15 10:30:00', 'COMPLETED'),
(2, 5, 6, 500.50, '2024-01-16 14:45:00', 'COMPLETED'),
(3, 3, 1, 250.75, '2024-01-17 09:15:00', 'COMPLETED');