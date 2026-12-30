package com.mla.ui.settings.pages

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mla.ui.components.LocalSnackbarController
import com.mla.ui.settings.components.OpenSettingsSectionHeader
import com.mla.ui.settings.components.SettingsScaffold
import com.mla.ui.theme.Dimens
import com.mla.ui.tv.TvCompanionPanel

@Composable
fun TvCompanionSettingsPage(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarController = LocalSnackbarController.current

    SettingsScaffold(
        title = "mla TV",
        onBack = onBack,
        modifier = modifier
    ) { _ ->
        OpenSettingsSectionHeader(title = "TV Companion & Remote")

        Spacer(modifier = Modifier.height(Dimens.spacing12))

        TvCompanionPanel(
            onShowMessage = { msg -> snackbarController.show(msg) }
        )

        Spacer(modifier = Modifier.height(Dimens.spacing24))
    }
}
