# Правила для агента

Устройство проекта: [docs/architecture.md](docs/architecture.md).

## Стиль
- Kotlin, Jetpack Compose, MVVM; слои presentation / domain / data.
- Строки — только в `res/values/strings.xml`.
- `domain` не зависит от Android, `data` и `presentation`.
- Версии библиотек — в `gradle/libs.versions.toml`. Новые зависимости — только после согласования.

## Коммиты
- `тип: краткое описание` (`feat`, `fix`, `docs`, `test`, `refactor`), одно логическое изменение на коммит.
- Не коммитить `build/`, `local.properties`. Не пушить без разрешения.

## Проверка изменений
1. Сборка: `./gradlew assembleDebug`
2. Модульные тесты: `./gradlew testDebugUnitTest`
3. Эмулятор (телефон и планшет): `./gradlew installDebug`, затем `adb shell am start -n org.simpleapp/.MainActivity`
4. Снимок экрана: `adb exec-out screencap -p > screen.png`
5. В отчёте указать, что проверено, а что нет.
