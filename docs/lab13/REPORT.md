# Звіт з лабораторної роботи № 13

- **Тема:** Сервіс обробки фіксованого масиву предметних об'єктів
- **Дисципліна:** Об'єктно-орієнтоване програмування (Java). Частина 1
- **Студент:** Ракша Вадим, КН-925А. № 17 (1), поглиблений рівень — завдання A
- **Pull Request:** [https://github.com/Nevalik/raksha-khpi-oop-java-1/pull/14](https://github.com/Nevalik/raksha-khpi-oop-java-1/pull/14)

## Налаштування середовища

| Компонент | Версія |
|---|---|
| ОС | Windows 11 |
| JDK | 21 (`java -version`: "21.0.12" 2026-07-21 LTS) |
| Maven | Apache Maven 3.10.0 (`mvn -v`) |
| Git | 2.53.0.windows.1 (`git --version`) |
| IDE | IntelliJ IDEA 2026.2.3 |

## Збирання і запуск

```bash
mvn clean package
java -cp target/classes ua.khpi.oop1.lab13.Main
```
![mvn.png](assets/mvn.png)

Каталоги `out/` і `target/` додано до `.gitignore`. Кодування вихідних файлів — UTF-8 (`project.build.sourceEncoding` у `pom.xml`).

## Мета

Винести пошук, відбір і агрегування фіксованого масиву предметних об'єктів до сервісного класу та відокремити ці операції від стану одного об'єкта й консольного подання. Сервіс не має прихованого стану: масив і його логічний розмір передаються через параметри.

## Обов'язковий рівень — варіант 1

**Умова:** пошук датчика й середній справний показ. Для масиву датчиків знайти елемент за рядковим ідентифікатором (перший збіг або `null`) і середнє значення показів справних датчиків; коли справних немає — ознака відсутності середнього. Для справних A:10, C:20 і несправного B:99 середнє дорівнює 15.

**Реалізовано:** `findById` і `avgValid` (клас `SensorService`) над предметним класом `Sensor`. Ознакою відсутності середнього є `Double.NaN`. Контракт, межі й граничні стани описано в розділі «Аналіз задачі», структуру класів — у розділі «Структура класів», результати перевірок — у розділі «Результати функціонального тестування і вибір набору даних».

## Поглиблений рівень — A: відбір показів за межами допустимого діапазону

### 1. Вхід, результат, обмеження

- **Вхід:** масив `Sensor[] sensors`, логічний розмір `logicalSize`, `0 ≤ logicalSize ≤ sensors.length`, і замкнений інтервал `[low, high]`, де `low ≤ high`. Покази та обидві межі скінченні. Елементи `sensors[0..logicalSize)` не дорівнюють `null`.
- **Результат:**
    - `selectOutOfRange` — новий масив точної довжини з посиланнями на вихідні об'єкти, покази яких виходять за межі, у початковому порядку;
    - `totalDeviation` — сума відхилень таких показів. Для `x < low` відстань дорівнює `low - x`, для `x > high` — `x - high`; значення `x == low` або `x == high` допустимі.
- **Обмеження:** відбір виконується за два проходи (підрахунок і заповнення масиву точної довжини), вхідний масив і датчики не змінюються, комірки після `logicalSize` не переглядаються.
- **Некоректні дані:**
    - `sensors == null`, `low` чи `high` дорівнює `NaN` або нескінченності, `low > high`, `logicalSize < 0`, `logicalSize > sensors.length` або `null` у `sensors[0..logicalSize)` → `IllegalArgumentException`;
    - відхилення або його сума виходить за межі скінченних чисел → `ArithmeticException`.

### 2. Алгоритм (псевдокод)

```
selectOutOfRange(sensors, size, low, high):
    перевірити sensors, межі, size і відсутність null у sensors[0..size)
    count = 0
    для index від 0 до size - 1:                       // прохід 1
        якщо value(index) < low або value(index) > high:
            count = count + 1
    result = новий масив довжини count
    write = 0
    для index від 0 до size - 1:                       // прохід 2
        якщо value(index) < low або value(index) > high:
            result[write] = sensors[index]
            write = write + 1
    повернути result                                   // write == result.length

totalDeviation(sensors, size, low, high):
    перевірити sensors, межі, size і відсутність null у sensors[0..size)
    sum = 0
    для index від 0 до size - 1:
        x = value(index)
        якщо x < low:   d = low - x
        інакше якщо x > high: d = x - high
        інакше: перейти до наступного index
        якщо d не скінченне: ArithmeticException
        sum = sum + d
        якщо sum не скінченна: ArithmeticException
    повернути sum
```

**Ключова ідея:** обидва проходи відбору використовують один і той самий предикат `isOutOfRange`, тому кількість записаних елементів `write` після другого проходу збігається з довжиною масиву `result.length`: у результаті немає зайвих `null`-комірок, а порядок зберігається, бо читання йде зліва направо, а запис — у наступну вільну комірку. Додаткового сортування немає. Суму відхилень обчислює окремий метод, а переповнення перевіряється після кожного додавання.

### 3. Реалізація

Код: [`OutOfRangeService.java`](../../src/main/java/ua/khpi/oop1/lab13/OutOfRangeService.java), методи `selectOutOfRange`, `selectOutOfRangeTraced` і `totalDeviation`. Перший викликає другий без трасування; другий, якщо йому передано `StringBuilder`, дописує до нього текст проміжних кроків обох проходів. Сервіс у консоль не пише: текст виводить `Main`.

Таблицю очікуваних і фактичних результатів, власний граничний набір і проміжні кроки наведено в розділі «Результати функціонального тестування і вибір набору даних».

## Аналіз задачі

Сервіс працює з масивом `Sensor[]` фіксованої довжини (`sensors.length`) і окремим параметром `logicalSize` — кількістю зайнятих комірок. Допустимий виклик задовольняє умову `0 ≤ logicalSize ≤ sensors.length`. Усі проходи обмежені `logicalSize`, тому комірки після зайнятої частини (резерв) не переглядаються й не впливають на результат.

**Інваріант класу `Sensor`:** `id` не `null` і не порожній, `value` — скінченне число. Недопустимі дані → `IllegalArgumentException` у конструкторі.

**Контракт входу сервісу:** масив не `null`, `0 ≤ logicalSize ≤ sensors.length`, у `sensors[0..logicalSize)` немає `null`. Перевірка виконується до обчислення, тому недопустимий вхід не дає часткового результату. Перевіряється весь префікс, навіть якщо пошук завершився б раніше.

**Результати за відсутності даних і особливих станів:**

| Ситуація | Результат |
|----------|-----------|
| Шуканого `id` немає або `id == null` | `findById` → `null` |
| Дублікати `id` | перший збіг |
| `logicalSize = 0` | `findById` → `null`, `avgValid` → `NaN` |
| Справних датчиків немає | `avgValid` → `Double.NaN` (нуль не підходить: він може бути коректним середнім) |
| Сума справних показів виходить за межі `double` | `ArithmeticException` |
| Відбір не має збігів або `logicalSize = 0` | масив довжини 0 |
| Сума відхилень без відхилень | `0.0` |
| Відхилення або сума відхилень виходить за межі `double` | `ArithmeticException` |
| `sensors == null`, `logicalSize < 0`, `logicalSize > sensors.length`, `null` у логічній частині | `IllegalArgumentException` |
| Межі `NaN` чи нескінченні або `low > high` (завдання A) | `IllegalArgumentException` |

**Вартість:** пошук, середнє, відбір і сума виконують не більше `n` переглядів (`n` — логічний розмір) плюс `n` перевірок комірок у `validateInput`; відбір за два проходи також має лінійний час, а додаткова пам'ять пропорційна кількості знайдених елементів.

## Структура класів

### Клас `Sensor`

| Поле | Тип | Зміст | Правило допустимості |
|------|-----|-------|----------------------|
| `id` | `String` (`private final`) | Ідентифікатор датчика | не `null`, не порожній |
| `value` | `double` (`private final`) | Показ датчика | скінченне число |
| `isValid` | `boolean` (`private final`) | Ознака справності | — |

| Метод | Призначення |
|-------|-------------|
| `Sensor(String id, double value, boolean isValid)` | Конструктор, установлює інваріант |
| `String id()` | Повертає ідентифікатор |
| `double value()` | Повертає показ |
| `boolean isValid()` | Повертає ознаку справності |

Об'єкт незмінний: полів-змінювачів і сеттерів немає.

### Клас `SensorService`

| Метод | Призначення |
|-------|-------------|
| `static Sensor findById(Sensor[], int, String)` | Перший датчик із заданим `id` або `null` |
| `static double avgValid(Sensor[], int)` | Середнє показів справних датчиків або `NaN` |
| `private static void validateInput(Sensor[], int)` | Перевірка масиву, логічного розміру й відсутності `null` у `sensors[0..logicalSize)` |
| `private static Sensor requireElement(Sensor, int)` | Перевірка однієї комірки з індексом у тексті винятку |

### Клас `OutOfRangeService` (поглиблений рівень A)

| Метод | Призначення |
|-------|-------------|
| `static Sensor[] selectOutOfRange(Sensor[], int, double, double)` | Датчики з показами поза `[low, high]` у новому масиві точної довжини |
| `static Sensor[] selectOutOfRangeTraced(Sensor[], int, double, double, StringBuilder)` | Те саме із записом проміжних кроків |
| `static double totalDeviation(Sensor[], int, double, double)` | Сума відхилень показів від інтервалу |
| `private static boolean isOutOfRange(double, double, double)` | Єдиний предикат для обох проходів і для суми |
| `private static void validateInput(Sensor[], int, double, double)` | Перевірка масиву, меж, розміру й елементів |
| `private static Sensor requireElement(Sensor, int)` | Перевірка однієї комірки |

Обидва сервісні класи мають приватний конструктор: вони містять лише статичні методи й не зберігають прихованого стану, усі дані передаються через параметри.

### Клас `Main`

Демонстраційний клас: створює об'єкти, виконує контрольні сценарії, виводить `OK`/`FAIL` і підсумок. Містить допоміжні методи `ids` (текстове подання ідентифікаторів масиву), `check` (облік результатів) і `sameRefs` (порівняння масивів за посиланнями).

Зв'язки між класами: SensorService та OutOfRangeService використовують тип Sensor як тип елемента масиву в параметрах; Main створює об'єкти Sensor і викликає методи обох сервісів. Сервіси не посилаються один на одного й не звертаються до Main.

## Алгоритми та опис програми

- `Sensor` — предметний клас ([`Sensor.java`](../../src/main/java/ua/khpi/oop1/lab13/Sensor.java)).
- `SensorService` — операції варіанта 1 ([`SensorService.java`](../../src/main/java/ua/khpi/oop1/lab13/SensorService.java)).
- `OutOfRangeService` — розв'язання завдання A ([`OutOfRangeService.java`](../../src/main/java/ua/khpi/oop1/lab13/OutOfRangeService.java)).
- `Main` — перевірки та консольний вивід ([`Main.java`](../../src/main/java/ua/khpi/oop1/lab13/Main.java)).

Опис операцій:

- **`findById`** — перевіряє вхід, потім лінійно проходить `[0, logicalSize)` і повертає перший датчик, чий `id` дорівнює шуканому (точне порівняння з урахуванням регістру); якщо збігу немає — `null`.
- **`avgValid`** — перевіряє вхід, накопичує суму показів справних датчиків і їхню кількість; після кожного додавання перевіряє, що сума скінченна (інакше `ArithmeticException`). Якщо справних немає, повертає `NaN`, інакше `сума / кількість`.
- **`selectOutOfRange`, `totalDeviation`** — див. розділ про поглиблений рівень.

Обчислення відокремлені від консольного виведення: уся робота з `System.out`, включно з показом проміжних кроків, зосереджена в `Main`. Сервіси лише повертають значення, а трасування — через `StringBuilder`.

Відхилення недопустимих даних перевіряється в `Main` блоками `try/catch`: перехоплений `IllegalArgumentException` (або `ArithmeticException` для переповнення) означає, що перевірку пройдено (див. таблицю E1–E19).

## Результати функціонального тестування і вибір набору даних

Усі перевірки виконує `Main`. Результат запуску: `Пройдено: 47, помилок: 0` (28 перевірок обов'язкового рівня й завдання A + 19 перевірок недопустимих даних = 47).

### Протокол перевірки: обов'язковий рівень (варіант 1)

Вхідний масив: місткість 5, датчики A (10.0, справний), B (99.0, несправний), C (20.0, справний), `logicalSize = 3`.

| № | Вхід | Очікувано | Фактично | Статус |
|---|------|-----------|----------|:------:|
| 1 | Типовий: `findById` `"B"` | той самий об'єкт, `value = 99.0`, несправний | збігається | OK |
| 2 | Типовий: `findById` `"Z"` (немає) | `null` | `null` | OK |
| 3 | Мінімальний: `findById` при `logicalSize = 0` | `null` | `null` | OK |
| 4 | Мінімальний: `findById` у порожньому масиві `new Sensor[0]` | `null` | `null` | OK |
| 5 | Граничний: `findById` першого елемента `"A"` | `data[0]` | `data[0]` | OK |
| 6 | Граничний: `findById` останнього елемента логічної частини `"C"` | `data[2]` | `data[2]` | OK |
| 7 | Граничний: `findById` з `id = null` | `null` | `null` | OK |
| 8 | Граничний: два датчики з `id = "A"` | перший збіг | перший збіг | OK |
| 9 | Типовий: `avgValid` (A:10, C:20; B:99 несправний) | `15.0` | `15.0` | OK |
| 10 | Мінімальний: `avgValid` при `logicalSize = 0` | `NaN` | `NaN` | OK |
| 11 | Мінімальний: `avgValid` у порожньому масиві | `NaN` | `NaN` | OK |
| 12 | Граничний: усі датчики несправні | `NaN` | `NaN` | OK |
| 13 | Граничний: датчик D (1000.0) у `data[3]`, поза `logicalSize = 3`: `findById` `"D"` | не знайдено | `null` | OK |
| 14 | Граничний: той самий набір, `avgValid` | `15.0` (D не враховано) | `15.0` | OK |
| 15 | Граничний: `logicalSize = 4`, `findById` `"D"` | `data[3]` | `data[3]` | OK |
| 16 | Граничний: `[A, null]`, `logicalSize = 1`, `findById` `"A"` | знайдено, `null` у резерві не заважає | знайдено | OK |
| 17 | Граничний: той самий набір, `avgValid` | `10.0` | `10.0` | OK |
| 18 | Типовий: порядок і посилання вхідного масиву після `findById` та `avgValid` | не змінено | не змінено | OK |
| 19 | Типовий: стан датчиків після викликів (A:10.0, B:99.0, C:20.0, ознаки справності) | не змінено | не змінено | OK |

![variant1.png](assets/variant1.png)

Фактичний вивід програми (фрагмент, рядки з `OK` між ними пропущено):

```
Масив: [A, B, C, null, null] size=3
findById("B"): id=B, value=99.0, valid=false
findById("Z"): null
Середнє справних (A:10, C:20; B:99 несправний): 15.0
```

### Протокол перевірки: поглиблений рівень A

| № | Дані | Очікувано | Фактично | Статус |
|---|------|-----------|----------|:------:|
| A1 | Типовий: покази `[7, 10, 23, 20, 2]`, `logicalSize = 4`, межі `[10; 20]` — відібрані датчики | S1 і S3 у початковому порядку, довжина 2 | збігається | OK |
| A2 | Той самий набір — сума відхилень | `6.0` (3 + 3) | `6.0` | OK |
| A3 | Той самий набір — вхідний масив | порядок і посилання не змінено | не змінено | OK |
| A4 | Мінімальний: `logicalSize = 0` | масив довжини 0, сума `0.0` | збігається | OK |
| A5 | Мінімальний: порожній масив `new Sensor[0]` | масив довжини 0 | довжина 0 | OK |
| A6 | Граничний: покази `[10, 15, 20]`, межі `[10; 20]` (значення на межах допустимі) | масив довжини 0, сума `0.0` | збігається | OK |
| A7 | Граничний: усі відхилення `[1, 2, 30]`, межі `[10; 20]` | 3 датчики в початковому порядку, сума `27.0` (9 + 8 + 10) | збігається | OK |
| A8 | Граничний: `low == high == 5`, покази `[5, 4, 6]` | відібрано E2 і E3, сума `2.0` | збігається | OK |
| A9 | Граничний: ті самі `[7, 10, 23, 20, 2]`, але `logicalSize = 5` | 3 датчики (7, 23, 2), сума `14.0` (3 + 3 + 8) | збігається | OK |

![taskA.png](assets/taskA.png)

**Власний граничний набір:** A6 (усі значення на межах і всередині), A7 (усі елементи поза інтервалом), A8 (вироджений інтервал `low == high`), A9 (елемент на останній позиції масиву входить до відбору лише за більшого розміру).

**Проміжні кроки для нетривіального набору** `[7, 10, 23, 20, 2]`, `logicalSize = 4`, межі `[10; 20]` (фактичний вивід програми):

```
До:    [S1, S2, S3, S4, S5] size=4, межі [10.0; 20.0]
Проміжні кроки:
  прохід 1: index=0, value=7.0, поза діапазоном=true, count=1
  прохід 1: index=1, value=10.0, поза діапазоном=false, count=1
  прохід 1: index=2, value=23.0, поза діапазоном=true, count=2
  прохід 1: index=3, value=20.0, поза діапазоном=false, count=2
  прохід 2: index=0, записано S1, write=1
  прохід 2: index=2, записано S3, write=2
  write=2, result.length=2
Після: [S1, S3], сума відхилень=6.0
```

Після першого проходу `count = 2`, тому створюється масив довжини 2. Під час другого проходу записуються лише ті самі елементи, що були пораховані (`index = 0` і `index = 2`), і `write` після проходу дорівнює `result.length`. Значення `10.0` і `20.0` лежать на межах і не відбираються; п'ятий елемент (`2.0`) розташований за логічним кінцем і не переглядається.

### Протокол перевірки: недопустимі дані

| № | Вхід | Очікувано | Фактично | Статус |
|---|------|-----------|----------|:------:|
| E1 | Помилка: `new Sensor(null, 1.0, true)` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E2 | Помилка: `new Sensor("   ", 1.0, true)` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E3 | Помилка: `new Sensor("A", Double.NaN, true)` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E4 | Помилка: `new Sensor("A", Double.POSITIVE_INFINITY, true)` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E5 | Помилка: `findById(data, -1, "A")` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E6 | Помилка: `findById(data, data.length + 1, "A")` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E7 | Помилка: `findById(null, 0, "A")` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E8 | Помилка: `findById` для `[A, null, C]`, `logicalSize = 3` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E9 | Помилка: `findById` для `[A, null]`, `logicalSize = 2`, збіг `"A"` є, але `null` далі в префіксі | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E10 | Помилка: `avgValid` для `[A, null, C]`, `logicalSize = 3` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E11 | Помилка: `avgValid` для двох справних датчиків із `Double.MAX_VALUE` | `ArithmeticException` | `ArithmeticException` | OK |
| E12 | Помилка (A): `selectOutOfRange` з `low = 20`, `high = 10` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E13 | Помилка (A): `totalDeviation` з `low = 20`, `high = 10` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E14 | Помилка (A): `selectOutOfRange` з `low = NaN` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E15 | Помилка (A): `selectOutOfRange` з `logicalSize = length + 1` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E16 | Помилка (A): `selectOutOfRange(null, 0, 10, 20)` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E17 | Помилка (A): `selectOutOfRange` для `[A, null, C]`, `logicalSize = 3` | `IllegalArgumentException` | `IllegalArgumentException` | OK |
| E18 | Помилка (A): `totalDeviation`, показ `-Double.MAX_VALUE`, `low = high = Double.MAX_VALUE` (переповнення одного відхилення) | `ArithmeticException` | `ArithmeticException` | OK |
| E19 | Помилка (A): `totalDeviation`, два покази `-1e308`, `low = high = 0` (переповнення суми) | `ArithmeticException` | `ArithmeticException` | OK |

![errors.png](assets/errors.png)

Підсумок запуску:

```
Пройдено: 47, помилок: 0
```

![checks_result.png](assets/checks_result.png)

## Висновки

1. Розділено відповідальність між предметним класом, сервісами й кодом запуску. Клас `Sensor` незмінний і перевіряє власний інваріант (непорожній `id`, скінченний показ). Класи `SensorService` та `OutOfRangeService` містять лише статичні методи, не мають прихованого стану й отримують масив із логічним розміром через параметри; `Main` готує дані та виводить результат, а обчислення від виведення відокремлено.
2. Контракт входу перевіряється до проходу масиву допоміжним методом `validateInput` (у кожному сервісі свій): масив не `null`, `0 ≤ logicalSize ≤ length`, у логічній частині немає `null`; для завдання A додатково перевіряються межі інтервалу (скінченні, `low ≤ high`). Комірки після `logicalSize` не переглядаються. Відсутні й недопустимі стани мають визначений результат: відсутній ключ → `null`, відсутність середнього → `NaN`, порожній відбір → масив довжини 0, недопустимий вхід → `IllegalArgumentException` із повідомленням, що називає порушену умову, переповнення → `ArithmeticException`.
3. Завдання A розв'язано відбором за два проходи з єдиним предикатом `isOutOfRange`: перший прохід рахує аварійні покази, другий заповнює масив точної довжини посиланнями на вихідні об'єкти в початковому порядку; суму відхилень обчислює окремий метод із перевіркою переповнення. Вхідний масив і датчики не змінюються. Проміжні кроки виводяться через `StringBuilder` для набору `[7, 10, 23, 20, 2]`. Усі перевірки, включно з власним граничним набором, пройдено: `Пройдено: 47, помилок: 0`.