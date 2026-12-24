package org.simpleapp.data.source

import kotlinx.coroutines.delay
import org.simpleapp.data.model.AppDto

class AppCatalogLocalDataSource : AppCatalogDataSource {
    override fun getApps(): List<AppDto> = listOf(
        AppDto(
            id = "vk",
            name = "VK",
            description = "Общайтесь с друзьями и делитесь моментами",
            category = "Общение",
            iconKey = "VK",
            screenshots = listOf("screenshots/vk_1.png", "screenshots/vk_2.png", "screenshots/vk_3.png", "screenshots/vk_4.png")
        ),
        AppDto(
            id = "music",
            name = "Яндекс Музыка",
            description = "Музыка и подкасты для любого настроения",
            category = "Музыка",
            iconKey = "MUSIC",
            screenshots = listOf("screenshots/music_1.png", "screenshots/music_2.png", "screenshots/music_3.png")
        ),
        AppDto(
            id = "telegram",
            name = "Telegram",
            description = "Быстрые и безопасные сообщения",
            category = "Общение",
            iconKey = "TELEGRAM",
            screenshots = listOf("screenshots/telegram_1.png")
        ),
        AppDto(
            id = "kinopoisk",
            name = "Кинопоиск",
            description = "Фильмы, сериалы и новые впечатления",
            category = "Развлечения",
            iconKey = "KINOPOISK"
        ),
        AppDto(
            id = "maps",
            name = "Яндекс Карты",
            description = "Находите места и стройте маршруты",
            category = "Путешествия",
            iconKey = "MAPS"
        ),
        AppDto(
            id = "mail",
            name = "Почта",
            description = "Все ваши письма в одном месте",
            category = "Полезное",
            iconKey = "MAIL"
        ),
        AppDto(
            id = "sber",
            name = "СберБанк Онлайн",
            description = "Управляйте финансами и платежами",
            category = "Финансы",
            iconKey = "SBER"
        ),
        AppDto(
            id = "calendar",
            name = "Мой календарь",
            description = "Планы и важные даты всегда под рукой",
            category = "Полезное",
            iconKey = "CALENDAR"
        ),
        AppDto(
            id = "vk_music",
            name = "VK Музыка",
            description = "Музыка, подкасты и плейлисты VK",
            category = "Музыка",
            iconKey = "MUSIC"
        ),
        AppDto(
            id = "bank",
            name = "Мой банк",
            description = "Карты, переводы и накопления",
            category = "Финансы",
            iconKey = "SBER"
        ),
        AppDto(
            id = "player",
            name = "Видеоплеер",
            description = "Смотрите видео в любом формате",
            category = "Развлечения",
            iconKey = "KINOPOISK"
        ),
        AppDto(
            id = "notes",
            name = "Заметки",
            description = "Быстрые записи и списки дел",
            category = "Полезное",
            iconKey = "CALENDAR"
        )
    )

    /** Эмуляция сетевого запроса рейтинга приложения. */
    override suspend fun getRating(id: String): Float {
        delay(RATING_DELAY_MS)
        return (30..50).random() / 10f
    }

    private companion object {
        const val RATING_DELAY_MS = 1500L
    }
}
