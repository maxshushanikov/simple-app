package org.simpleapp.data.mapper

import org.simpleapp.data.local.AppDetailsEntity
import org.simpleapp.domain.model.AppIcon
import org.simpleapp.domain.model.AppInfo

fun AppDetailsEntity.toDomain(): AppInfo = AppInfo(
    id = id,
    name = name,
    description = description,
    category = category,
    icon = AppIcon.valueOf(iconKey),
    isInWishlist = isInWishlist
)

fun AppInfo.toEntity(): AppDetailsEntity = AppDetailsEntity(
    id = id,
    name = name,
    description = description,
    category = category,
    iconKey = icon.name,
    isInWishlist = isInWishlist
)
