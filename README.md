<h1>🚀 Разработка Системы Управления Банковскими Картами</h1>

<h2>📁 Стартовая структура</h2>
  <p>
    Проектная структура с директориями и описательными файлами (<code>README Controller.md</code>, <code>README Service.md</code> и т.д.) уже подготовлена.<br />
    Все реализации нужно добавлять <strong>в соответствующие директории</strong>.
  </p>
  <p>
    После завершения разработки <strong>временные README-файлы нужно удалить</strong>, чтобы они не попадали в итоговую сборку.
  </p>
  
<h2>📝 Описание задачи</h2>
  <p>Разработать backend-приложение на Java (Spring Boot) для управления банковскими картами:</p>
  <ul>
    <li>Создание и управление картами</li>
    <li>Просмотр карт</li>
    <li>Переводы между своими картами</li>
  </ul>

<h2>💳 Атрибуты карты</h2>
  <ul>
    <li>Номер карты (зашифрован, отображается маской: <code>**** **** **** 1234</code>)</li>
    <li>Владелец</li>
    <li>Срок действия</li>
    <li>Статус: Активна, Заблокирована, Истек срок</li>
    <li>Баланс</li>
  </ul>

<h2>🧾 Требования</h2>

<h3>✅ Аутентификация и авторизация</h3>
  <ul>
    <li>Spring Security + JWT</li>
    <li>Роли: <code>ADMIN</code> и <code>USER</code></li>
  </ul>

<h3>✅ Возможности</h3>
<strong>Администратор:</strong>
  <ul>
    <li>Создаёт, блокирует, активирует, удаляет карты</li>
    <li>Управляет пользователями</li>
    <li>Видит все карты</li>
  </ul>

<strong>Пользователь:</strong>
  <ul>
    <li>Просматривает свои карты (поиск + пагинация)</li>
    <li>Запрашивает блокировку карты</li>
    <li>Делает переводы между своими картами</li>
    <li>Смотрит баланс</li>
  </ul>

<h3>✅ API</h3>
  <ul>
    <li>CRUD для карт</li>
    <li>Переводы между своими картами</li>
    <li>Фильтрация и постраничная выдача</li>
    <li>Валидация и сообщения об ошибках</li>
  </ul>

<h3>✅ Безопасность</h3>
  <ul>
    <li>Шифрование данных</li>
    <li>Ролевой доступ</li>
    <li>Маскирование номеров карт</li>
  </ul>

<h3>✅ Работа с БД</h3>
  <ul>
    <li>PostgreSQL или MySQL</li>
    <li>Миграции через Liquibase (<code>src/main/resources/db/migration</code>)</li>
  </ul>

<h3>✅ Документация</h3>
  <ul>
    <li>Swagger UI / OpenAPI — <code>docs/openapi.yaml</code></li>
    <li><code>README.md</code> с инструкцией запуска</li>
  </ul>

<h3>✅ Развёртывание и тестирование</h3>
  <ul>
    <li>Docker Compose для dev-среды</li>
    <li>Liquibase миграции</li>
    <li>Юнит-тесты ключевой бизнес-логики</li>
  </ul>

<h2>📊 Оценка</h2>
  <ul>
    <li>Соответствие требованиям</li>
    <li>Чистота архитектуры и кода</li>
    <li>Безопасность</li>
    <li>Обработка ошибок</li>
    <li>Покрытие тестами</li>
    <li>ООП и уровни абстракции</li>
  </ul>

<h2>💡 Технологии</h2>
  <p>
    Java 17+, Spring Boot, Spring Security, Spring Data JPA, PostgreSQL/MySQL, Liquibase, Docker, JWT, Swagger (OpenAPI)
  </p>

<h2>📤 Формат сдачи</h2>
<p>
Весь код и изменения принимаются только через git-репозиторий с открытым доступом к проекту. Отправка файлов в любом виде не принимается.
</p>

<h2>🚀 Инструкция по запуску</h2>

<h3>Требования</h3>
<ul>
  <li>Java 17 или выше</li>
  <li>Maven 3.6+</li>
  <li>Docker и Docker Compose (для запуска БД)</li>
</ul>

<h3>Настройка окружения</h3>
<ol>
  <li>Создайте файл <code>.env</code> в корне проекта со следующим содержимым:
    <pre><code>DB_URL=jdbc:postgresql://localhost:5432/bankdb
DB_USER=postgres
DB_PASSWORD=postgres
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=bankdb</code></pre>
  </li>
</ol>

<h3>Запуск через Docker Compose</h3>
<ol>
  <li>Запустите базу данных:
    <pre><code>docker-compose up -d db</code></pre>
  </li>
  <li>Дождитесь готовности БД (около 10 секунд)</li>
  <li>Запустите приложение:
    <pre><code>./mvnw spring-boot:run</code></pre>
    или для Windows:
    <pre><code>mvnw.cmd spring-boot:run</code></pre>
  </li>
</ol>

<h3>Запуск без Docker</h3>
<ol>
  <li>Установите PostgreSQL и создайте базу данных <code>bankdb</code></li>
  <li>Настройте переменные окружения в <code>.env</code> или <code>application.properties</code></li>
  <li>Запустите приложение:
    <pre><code>./mvnw spring-boot:run</code></pre>
  </li>
</ol>

<h3>Доступ к приложению</h3>
<ul>
  <li>Веб-интерфейс: <code>http://localhost:8080</code></li>
  <li>REST API: <code>http://localhost:8080/api</code></li>
  <li>Swagger UI: <code>http://localhost:8080/swagger-ui.html</code></li>
  <li>OpenAPI документация: <code>http://localhost:8080/api-docs</code></li>
</ul>

<h3>Использование API</h3>
<ol>
  <li>Получите JWT токен через <code>POST /api/auth/login</code>:
    <pre><code>curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"password"}'</code></pre>
  </li>
  <li>Используйте токен в заголовке для всех последующих запросов:
    <pre><code>Authorization: Bearer YOUR_JWT_TOKEN</code></pre>
  </li>
</ol>

<h3>Тестирование</h3>
<p>Запуск unit-тестов:</p>
<pre><code>./mvnw test</code></pre>

<h3>Сборка</h3>
<p>Создание JAR файла:</p>
<pre><code>./mvnw clean package</code></pre>
<p>Запуск собранного JAR:</p>
<pre><code>java -jar target/bank-rest-system-0.0.1-SNAPSHOT.jar</code></pre>

<h2>📚 API Endpoints</h2>
<h3>Аутентификация</h3>
<ul>
  <li><code>POST /api/auth/login</code> - Вход в систему</li>
</ul>

<h3>Карты</h3>
<ul>
  <li><code>GET /api/cards</code> - Получить список карт (с фильтрацией и пагинацией)</li>
  <li><code>GET /api/cards/{id}</code> - Получить карту по ID</li>
  <li><code>POST /api/cards</code> - Создать карту (только ADMIN)</li>
  <li><code>PUT /api/cards/{id}</code> - Обновить карту</li>
  <li><code>DELETE /api/cards/{id}</code> - Удалить карту (только ADMIN)</li>
  <li><code>POST /api/cards/{id}/block</code> - Заблокировать карту</li>
  <li><code>POST /api/cards/{id}/activate</code> - Активировать карту (только ADMIN)</li>
</ul>

<h3>Переводы</h3>
<ul>
  <li><code>POST /api/transfers</code> - Перевод между своими картами</li>
  <li><code>GET /api/transfers</code> - Получить список переводов пользователя</li>
  <li><code>GET /api/transfers/card/{cardId}</code> - Получить переводы по карте</li>
</ul>

<h2>🔐 Роли и права доступа</h2>
<ul>
  <li><strong>ADMIN</strong>: Полный доступ ко всем операциям, включая создание, удаление и активацию карт</li>
  <li><strong>USER</strong>: Доступ только к своим картам, возможность блокировки своих карт и переводов между своими картами</li>
</ul>

<h2>🛠 Технологии</h2>
<ul>
  <li>Java 17</li>
  <li>Spring Boot 4.0.1</li>
  <li>Spring Security с JWT</li>
  <li>Spring Data JPA</li>
  <li>PostgreSQL</li>
  <li>Liquibase для миграций</li>
  <li>Docker Compose</li>
  <li>OpenAPI/Swagger</li>
  <li>JUnit 5 для тестирования</li>
</ul>
