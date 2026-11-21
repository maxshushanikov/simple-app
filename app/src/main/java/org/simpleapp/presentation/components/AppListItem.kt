package org.simpleapp.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.simpleapp.R
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.presentation.resources.backgroundColorResource
import org.simpleapp.presentation.resources.drawableResource

@Composable
fun AppListItem(
    app: AppInfo,
    onClick: (() -> Unit)? = null,
    rating: Float? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(dimensionResource(R.dimen.app_card_corner_radius)),
        colors = CardDefaults.cardColors(
            containerColor = colorResource(R.color.app_surface)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.app_card_elevation)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.app_card_content_padding)),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.app_icon_size))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.app_icon_corner_radius)))
                    .background(colorResource(app.icon.backgroundColorResource())),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(app.icon.drawableResource()),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(dimensionResource(R.dimen.app_icon_inner_padding))
                )
            }
            Spacer(
                modifier = Modifier.width(
                    dimensionResource(R.dimen.app_icon_content_spacing)
                )
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = app.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colorResource(R.color.app_text_primary),
                        modifier = Modifier.weight(1f)
                    )
                    if (rating != null) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = colorResource(R.color.app_rating_star),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = stringResource(R.string.rating_value, rating),
                            style = MaterialTheme.typography.labelMedium,
                            color = colorResource(R.color.app_text_secondary)
                        )
                    }
                }
                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.app_name_description_spacing)
                    )
                )
                Text(
                    text = app.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorResource(R.color.app_text_secondary)
                )
                Spacer(
                    modifier = Modifier.height(
                        dimensionResource(R.dimen.app_description_category_spacing)
                    )
                )
                Surface(
                    shape = CircleShape,
                    color = colorResource(R.color.app_surface_variant)
                ) {
                    Text(
                        text = app.category,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.app_category_horizontal_padding),
                            vertical = dimensionResource(R.dimen.app_category_vertical_padding)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = colorResource(R.color.app_accent)
                    )
                }
            }
        }
    }
}
