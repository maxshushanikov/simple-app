package org.simpleapp.testutil

import org.simpleapp.data.model.AppDto
import org.simpleapp.domain.model.AppIcon
import org.simpleapp.domain.model.AppInfo

/** DTO и доменная модель, собранные по одному и тому же правилу: appDto(id).toDomain() == appInfo(id). */
fun appDto(id: String, iconKey: String = AppIcon.VK.name) = AppDto(
    id = id,
    name = "App $id",
    description = "Description of $id",
    category = "Category",
    iconKey = iconKey
)

fun appInfo(id: String, icon: AppIcon = AppIcon.VK) = AppInfo(
    id = id,
    name = "App $id",
    description = "Description of $id",
    category = "Category",
    icon = icon
)

fun appDtos(count: Int): List<AppDto> = (1..count).map { appDto("app$it") }

fun appInfos(count: Int): List<AppInfo> = (1..count).map { appInfo("app$it") }
