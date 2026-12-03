package org.simpleapp.data.mapper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.simpleapp.data.local.AppDetailsEntity
import org.simpleapp.domain.model.AppIcon
import org.simpleapp.domain.model.AppInfo

class AppDetailsEntityMapperTest {

    @Test
    fun toDomain_mapsAllFieldsIncludingWishlist() {
        val entity = AppDetailsEntity("music", "Музыка", "Описание", "Музыка", "MUSIC", isInWishlist = true)

        assertEquals(
            AppInfo("music", "Музыка", "Описание", "Музыка", AppIcon.MUSIC, isInWishlist = true),
            entity.toDomain()
        )
    }

    @Test
    fun toEntity_mapsAllFieldsIncludingWishlist() {
        val app = AppInfo("mail", "Почта", "Описание", "Полезное", AppIcon.MAIL, isInWishlist = true)

        assertEquals(
            AppDetailsEntity("mail", "Почта", "Описание", "Полезное", "MAIL", isInWishlist = true),
            app.toEntity()
        )
    }

    @Test
    fun wishlistDefaultsToFalse() {
        assertFalse(AppInfo("id", "n", "d", "c", AppIcon.VK).isInWishlist)
        assertFalse(AppDetailsEntity("id", "n", "d", "c", "VK").isInWishlist)
    }

    @Test
    fun roundTrip_entityToDomainAndBackKeepsEntity() {
        AppIcon.entries.forEach { icon ->
            val entity = AppDetailsEntity("id-$icon", "n", "d", "c", icon.name, isInWishlist = true)

            assertEquals(entity, entity.toDomain().toEntity())
        }
    }

    @Test
    fun roundTrip_domainToEntityAndBackKeepsWishlistFlag() {
        listOf(true, false).forEach { flag ->
            val app = AppInfo("id", "n", "d", "c", AppIcon.SBER, isInWishlist = flag)

            assertEquals(flag, app.toEntity().toDomain().isInWishlist)
        }
    }

    @Test
    fun toDomain_throwsForUnknownIconKey() {
        val entity = AppDetailsEntity("id", "n", "d", "c", "UNKNOWN")

        assertThrows(IllegalArgumentException::class.java) { entity.toDomain() }
    }

    @Test
    fun dtoMapping_doesNotMarkAppAsInWishlist() {
        val app = org.simpleapp.data.model.AppDto("id", "n", "d", "c", "VK").toDomain()

        assertFalse(app.isInWishlist)
        assertTrue(app.copy(isInWishlist = true).isInWishlist)
    }
}
