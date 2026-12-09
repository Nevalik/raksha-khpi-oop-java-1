# Ракша Вадим КН-925А

## Збірка та запуск

```bash
mvn clean package
java -cp target/classes ua.khpi.oop1.lab14.Main
```

Програма читає команди зі стандартного вводу до `exit` або кінця вводу. Команди: `convert C F <значення>`, `convert F C <значення>`, `help`.

Сценарний запуск із файлу:
```bash
java -cp target/classes ua.khpi.oop1.lab14.Main < docs/lab14/scenario.txt
```

У PowerShell:
```powershell
Get-Content docs/lab14/scenario.txt | java -cp target/classes ua.khpi.oop1.lab14.Main
```

Демонстрація поглибленого рівня A (табличний звіт змінної ширини):
```bash
java -cp target/classes ua.khpi.oop1.lab14.TableDemo
```

## Генерація Javadoc

```bash
javadoc -encoding UTF-8 -package -sourcepath src/main/java -d docs/api -subpackages ua.khpi.oop1.lab14
```

Результат з'являється в `docs/api/`; відкрийте `docs/api/index.html` у браузері. Код лабораторної роботи розкладено по підпакетах `model`, `service` і `ui`, тому замість одного пакета передається `-subpackages`: інакше `javadoc` опише лише `Main` і `TableDemo`. Каталог `docs/api/` згенерований, його додано до `.gitignore` і до Git не потрапляє.

## Звіти з лабораторних робіт

1. [Звіт лабораторної роботи №1](docs/lab01/REPORT.md)
2. [Звіт лабораторної роботи №2](docs/lab02/REPORT.md)
3. [Звіт лабораторної роботи №3](docs/lab03/REPORT.md)
4. [Звіт лабораторної роботи №4](docs/lab04/REPORT.md)
5. [Звіт лабораторної роботи №5](docs/lab05/REPORT.md)
6. [Звіт лабораторної роботи №6](docs/lab06/REPORT.md)
7. [Звіт лабораторної роботи №7](docs/lab07/REPORT.md)
8. [Звіт лабораторної роботи №8](docs/lab08/REPORT.md)
9. [Звіт лабораторної роботи №9](docs/lab09/REPORT.md)
10. [Звіт лабораторної роботи №10](docs/lab10/REPORT.md)
11. [Звіт лабораторної роботи №11](docs/lab11/REPORT.md)
12. [Звіт лабораторної роботи №12](docs/lab12/REPORT.md)
13. [Звіт лабораторної роботи №13](docs/lab13/REPORT.md)
14. [Звіт лабораторної роботи №14](docs/lab14/REPORT.md)