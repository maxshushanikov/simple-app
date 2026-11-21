package org.simpleapp.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.simpleapp.data.model.AppDto
import org.simpleapp.domain.model.AppIcon
import org.simpleapp.domain.model.AppInfo

class AppMapperTest {

    // ---------- DTO -> Domain ----------

    @Test
    fun toDomain_mapsAllFields() {
        val dto = AppDto(
            id = "music",
            name = "Яндекс Музыка",
            description = "Музыка и подкасты",
            category = "Музыка",
            iconKey = "MUSIC"
        )

        assertEquals(
            AppInfo(
                id = "music",
                name = "Яндекс Музыка",
                description = "Музыка и подкасты",
                category = "Музыка",
                icon = AppIcon.MUSIC
            ),
            dto.toDomain()
        )
    }

    @Test
    fun toDomain_mapsEveryIconKeyToMatchingIcon() {
        AppIcon.entries.forEach { icon ->
            val dto = AppDto("id", "name", "description", "category", iconKey = icon.name)

            assertEquals(icon, dto.toDomain().icon)
        }
    }

    @Test
    fun toDomain_throwsForUnknownIconKey() {
        val dto = AppDto("app", "App", "Description", "Category", iconKey = "UNKNOWN")

        assertThrows(IllegalArgumentException::class.java) { dto.toDomain() }
    }

    @Test
    fun toDomain_throwsForIconKeyInWrongCase() {
        val dto = AppDto("app", "App", "Description", "Category", iconKey = "vk")

        assertThrows(IllegalArgumentException::class.java) { dto.toDomain() }
    }

    @Test
    fun toDomain_throwsForEmptyIconKey() {
        val dto = AppDto("app", "App", "Description", "Category", iconKey = "")

        assertThrows(IllegalArgumentException::class.java) { dto.toDomain() }
    }

    @Test
    fun toDomain_doesNotChangeTextFields() {
        val dto = AppDto(
            id = "  id with spaces  ",
            name = "",
            description = "Строка\nс переносом и эмодзи 🚀",
            category = " Категория ",
            iconKey = "VK"
        )

        val app = dto.toDomain()

        assertEquals("  id with spaces  ", app.id)
        assertEquals("", app.name)
        assertEquals("Строка\nс переносом и эмодзи 🚀", app.description)
        assertEquals(" Категория ", app.category)
    }

    @Test
    fun toDomain_mapsListKeepingOrder() {
        val dtos = listOf(
            AppDto("1", "One", "d", "c", "VK"),
            AppDto("2", "Two", "d", "c", "MAIL"),
            AppDto("3", "Three", "d", "c", "MAPS")
        )

        val apps = dtos.map { it.toDomain() }

        assertEquals(listOf("1", "2", "3"), apps.map { it.id })
        assertEquals(listOf(AppIcon.VK, AppIcon.MAIL, AppIcon.MAPS), apps.map { it.icon })
    }

    // ---------- Domain -> DTO ----------

    @Test
    fun toDto_mapsAllFields() {
        val app = AppInfo(
            id = "telegram",
            name = "Telegram",
            description = "Быстрые и безопасные сообщения",
            category = "Общение",
            icon = AppIcon.TELEGRAM
        )

        assertEquals(
            AppDto(
                id = "telegram",
                name = "Telegram",
                description = "Быстрые и безопасные сообщения",
                category = "Общение",
                iconKey = "TELEGRAM"
            ),
            app.toDto()
        )
    }

    @Test
    fun toDto_usesIconNameAsIconKey() {
        AppIcon.entries.forEach { icon ->
            val app = AppInfo("id", "name", "description", "category", icon)

            assertEquals(icon.name, app.toDto().iconKey)
        }
    }

    @Test
    fun toDto_doesNotChangeTextFields() {
        val app = AppInfo(
            id = "  id  ",
            name = "",
            description = "Строка\nс переносом",
            category = " Категория ",
            icon = AppIcon.CALENDAR
        )

        val dto = app.toDto()

        assertEquals("  id  ", dto.id)
        assertEquals("", dto.name)
        assertEquals("Строка\nс переносом", dto.description)
        assertEquals(" Категория ", dto.category)
    }

    @Test
    fun toDto_mapsListKeepingOrder() {
        val apps = listOf(
            AppInfo("1", "One", "d", "c", AppIcon.SBER),
            AppInfo("2", "Two", "d", "c", AppIcon.MUSIC)
        )

        val dtos = apps.map { it.toDto() }

        assertEquals(listOf("1", "2"), dtos.map { it.id })
        assertEquals(listOf("SBER", "MUSIC"), dtos.map { it.iconKey })
    }

    // ---------- туда и обратно ----------

    @Test
    fun roundTrip_domainToDtoAndBackGivesSameDomainModel() {
        AppIcon.entries.forEach { icon ->
            val app = AppInfo("id-$icon", "Name", "Description", "Category", icon)

            assertEquals(app, app.toDto().toDomain())
        }
    }

    @Test
    fun roundTrip_dtoToDomainAndBackGivesSameDto() {
        val dto = AppDto("kinopoisk", "Кинопоиск", "Фильмы и сериалы", "Развлечения", "KINOPOISK")

        assertEquals(dto, dto.toDomain().toDto())
    }
}
