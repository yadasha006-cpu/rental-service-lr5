# Сервис аренды недвижимости

Лабораторная работа №5, вариант 14. Проект продолжается из ЛР №4: Maven, JUnit 5, Jenkinsfile и Git.

## Что добавлено

- Статический анализ: `checkstyle.xml` и плагин `maven-checkstyle-plugin` 3.6.0. Команда `mvn checkstyle:check`.
- Журналирование: SLF4J 2.0.16 и Logback 1.5.16. Настройка вывода — `src/main/resources/logback.xml`.
- Сообщения в `RentalService`: INFO при запросе и успешном бронировании, WARN если объект уже забронирован, ERROR если номер договора уже существует.
- В `Jenkinsfile` этап `Static Analysis` стоит между Build и Test.

## Проверка до Git

```powershell
mvn compile
mvn test
mvn package
mvn checkstyle:check
java -jar target\rental-service-1.0-SNAPSHOT.jar
```

`mvn test` и `java -jar` печатают INFO, WARN и ERROR. Checkstyle на текущем коде завершается с `You have 0 Checkstyle violations`.

## Правила Checkstyle

| Правило | Что проверяет |
| --- | --- |
| LineLength 120 | строка не длиннее 120 символов |
| NeedBraces | у if, for и while есть фигурные скобки |
| AvoidStarImport | нет импорта со звёздочкой |
| UnusedImports | нет неиспользуемых импортов |
| TypeName, MethodName, ParameterName, LocalVariableName | имена по соглашению Java |
| OneStatementPerLine | один оператор в строке |
| EmptyCatchBlock | пустой catch запрещён |

Локальный эксперимент: комментарий длиннее 120 символов в `RentalService.java`, строка 87, правило `LineLength` (найдено 134 символа). `mvn checkstyle:check` завершился с BUILD FAILURE. Строка удалена, повторный запуск дал 0 нарушений. Для Jenkins этот эксперимент нужно повторить отдельным commit после первого push.
ывапролд апролдж
fghjkl;' fghgjkl;E