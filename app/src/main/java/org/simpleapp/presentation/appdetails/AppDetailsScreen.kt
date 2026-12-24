package org.simpleapp.presentation.appdetails

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.simpleapp.R
import org.simpleapp.domain.model.AppInfo
import org.simpleapp.presentation.resources.backgroundColorResource
import org.simpleapp.presentation.resources.drawableResource


@Composable
fun AppDetailsScreen(
    viewModel: AppDetailsViewModel,
    onBackClick: () -> Unit,
    onShowcaseAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        is AppDetailsState.Content -> AppDetailsContent(
            content = current,
            onBackClick = onBackClick,
            onInstallClick = viewModel::onInstallClick,
            onWishlistClick = viewModel::toggleWishlist,
            onShowcaseAppClick = onShowcaseAppClick,
            modifier = modifier
        )

        AppDetailsState.Error -> AppDetailsError(modifier = modifier)

        AppDetailsState.NotFound -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDetailsContent(
    content: AppDetailsState.Content,
    onBackClick: () -> Unit,
    onInstallClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onShowcaseAppClick: (AppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    val app = content.app

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = colorResource(R.color.app_background),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = app.name,
                        color = colorResource(R.color.app_on_accent)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colorResource(R.color.app_on_accent)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onWishlistClick) {
                        Icon(
                            imageVector = if (content.isInWishlist) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Filled.FavoriteBorder
                            },
                            contentDescription = stringResource(
                                if (content.isInWishlist) {
                                    R.string.wishlist_remove
                                } else {
                                    R.string.wishlist_add
                                }
                            ),
                            tint = colorResource(R.color.app_on_accent)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorResource(R.color.app_accent)
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            AppDetailsHeader(app = app)

            Spacer(modifier = Modifier.height(16.dp))

            InstallButton(
                installState = content.installState,
                onClick = onInstallClick,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.catalog_content_horizontal_padding)
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            ScreenshotGallery(screenshots = app.screenshots)

            Spacer(modifier = Modifier.height(24.dp))

            ShowcaseBlock(
                apps = content.showcaseApps,
                onAppClick = onShowcaseAppClick,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun AppDetailsError(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.app_background)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.app_details_error),
            style = MaterialTheme.typography.bodyLarge,
            color = colorResource(R.color.app_text_secondary)
        )
    }
}

@Composable
private fun AppDetailsHeader(
    app: AppInfo,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.catalog_content_horizontal_padding),
                vertical = 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(colorResource(app.icon.backgroundColorResource())),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(app.icon.drawableResource()),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = app.category,
                style = MaterialTheme.typography.labelMedium,
                color = colorResource(R.color.app_accent)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = app.name,
                style = MaterialTheme.typography.headlineSmall,
                color = colorResource(R.color.app_text_primary)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = app.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colorResource(R.color.app_text_secondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = CircleShape,
                color = colorResource(R.color.app_surface_variant)
            ) {
                Text(
                    text = app.category,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorResource(R.color.app_accent)
                )
            }
        }
    }
}
