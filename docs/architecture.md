# Архитектура

| Пакет | Ответственность |
|---|---|
| `presentation` | Compose-экраны, ViewModel, состояния, навигация |
| `domain` | Модели, интерфейсы репозиториев, use case |
| `data` | DTO, локальный каталог, Room, мапперы, реализации репозиториев |
| DI | Отдельного пакета `di` нет: его роль выполняет [AppContainer](../app/src/main/java/org/simpleapp/AppContainer.kt) |

## Откуда карточка берёт данные
1. [AppCatalogLocalDataSource](../app/src/main/java/org/simpleapp/data/source/AppCatalogLocalDataSource.kt) — список в коде (сеть не используется).
2. `AppCatalogRepositoryImpl` преобразует DTO в `AppInfo`.
3. [AppDetailsViewModel](../app/src/main/java/org/simpleapp/presentation/appdetails/AppDetailsViewModel.kt) сразу берёт приложение через `GetAppByIdUseCase`, затем подписывается на `ObserveAppDetailsUseCase`.
4. [AppDetailsRepositoryImpl](../app/src/main/java/org/simpleapp/data/repository/AppDetailsRepositoryImpl.kt) читает Room (wishlist) и добавляет снимки из каталога: в БД их нет.

## Как Compose узнаёт об изменениях
ViewModel меняет `MutableStateFlow`, [AppDetailsScreen](../app/src/main/java/org/simpleapp/presentation/appdetails/AppDetailsScreen.kt) читает его через `collectAsStateWithLifecycle()`, и зависящие от состояния функции перерисовываются.

## Зависимости ViewModel
[AppNavHost](../app/src/main/java/org/simpleapp/presentation/AppNavHost.kt) получает репозитории из `AppContainer`:

```kotlin
viewModel(key = appId, factory = AppDetailsViewModel.factory(appId, repository, appDetailsRepository))
```
Use case ViewModel создаёт сама из переданных репозиториев.

## Снимки
Пути к файлам в `assets/screenshots`. Просмотр — [ScreenshotViewer](../app/src/main/java/org/simpleapp/presentation/appdetails/ScreenshotViewer.kt); номер открытого снимка хранится в `rememberSaveable`.
