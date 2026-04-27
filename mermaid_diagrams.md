# Mermaid UML діаграми для APZPyroSafeApp2

## 1) UML Use Case Diagram

```mermaid
flowchart LR
    guard["Охоронець (User)"]
    admin["Адміністратор (Admin)"]
    backend["Backend API"]

    subgraph system["PyroSafe Mobile App"]
        UC1(["Увійти в систему"])
        UC2(["Зареєструватися"])
        UC3(["Перегляд зон і сенсорів"])
        UC4(["Створити сценарій"])
        UC5(["Створити івент"])
        UC6(["Позначити івент як вирішений"])
        UC7(["Сформувати тижневий звіт"])
        UC8(["Керування зонами"])
        UC9(["Керування сенсорами"])
        UC10(["Керування сценаріями"])
        UC11(["Керування івентами"])
        UC12(["Керування користувачами"])
        UC13(["Вийти з акаунта"])
    end

    guard --> UC1
    guard --> UC2
    guard --> UC3
    guard --> UC4
    guard --> UC5
    guard --> UC6
    guard --> UC7
    guard --> UC13

    admin --> UC1
    admin --> UC3
    admin --> UC7
    admin --> UC8
    admin --> UC9
    admin --> UC10
    admin --> UC11
    admin --> UC12
    admin --> UC13

    UC1 --> backend
    UC2 --> backend
    UC3 --> backend
    UC4 --> backend
    UC5 --> backend
    UC6 --> backend
    UC7 --> backend
    UC8 --> backend
    UC9 --> backend
    UC10 --> backend
    UC11 --> backend
    UC12 --> backend
```

## 2) UML Component Diagram

```mermaid
flowchart TB
    subgraph mobile["Android Client (APZPyroSafeApp2)"]
        uiAuth["Auth UI\n(LoginActivity, RegisterActivity)"]
        uiHome["Home UI\n(HomeActivity)"]
        uiUser["User UI\n(AddZoneSensorActivity,\nAddEventScenarioActivity,\nWeeklyReportActivity)"]
        uiAdmin["Admin UI\n(AdminPanelActivity,\nAdmin*Activities)"]

        vm["AuthViewModel"]
        authRepo["AuthRepository"]
        pyroRepo["PyroSafeRepository"]
        report["WeeklyReportLocalGenerator"]
        session["SessionManager\n(SharedPreferences)"]

        retrofit["RetrofitClient"]
        api["ApiService"]
        cookie["SimpleCookieJar"]

        room["PyroSafeDatabase (Room)"]
        daos["DAOs\n(UserDao, ZoneDao, SensorDao,\nScenarioDao, EventDao)"]
    end

    backend["Backend REST API"]

    uiAuth --> vm
    vm --> authRepo
    authRepo --> api
    uiAuth --> session

    uiHome --> pyroRepo
    uiHome --> session
    uiUser --> pyroRepo
    uiAdmin --> pyroRepo
    uiAdmin --> session

    pyroRepo --> api
    pyroRepo --> report

    api --> retrofit
    retrofit --> cookie
    api --> backend

    room --> daos
```

## 3) UML Activity Diagram (створення івенту користувачем)

```mermaid
flowchart TD
    A([Start]) --> B[Відкрити AddEventScenarioActivity]
    B --> C[Завантажити сенсори, сценарії, івенти]
    C --> D{Дані завантажилися?}
    D -- Ні --> E[Показати помилку]
    E --> Z([End])
    D -- Так --> F[Користувач заповнює форму івенту]
    F --> G{Сенсор обрано і опис не пустий?}
    G -- Ні --> H[Показати валідаційну помилку]
    H --> F
    G -- Так --> I[Сформувати CreateEventRequest]
    I --> J["Виклик repo.createEvent"]
    J --> K{Успіх API?}
    K -- Ні --> L[Показати помилку]
    L --> F
    K -- Так --> M[Очистити поле опису]
    M --> N[Перезавантажити список івентів]
    N --> O[Показати повідомлення Успішно]
    O --> Z([End])
```

## 4) UML State Diagram (життєвий цикл івенту)

```mermaid
stateDiagram-v2
    [*] --> Draft : Введення даних форми
    Draft --> ValidationError : Некоректні дані
    ValidationError --> Draft : Виправлення полів

    Draft --> Sending : Натиснути "Створити івент"
    Sending --> Active : API createEvent успіх, status=Active
    Sending --> Resolved : API createEvent успіх, status=Resolved
    Sending --> CreationFailed : API помилка
    CreationFailed --> Draft : Повторна спроба

    Active --> Resolved : resolveEvent() / update статусу
    Active --> Deleted : deleteEvent()
    Resolved --> Deleted : deleteEvent()

    Deleted --> [*]
```
