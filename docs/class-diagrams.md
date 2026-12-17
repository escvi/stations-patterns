# Диаграммы классов — вариант 3 (Singleton, Strategy)

Диаграммы выполнены в нотации Mermaid. Роли участников подписаны в таблицах под диаграммами.

## 1. Singleton (Одиночка) — `Config`

```mermaid
classDiagram
    direction LR

    class Config {
        <<Singleton>>
        -Config instance
        -Config()
        +getInstance() Config
        +getDivisionName() String
    }

    class Main {
        +main(args)
    }

    class ConfigTest {
        +configIsSingle()
    }

    Main ..> Config : getInstance()
    ConfigTest ..> Config : getInstance()
```

| Роль | Класс | Пояснение |
|---|---|---|
| Singleton (Одиночка) | `Config` | Хранит статический единственный экземпляр, закрытый конструктор и статический метод `getInstance()`. |
| Client (Клиент) | `Main`, `ConfigTest` | Получают настройки только через `Config.getInstance()` и не могут создать второй объект. |

## 2. Strategy (Стратегия) — исходные тарифы

```mermaid
classDiagram
    direction LR

    class TariffCalculator {
        <<Context>>
        -TariffStrategy strategy
        +TariffCalculator(TariffStrategy strategy)
        +setStrategy(TariffStrategy strategy) void
        +calculate(int wagons) double
    }

    class TariffStrategy {
        <<Strategy>>
        <<interface>>
        +cost(int wagons) double
    }

    class StandardTariff {
        <<ConcreteStrategy>>
        +cost(int wagons) double
    }

    class DiscountTariff {
        <<ConcreteStrategy>>
        +cost(int wagons) double
    }

    TariffCalculator o--> TariffStrategy : strategy
    StandardTariff ..|> TariffStrategy
    DiscountTariff ..|> TariffStrategy
```

| Роль | Класс | Пояснение |
|---|---|---|
| Context (Контекст) | `TariffCalculator` | Хранит ссылку на стратегию и делегирует ей расчёт в `calculate(...)`. |
| Strategy (Стратегия) | `TariffStrategy` | Интерфейс с одним методом `cost(int wagons)`. |
| ConcreteStrategy (Конкретная стратегия) | `StandardTariff`, `DiscountTariff` | Разные способы расчёта стоимости обработки вагонов. |
| Client (Клиент) | `Main`, `PatternsTest` | Выбирает стратегию и при необходимости подменяет её через `setStrategy(...)`. |

## 3. Strategy (Стратегия) — `ReportPrinter` после рефакторинга

```mermaid
classDiagram
    direction LR

    class ReportPrinter {
        <<Context>>
        -Map~String, ReportFormat~ formats
        +ReportPrinter()
        +print(List~Station~ stations, String format) String
    }

    class ReportFormat {
        <<Strategy>>
        <<interface>>
        +format(List~Station~ stations) String
    }

    class TextFormat {
        <<ConcreteStrategy>>
        +format(List~Station~ stations) String
    }

    class CsvFormat {
        <<ConcreteStrategy>>
        +format(List~Station~ stations) String
    }

    class HtmlFormat {
        <<ConcreteStrategy>>
        +format(List~Station~ stations) String
    }

    class JsonFormat {
        <<ConcreteStrategy>>
        +format(List~Station~ stations) String
    }

    ReportPrinter o--> ReportFormat : formats.get(format)
    TextFormat ..|> ReportFormat
    CsvFormat ..|> ReportFormat
    HtmlFormat ..|> ReportFormat
    JsonFormat ..|> ReportFormat
```

| Роль | Класс | Пояснение |
|---|---|---|
| Context (Контекст) | `ReportPrinter` | По имени формата выбирает стратегию из `Map<String, ReportFormat>` и вызывает `format(...)`. |
| Strategy (Стратегия) | `ReportFormat` | Общий интерфейс формирования отчёта с одним методом. |
| ConcreteStrategy (Конкретная стратегия) | `TextFormat`, `CsvFormat`, `HtmlFormat`, `JsonFormat` | Отдельная реализация для каждого формата отчёта. |
| Client (Клиент) | `Main`, `ReportPrinterTest`, `JsonFormatTest` | Передаёт имя формата в `ReportPrinter.print(...)` и получает готовую строку отчёта. |
