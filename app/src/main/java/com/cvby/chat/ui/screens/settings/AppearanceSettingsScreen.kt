package com.cvby.chat.ui.screens.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowLeft
import compose.icons.feathericons.Type
import compose.icons.feathericons.MessageSquare
import compose.icons.feathericons.RotateCcw
import com.cvby.chat.R
import com.cvby.chat.data.Appearance
import com.cvby.chat.data.AppearanceSettings
import com.cvby.chat.data.SharedPrefStore
import com.cvby.chat.data.THEME_MODE_DARK
import com.cvby.chat.data.THEME_MODE_LIGHT
import com.cvby.chat.data.THEME_MODE_SYSTEM
import com.cvby.chat.ui.components.SettingsSection
import com.cvby.chat.ui.components.SettingsSliderRow
import com.cvby.chat.ui.components.SettingsSwitchRow
import org.koin.core.context.GlobalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(onBackClicked: () -> Unit) {
    val store: SharedPrefStore = remember { GlobalContext.get().get<SharedPrefStore>() }
    val context = LocalContext.current

    var themeMode by remember { mutableStateOf(Appearance.settings.themeMode) }
    var dynamicColor by remember { mutableStateOf(Appearance.settings.dynamicColor) }
    var fontScale by remember { mutableStateOf(Appearance.settings.fontScale) }
    var showStats by remember { mutableStateOf(Appearance.settings.showStats) }
    var showAvatar by remember { mutableStateOf(Appearance.settings.showAvatar) }
    var codeWrap by remember { mutableStateOf(Appearance.settings.codeWrap) }

    // Persist and apply immediately, so the user sees the effect right away
    fun apply(settings: AppearanceSettings) {
        themeMode = settings.themeMode
        dynamicColor = settings.dynamicColor
        fontScale = settings.fontScale
        showStats = settings.showStats
        showAvatar = settings.showAvatar
        codeWrap = settings.codeWrap
        store.saveAppearanceSettings(settings)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                title = { Text(stringResource(R.string.appearance_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(
                            FeatherIcons.ArrowLeft,
                            contentDescription = stringResource(R.string.button_text_back),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { paddings ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(paddings)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp)
        ) {
            SettingsSection(
                title = stringResource(R.string.appearance_section_theme),
                icon = Icons.Default.Palette,
            ) {
                Text(
                    text = stringResource(R.string.appearance_theme_mode),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(start = 4.dp, bottom = 6.dp),
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    val options =
                        listOf(
                            THEME_MODE_SYSTEM to R.string.appearance_theme_system,
                            THEME_MODE_LIGHT to R.string.appearance_theme_light,
                            THEME_MODE_DARK to R.string.appearance_theme_dark,
                        )
                    options.forEachIndexed { index, (mode, labelRes) ->
                        SegmentedButton(
                            selected = themeMode == mode,
                            onClick = {
                                apply(
                                    AppearanceSettings(
                                        themeMode = mode,
                                        dynamicColor = dynamicColor,
                                        fontScale = fontScale,
                                        showStats = showStats,
                                        showAvatar = showAvatar,
                                        codeWrap = codeWrap,
                                    )
                                )
                            },
                            shape = SegmentedButtonDefaults.itemShape(index, options.size),
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_dynamic_color),
                    description = stringResource(R.string.appearance_dynamic_color_desc),
                    checked = dynamicColor,
                    onCheckedChange = { checked ->
                        apply(
                            AppearanceSettings(
                                themeMode = themeMode,
                                dynamicColor = checked,
                                fontScale = fontScale,
                                showStats = showStats,
                                showAvatar = showAvatar,
                                codeWrap = codeWrap,
                            )
                        )
                    },
                )
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_text),
                icon = FeatherIcons.Type,
            ) {
                SettingsSliderRow(
                    title = stringResource(R.string.appearance_font_scale),
                    description = stringResource(R.string.appearance_font_scale_desc),
                    value = fontScale,
                    valueRange = 0.8f..1.4f,
                    steps = 11,
                    valueText = "%.0f%%".format(fontScale * 100f),
                    onValueChange = { value ->
                        val rounded = (Math.round(value * 20f) / 20f)
                        apply(
                            AppearanceSettings(
                                themeMode = themeMode,
                                dynamicColor = dynamicColor,
                                fontScale = rounded,
                                showStats = showStats,
                                showAvatar = showAvatar,
                                codeWrap = codeWrap,
                            )
                        )
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_code_wrap),
                    description = stringResource(R.string.appearance_code_wrap_desc),
                    checked = codeWrap,
                    onCheckedChange = { checked ->
                        apply(
                            AppearanceSettings(
                                themeMode = themeMode,
                                dynamicColor = dynamicColor,
                                fontScale = fontScale,
                                showStats = showStats,
                                showAvatar = showAvatar,
                                codeWrap = checked,
                            )
                        )
                    },
                )
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_chat),
                icon = FeatherIcons.MessageSquare,
            ) {
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_show_stats),
                    description = stringResource(R.string.appearance_show_stats_desc),
                    checked = showStats,
                    onCheckedChange = { checked ->
                        apply(
                            AppearanceSettings(
                                themeMode = themeMode,
                                dynamicColor = dynamicColor,
                                fontScale = fontScale,
                                showStats = checked,
                                showAvatar = showAvatar,
                                codeWrap = codeWrap,
                            )
                        )
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_show_avatar),
                    description = stringResource(R.string.appearance_show_avatar_desc),
                    checked = showAvatar,
                    onCheckedChange = { checked ->
                        apply(
                            AppearanceSettings(
                                themeMode = themeMode,
                                dynamicColor = dynamicColor,
                                fontScale = fontScale,
                                showStats = showStats,
                                showAvatar = checked,
                                codeWrap = codeWrap,
                            )
                        )
                    },
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(4.dp))
            OutlinedButton(
                onClick = {
                    apply(AppearanceSettings())
                    Toast.makeText(
                            context,
                            context.getString(R.string.appearance_reset_toast),
                            Toast.LENGTH_SHORT,
                        )
                        .show()
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Icon(
                    FeatherIcons.RotateCcw,
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                )
                Text(stringResource(R.string.appearance_reset))
            }
        }
    }
}
