package com.cvby.chat.ui.screens.settings

import android.graphics.BitmapFactory
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import compose.icons.FeatherIcons
import compose.icons.feathericons.ArrowLeft
import compose.icons.feathericons.MessageSquare
import compose.icons.feathericons.RotateCcw
import compose.icons.feathericons.Type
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.context.GlobalContext
import java.io.File

/**
 * Copies the image picked by the user into the app's private storage, so that the wallpaper
 * keeps working after the temporary permission granted to the picked [Uri] expires.
 */
/**
 * Copies a picked image into the app's private storage under [subDir]. Older files in that
 * directory are removed so that only the newest one is kept.
 */
private fun copyImageToAppStorage(
    context: Context,
    uri: Uri,
    subDir: String,
    prefix: String,
): String? {
    return try {
        val dir = File(context.filesDir, subDir)
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, prefix + System.currentTimeMillis() + ".img")
        val input = context.contentResolver.openInputStream(uri)
        if (input == null) {
            null
        } else {
            input.use { source ->
                target.outputStream().use { sink -> source.copyTo(sink) }
            }
            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != target.absolutePath) file.delete()
            }
            target.absolutePath
        }
    } catch (e: Exception) {
        null
    }
}

private fun copyWallpaperToAppStorage(context: Context, uri: Uri): String? {
    return try {
        val dir = File(context.filesDir, "wallpapers")
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, "wallpaper_${System.currentTimeMillis()}.img")
        val input = context.contentResolver.openInputStream(uri)
        if (input == null) {
            null
        } else {
            input.use { source ->
                target.outputStream().use { sink -> source.copyTo(sink) }
            }
            // Remove older wallpapers, only the newest one is kept
            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != target.absolutePath) file.delete()
            }
            target.absolutePath
        }
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(onBackClicked: () -> Unit) {
    val store: SharedPrefStore = remember { GlobalContext.get().get<SharedPrefStore>() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(Appearance.settings) }

    // Persist and apply immediately, so the user sees the effect right away
    fun apply(newSettings: AppearanceSettings) {
        settings = newSettings
        store.saveAppearanceSettings(newSettings)
    }

    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                scope.launch {
                    val path = withContext(Dispatchers.IO) { copyWallpaperToAppStorage(context, uri) }
                    if (path != null) {
                        apply(settings.copy(wallpaperPath = path))
                    } else {
                        Toast.makeText(
                                context,
                                context.getString(R.string.appearance_wallpaper_failed),
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    }
                }
            }
        }

    val pickAvatarLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                scope.launch {
                    val path =
                        withContext(Dispatchers.IO) {
                            copyImageToAppStorage(context, uri, "avatars", "avatar_")
                        }
                    if (path != null) {
                        apply(settings.copy(assistantAvatarImage = path))
                    } else {
                        Toast.makeText(
                                context,
                                context.getString(R.string.appearance_wallpaper_failed),
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    }
                }
            }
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
                            selected = settings.themeMode == mode,
                            onClick = { apply(settings.copy(themeMode = mode)) },
                            shape = SegmentedButtonDefaults.itemShape(index, options.size),
                            label = { Text(stringResource(labelRes)) },
                        )
                    }
                }
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_dynamic_color),
                    description = stringResource(R.string.appearance_dynamic_color_desc),
                    checked = settings.dynamicColor,
                    onCheckedChange = { checked -> apply(settings.copy(dynamicColor = checked)) },
                )
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_text),
                icon = FeatherIcons.Type,
            ) {
                SettingsSliderRow(
                    title = stringResource(R.string.appearance_font_scale),
                    description = stringResource(R.string.appearance_font_scale_desc),
                    value = settings.fontScale,
                    valueRange = 0.8f..1.4f,
                    steps = 11,
                    valueText = "%.0f%%".format(settings.fontScale * 100f),
                    onValueChange = { value ->
                        val rounded = (Math.round(value * 20f) / 20f)
                        apply(settings.copy(fontScale = rounded))
                    },
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_code_wrap),
                    description = stringResource(R.string.appearance_code_wrap_desc),
                    checked = settings.codeWrap,
                    onCheckedChange = { checked -> apply(settings.copy(codeWrap = checked)) },
                )
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_wallpaper),
                icon = Icons.Default.Wallpaper,
            ) {
                Text(
                    text =
                        stringResource(
                            if (settings.wallpaperPath != null) R.string.appearance_wallpaper_set
                            else R.string.appearance_wallpaper_none,
                        ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 8.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilledTonalButton(
                        onClick = { pickImageLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            stringResource(
                                if (settings.wallpaperPath != null) {
                                    R.string.appearance_wallpaper_change
                                } else {
                                    R.string.appearance_wallpaper_pick
                                }
                            )
                        )
                    }
                    if (settings.wallpaperPath != null) {
                        OutlinedButton(
                            onClick = { apply(settings.copy(wallpaperPath = null)) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.appearance_wallpaper_remove))
                        }
                    }
                }
                if (settings.wallpaperPath != null) {
                    SettingsSliderRow(
                        title = stringResource(R.string.appearance_wallpaper_dim),
                        description = stringResource(R.string.appearance_wallpaper_dim_desc),
                        value = settings.wallpaperDim,
                        valueRange = 0f..0.85f,
                        steps = 16,
                        valueText = "%.0f%%".format(settings.wallpaperDim * 100f),
                        onValueChange = { value ->
                            val rounded = (Math.round(value * 20f) / 20f)
                            apply(settings.copy(wallpaperDim = rounded))
                        },
                    )
                }
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_role),
                icon = Icons.Default.Face,
            ) {
                OutlinedTextField(
                    value = settings.assistantName,
                    onValueChange = { apply(settings.copy(assistantName = it)) },
                    label = { Text(stringResource(R.string.appearance_assistant_name)) },
                    supportingText = {
                        Text(stringResource(R.string.appearance_assistant_name_desc))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                )
                OutlinedTextField(
                    value = settings.assistantAvatar,
                    onValueChange = { apply(settings.copy(assistantAvatar = it)) },
                    label = { Text(stringResource(R.string.appearance_assistant_avatar)) },
                    supportingText = {
                        Text(stringResource(R.string.appearance_assistant_avatar_desc))
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                )

                Text(
                    text = stringResource(R.string.appearance_avatar_pick_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 8.dp),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val avatarPath = settings.assistantAvatarImage
                    if (avatarPath != null) {
                        val bitmap =
                            remember(avatarPath) {
                                BitmapFactory.decodeFile(avatarPath)?.asImageBitmap()
                            }
                        Box(
                            modifier =
                                Modifier.size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }
                    }
                    FilledTonalButton(
                        onClick = { pickAvatarLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.appearance_avatar_pick))
                    }
                    if (avatarPath != null) {
                        OutlinedButton(
                            onClick = { apply(settings.copy(assistantAvatarImage = null)) },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.appearance_avatar_remove))
                        }
                    }
                }
            }

            SettingsSection(
                title = stringResource(R.string.appearance_section_chat),
                icon = FeatherIcons.MessageSquare,
            ) {
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_show_stats),
                    description = stringResource(R.string.appearance_show_stats_desc),
                    checked = settings.showStats,
                    onCheckedChange = { checked -> apply(settings.copy(showStats = checked)) },
                )
                SettingsSwitchRow(
                    title = stringResource(R.string.appearance_show_avatar),
                    description = stringResource(R.string.appearance_show_avatar_desc),
                    checked = settings.showAvatar,
                    onCheckedChange = { checked -> apply(settings.copy(showAvatar = checked)) },
                )
            }

            TextButton(
                onClick = { apply(AppearanceSettings()) },
                modifier = Modifier.padding(start = 16.dp, top = 4.dp),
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
