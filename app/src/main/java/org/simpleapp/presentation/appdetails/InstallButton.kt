package org.simpleapp.presentation.appdetails

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.simpleapp.R

@Composable
fun InstallButton(
    installState: InstallState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (installState is InstallState.Installing) {
            LinearProgressIndicator(
                progress = { installState.progress / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = colorResource(R.color.app_accent),
                trackColor = colorResource(R.color.app_surface_variant)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.install_progress, installState.progress),
                style = MaterialTheme.typography.labelMedium,
                color = colorResource(R.color.app_text_secondary)
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick = onClick,
            enabled = installState !is InstallState.Installed,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.app_accent)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = stringResource(
                    when (installState) {
                        InstallState.NotInstalled -> R.string.install
                        is InstallState.Installing -> R.string.install_cancel
                        InstallState.Installed -> R.string.install_installed
                    }
                )
            )
        }
    }
}
