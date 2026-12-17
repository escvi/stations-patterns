# Отчёт по лабораторной работе № 5

**Тема:** шаблоны проектирования на готовом коде («stations-patterns»).
**Выполнил:** А. С. Бобрицкий, группа ГЭ-43 (ГИ-41).
**Вариант:** 3 (диаграммы Singleton и Strategy, правка `ReportPrinter`, новый формат `json`).

## 1. Поиск шаблонов

### 1.1. Singleton (Одиночка) — `Config`

**Классы:** `Config`, а также клиенты `Main` и `ConfigTest`.

**Фрагмент кода:**

```java
private static Config instance;
private Config() { }
public static Config getInstance() {
    if (instance == null) instance = new Config();
    return instance;
}
```

**Признак:** у класса закрытый конструктор `private Config()`, статическое поле для хранения единственного экземпляра и статический метод `getInstance()`, который лениво создаёт объект и всегда возвращает его же.

**Зачем нужен:** объект `Config` хранит общие настройки программы (название отделения дороги). Singleton гарантирует, что настройки существуют в одном экземпляре и доступны из любой части программы без передачи ссылки через конструкторы.

### 1.2. Factory (Фабрика) — `StationFactory`

**Классы:** `StationFactory`, `StationType`, `Station`.

**Фрагмент кода:**

```java
public static Station create(StationType type, String name) {
    switch (type) {
        case PASSENGER: return new Station(name, type, 4);
        case FREIGHT: return new Station(name, type, 8);
```

**Признак:** статический метод `create(StationType type, String name)` по параметру-типу выбирает, какой объект создать, и сам задаёт его характеристики.

**Зачем нужен:** вызывающий код получает готовую станцию нужного типа, не зная, сколько путей ей назначать и как устроен конструктор `Station`. Логика выбора числа путей собрана в одном месте — в фабрике.

### 1.3. Observer (Наблюдатель) — `StationRegistry`

**Классы:** издатель — `StationRegistry`, подписчик — интерфейс `StationListener` (в `Main` и `PatternsTest` подписчики задаются лямбдами), событие — добавление станции.

**Фрагмент кода:**

```java
public void subscribe(StationListener listener) { listeners.add(listener); }
for (StationListener listener : listeners) {
    listener.stationAdded(station);
}
```

**Признак:** в `StationRegistry` есть список подписчиков `listeners`, метод `subscribe(...)` для регистрации и цикл оповещения в `add(...)`, который вызывает `stationAdded(...)` у каждого подписчика.

**Зачем нужен:** реестр не зависит от того, кто и как реагирует на появление станции. Новый подписчик добавляется через `subscribe(...)` без изменения кода `StationRegistry`.

### 1.4. Strategy (Стратегия) — тарифы `TariffStrategy`

**Классы:** контекст — `TariffCalculator`, стратегия — интерфейс `TariffStrategy`, конкретные стратегии — `StandardTariff` и `DiscountTariff`.

**Фрагмент кода:**

```java
public interface TariffStrategy {
    double cost(int wagons);
}
// StandardTariff и DiscountTariff реализуют cost(int wagons) по-разному
```

**Признак:** интерфейс с одним методом `cost(...)` и несколько его реализаций; контекст `TariffCalculator` хранит ссылку на `TariffStrategy`, а метод `calculate(...)` делегирует расчёт стратегии. Стратегию можно заменить в рантайме через `setStrategy(...)`.

**Зачем нужен:** способ расчёта стоимости обработки вагонов вынесен в отдельные классы. Чтобы добавить новый тариф, достаточно создать ещё одну реализацию `TariffStrategy`, не трогая `TariffCalculator` и не вводя цепочку `if`/`switch` по типу тарифа.

## 2. Диаграммы классов (вариант 3)

Диаграммы в нотации Mermaid сохранены в файле [`docs/class-diagrams.md`](docs/class-diagrams.md):

- `Singleton` — `Config` (Singleton), `Main`/`ConfigTest` (клиенты);
- `Strategy` — исходный пример `TariffCalculator` + `TariffStrategy`;
- `Strategy` — `ReportPrinter` + `ReportFormat` после рефакторинга варианта 3.

На диаграммах подписаны роли «Singleton/Одиночка», «Client/Клиент», «Context/Контекст», «Strategy/Стратегия» и «ConcreteStrategy/Конкретная стратегия».

## 3. Улучшение кода (`ReportPrinter`)

В исходном `ReportPrinter.print(...)` выбор формата был реализован длинной цепочкой `if (format.equals("text")) ... else if ... else if ... else`. В варианте 3 она заменена на шаблон Strategy:

- добавлен интерфейс `ReportFormat` с единственным методом `String format(List<Station> stations)`;
- существующие ветки вынесены в отдельные классы-стратегии `TextFormat`, `CsvFormat`, `HtmlFormat` без изменения их выходного формата;
- в `ReportPrinter` создаётся таблица форматов `Map<String, ReportFormat> formats`, куда в конструкторе регистрируются стратегии;
- метод `print(...)` теперь только находит стратегию по имени формата и вызывает `reportFormat.format(stations)`; для неизвестного формата по-прежнему выбрасывается `IllegalArgumentException`.

Существующие тесты `ReportPrinterTest` (text, csv, html, неизвестный формат) не изменялись и проходят.

## 4. Расширение программы

Добавлен новый формат `json` — класс `JsonFormat`, реализующий `ReportFormat`. Формат выводит массив объектов с полями `name`, `type`, `tracks`, например:

```json
[
  {"name": "Речица", "type": "FREIGHT", "tracks": 8},
  {"name": "Гомель-Пассажирский", "type": "PASSENGER", "tracks": 4}
]
```

Для использования формат зарегистрирован в `ReportPrinter` строкой `formats.put("json", new JsonFormat());`. Код уже существующих форматов (`TextFormat`, `CsvFormat`, `HtmlFormat`) и типов станций (`StationType`) не изменялся.

Для нового формата написан один тест `JsonFormatTest.jsonFormat()`, проверяющий вывод двух станций в JSON.

Результат запуска `mvn test`: **12 тестов, 0 ошибок, 0 сбоев** (11 существующих + 1 новый).

## 5. Вывод

Замена цепочки `if` шаблоном Strategy разбила один большой метод `ReportPrinter.print(...)` на независимые небольшие классы: каждый формат отвечает только за своё преобразование, а `ReportPrinter` лишь выбирает нужную стратегию по имени. Это убрало длинное ветвление и снизило риск сломать работающие форматы при расширении: `JsonFormat` добавлен отдельным классом без правки `TextFormat`, `CsvFormat` и `HtmlFormat`. Выбор через `Map` сделал код нагляднее: соответствие «имя формата → способ форматирования» собрано в конструкторе в одном месте. Публичный контракт метода `print(...)` и существующие тесты не изменились, что подтверждает безопасность рефакторинга.
