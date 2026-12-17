package me.alexandervortex.shelfie.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import me.alexandervortex.shelfie.R
import me.alexandervortex.shelfie.core.ui.ext.getColors
import me.alexandervortex.shelfie.feature.settings.model.ThemeValue
import me.alexandervortex.shelfie.feature.settings.model.next
import me.alexandervortex.shelfie.feature.settings.model.prev
import me.alexandervortex.shelfie.feature.settings.component.SettingsItemUI
import me.alexandervortex.shelfie.core.ui.component.TitleUI
import me.alexandervortex.shelfie.core.ui.preview.CombinedPreviews
import me.alexandervortex.shelfie.core.ui.theme.SHAPE_L

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel?,
) {
    Column(
        modifier = Modifier
            .clip(SHAPE_L)
            .background(getColors().background)
            .padding(horizontal = 16.dp)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val fontSize = LocalAppSettings.fontSize.current
        Spacer(Modifier.size(16.dp))
        TitleUI(
            modifier = Modifier.padding(bottom = 32.dp),
            text = AnnotatedString(stringResource(R.string.settings_title))
        )
        SettingsItemUI(
            stringResource(R.string.settings_font_size),
            value = fontSize.toString(),
            onDecrease = {
                viewModel?.onIntent(SettingsIntent.ChangeFont(fontSize - 2))
            },
            onIncrease = {
                viewModel?.onIntent(SettingsIntent.ChangeFont(fontSize + 2))
            },
            onReset = {
                viewModel?.onIntent(SettingsIntent.ChangeFont())
            }
        )
        Spacer(Modifier.size(16.dp))
        val lineHeight = LocalAppSettings.lineHeight.current
        SettingsItemUI(
            stringResource(R.string.settings_line_height),
            value = lineHeight.toString(),
            onDecrease = {
                viewModel?.onIntent(SettingsIntent.ChangeLineHeight(lineHeight - 0.25f))
            },
            onIncrease = {
                viewModel?.onIntent(SettingsIntent.ChangeLineHeight(lineHeight + 0.25f))
            },
            onReset = {
                viewModel?.onIntent(SettingsIntent.ChangeLineHeight())
            }
        )
        Spacer(Modifier.size(16.dp))
        val padding = LocalAppSettings.padding.current
        SettingsItemUI(
            title = stringResource(R.string.settings_paddings),
            value = padding.toString(),
            onDecrease = {
                viewModel?.onIntent(SettingsIntent.ChangePadding(padding - 2))
            },
            onIncrease = {
                viewModel?.onIntent(SettingsIntent.ChangePadding(padding + 2))
            },
            onReset = {
                viewModel?.onIntent(SettingsIntent.ChangePadding())
            }
        )
        Spacer(Modifier.size(16.dp))
        val themeValue = LocalAppSettings.theme.current
        val theme = ThemeValue.fromValue(themeValue)
        SettingsItemUI(
            title = stringResource(R.string.settings_theme),
            value = stringResource(ThemeValue.fromValue(themeValue).textResId),
            onDecrease = {
                viewModel?.onIntent(SettingsIntent.ChangeTheme(theme.prev()))
            },
            onIncrease = {
                viewModel?.onIntent(SettingsIntent.ChangeTheme(theme.next()))
            },
            onReset = {
                viewModel?.onIntent(SettingsIntent.ChangeTheme())
            }
        )
        Spacer(Modifier.size(16.dp))
    }
}

@CombinedPreviews
@Composable
private fun SettingsPreview() {
    CombinedPreviews {
        SettingsScreen(null)
    }
}
