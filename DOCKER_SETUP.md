# Инструкция по запуску через Docker Compose

## Предварительные требования

1. Установлен Docker и Docker Compose
2. Создан файл `.env` в корне проекта (можно скопировать из `.env.example`)

## Настройка .env файла

Создайте файл `.env` в корне проекта со следующим содержимым:

```env
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
POSTGRES_DB=bankdb
DB_URL=jdbc:postgresql://db:5432/bankdb
DB_USER=postgres
DB_PASSWORD=postgres
```

**Важно:** В Docker Compose `DB_URL` должен указывать на `db:5432`, а не на `localhost:5432`, так как это имя сервиса в Docker сети.

## Запуск приложения

1. **Остановите все запущенные контейнеры (если есть):**
   ```bash
   docker-compose down
   ```

2. **Удалите старые volumes (опционально, если нужно начать с чистой БД):**
   ```bash
   docker-compose down -v
   ```

3. **Соберите и запустите контейнеры:**
   ```bash
   docker-compose up --build
   ```

   Или в фоновом режиме:
   ```bash
   docker-compose up --build -d
   ```

4. **Проверьте логи:**
   ```bash
   docker-compose logs -f app
   ```

## Проверка работы

После запуска приложение будет доступно по адресам:
- Веб-интерфейс: http://localhost:8080
- REST API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html

## Остановка приложения

```bash
docker-compose down
```

## Полезные команды

- Просмотр логов: `docker-compose logs -f`
- Просмотр логов конкретного сервиса: `docker-compose logs -f app` или `docker-compose logs -f db`
- Пересборка без кэша: `docker-compose build --no-cache`
- Вход в контейнер БД: `docker-compose exec db psql -U postgres -d bankdb`
- Остановка и удаление volumes: `docker-compose down -v`

## Решение проблем

### Проблема: Приложение не может подключиться к БД

**Решение:** Убедитесь, что в `.env` файле `DB_URL` указывает на `db:5432`, а не на `localhost:5432`.

### Проблема: Ошибка при сборке Docker образа

**Решение:** 
1. Проверьте, что все файлы на месте (pom.xml, mvnw, .mvn/)
2. Попробуйте пересобрать без кэша: `docker-compose build --no-cache`

### Проблема: Порт 8080 уже занят

**Решение:** Измените порт в `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Внешний порт:внутренний порт
```

### Проблема: Liquibase ошибки миграции

**Решение:** 
1. Проверьте, что файл changelog существует: `src/main/resources/db/changelog/2026/01/08-01-changelog.yaml`
2. Проверьте логи: `docker-compose logs app | grep -i liquibase`

