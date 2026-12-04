## Expense Tracker RESTful API (In-Memory)

Базовий RESTful API для системи обліку витрат із зберіганням даних в оперативній пам'яті (`ConcurrentHashMap`) та колекцією запитів для тестування у форматі **Bruno OpenCollection**.

### Вимоги до запуску

Для збірки та запуску застосунку на локальній машині необхідні:

- Java Development Kit **25**
- API-клієнт **Bruno**

### Встановлення та запуск програми

Клонуйте репозиторій та перейдіть у директорію проєкту:

```sh
git clone https://github.com/qu4431/expenseapi.git
cd expenseapi
```

Запустіть застосунок:

*Linux / macOS*:
```sh
./gradlew bootRun
```

*Windows*: 
```sh
gradlew.bat bootRun
```


Або запустіть головний клас `ExpenseApplication.java` безпосередньо з IDE.

Після успішного запуску сервер буде доступний за адресою: `http://localhost:8080`.


### Основні можливості та ендпоінти

API реалізує CRUD-операції для трьох сутностей (`User`, `Category`, `Record`) із дотриманням стандартної семантики HTTP-статус-кодів (`200 OK`, `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found`). Усі JSON-поля серіалізуються у форматі `snake_case`.

#### Користувачі (`User`)

- `GET /users` — отримати список усіх користувачів.

- `GET /user/{user_id}` — отримати користувача за його ID.

- `POST /user` — створити нового користувача (тіло запиту: `{"name": "Roman"}`).

- `DELETE /user/{user_id}` — видалити користувача за ID.

#### Категорії витрат (`Category`)

- `GET /category` — отримати список усіх категорій.

- `POST /category` — створити нову категорію (тіло запиту: `{"name": "Food"}`).

- `DELETE /category/{category_id}` — видалити категорію за ID.

#### Записи витрат (`Record`)

- `POST /record` — створити новий запис витрати (тіло запиту: `{"user_id": 1, "category_id": 1, "amount": 150.50}`). Поле created_at (ISO-8601) підставляється автоматично, якщо не передане клієнтом.

- `GET /record/{record_id}` — отримати запис витрати за ID.

- `DELETE /record/{record_id}` — видалити запис витрати за ID.

- `GET /record` — фільтрація записів за query-параметрами:

    - `GET /record?user_id=1` — фільтрація за користувачем;

    - `GET /record?category_id=1` — фільтрація за категорією;

    - `GET /record?user_id=1&category_id=1` — комбінована фільтрація;

    - Запит без жодного query-параметра повертає статус `400 Bad Request` з описовим JSON-повідомленням про помилку.

### Тестування API за допомогою Bruno

У корені репозиторію знаходиться готова колекція запитів у директорії `bruno_collection/`.

1. Відкрийте клієнт **Bruno** та натисніть **Open Collection**.

2. Вкажіть шлях до папки `bruno_collection/` у корені цього проєкту.

3. У правому верхньому куті інтерфейсу **Bruno** оберіть середовище `Local` (містить змінну `baseUrl = http://localhost:8080`).

4. Запустіть тести, натиснувши **Send** або через **Runner**(`expenseapi -> ... -> Run`) для запуску всіх запитів колекції.