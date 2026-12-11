package com.darexsh.usb_otg_gallery.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.darexsh.usb_otg_gallery.R
import com.darexsh.usb_otg_gallery.data.AppLanguage
import com.darexsh.usb_otg_gallery.data.AppTheme
import com.darexsh.usb_otg_gallery.data.DuplicateAction
import com.darexsh.usb_otg_gallery.data.PhotoSort
import kotlin.math.roundToInt

private val AboutAccentBlue = Color(0xFF2D7FF9)

@Composable
internal fun SettingsScreen(
    modifier: Modifier,
    ui: GalleryUiState,
    onThemeChange: (AppTheme) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSortChange: (PhotoSort) -> Unit,
    onColumnChange: (Int) -> Unit,
    onDuplicateChange: (DuplicateAction) -> Unit,
    onRememberDestinationChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0"
    }
    Column(
        modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        ChoiceSetting(stringResource(R.string.theme), listOf(
            stringResource(R.string.theme_system) to AppTheme.SYSTEM,
            stringResource(R.string.theme_light) to AppTheme.LIGHT,
            stringResource(R.string.theme_dark) to AppTheme.DARK
        ), ui.settings.theme, onThemeChange)
        ChoiceSetting(stringResource(R.string.language), listOf(
            stringResource(R.string.language_system) to AppLanguage.SYSTEM,
            stringResource(R.string.language_english) to AppLanguage.ENGLISH,
            stringResource(R.string.language_german) to AppLanguage.GERMAN,
            stringResource(R.string.language_russian) to AppLanguage.RUSSIAN
        ), ui.settings.language, onLanguageChange)
        ChoiceSetting(stringResource(R.string.default_sort), PhotoSort.entries.map { sortLabel(it) to it }, ui.settings.defaultSort, onSortChange)
        Column {
            Text(stringResource(R.string.gallery_columns, ui.settings.columns), style = MaterialTheme.typography.titleMedium)
            Slider(
                value = ui.settings.columns.toFloat(),
                onValueChange = { onColumnChange(it.roundToInt()) },
                valueRange = 2f..6f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                )
            )
        }
        ChoiceSetting(stringResource(R.string.default_duplicate), DuplicateAction.entries.map { duplicateActionLabel(it) to it }, ui.settings.defaultDuplicateAction, onDuplicateChange)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.remember_destination), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Switch(checked = ui.settings.rememberDestination, onCheckedChange = onRememberDestinationChange)
        }
    }
}

@Composable
internal fun AboutInfoAction(onClick: () -> Unit) {
    val description = stringResource(R.string.about_action_description)
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AboutAccentBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "i",
                modifier = Modifier.semantics {
                    contentDescription = description
                },
                color = Color.White,
                fontFamily = FontFamily.Serif,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

@Composable
internal fun AboutInfoDialog(
    onDismiss: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenLicense: () -> Unit
) {
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
            .getOrNull() ?: "1.0"
    }
    val maxDialogHeight = (LocalConfiguration.current.screenHeightDp.dp - 64.dp).coerceAtLeast(360.dp)
    val textColor = Color.White
    val secondaryTextColor = Color.White.copy(alpha = 0.78f)
    val outlineColor = Color.White.copy(alpha = 0.38f)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 480.dp)
                .heightIn(max = maxDialogHeight),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF424242)
        ) {
            Column(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        stringResource(R.string.about_dialog_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painterResource(R.drawable.about_launcher_icon_round),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(48.dp)
                        )
                        Column(
                            modifier = Modifier.padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                            Text(
                                stringResource(R.string.about_version, version),
                                style = MaterialTheme.typography.bodySmall,
                                color = secondaryTextColor
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.about_message),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = textColor
                    )
                    Text(
                        stringResource(R.string.about_privacy_summary),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                        color = textColor
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.about_developer_label),
                            color = AboutAccentBlue,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(R.string.about_developer_name),
                            color = textColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    HorizontalDivider(color = outlineColor.copy(alpha = 0.55f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AboutSocialAction(R.drawable.gmail_icon, stringResource(R.string.about_email_description)) {
                            openAboutLink(context, "mailto:sichler.daniel@gmail.com")
                        }
                        AboutSocialAction(R.drawable.linktree_icon, stringResource(R.string.about_links_description)) {
                            openAboutLink(context, "https://linktr.ee/darexsh")
                        }
                        AboutSocialAction(R.drawable.telegram_icon, stringResource(R.string.about_telegram_description)) {
                            openAboutLink(context, "https://t.me/darexsh_bot")
                        }
                        AboutSocialAction(R.drawable.github_icon, stringResource(R.string.about_github_description)) {
                            openAboutLink(context, "https://github.com/Darexsh")
                        }
                    }
                    AboutDialogAction(
                        label = stringResource(R.string.about_privacy_action),
                        outlineColor = outlineColor,
                        contentColor = textColor,
                        onClick = onOpenPrivacy
                    )
                    AboutDialogAction(
                        label = stringResource(R.string.about_license_action),
                        outlineColor = outlineColor,
                        contentColor = textColor,
                        onClick = onOpenLicense
                    )
                    Button(
                        onClick = { openAboutLink(context, "https://buymeacoffee.com/darexsh") },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AboutAccentBlue)
                    ) {
                        Image(
                            painterResource(R.drawable.buy_me_coffee_icon),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.about_support_action), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = AboutAccentBlue),
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp).heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.about_ok))
                }
            }
        }
    }
}

@Composable
private fun AboutSocialAction(icon: Int, description: String, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.width(56.dp).height(48.dp)
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(40.dp)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painterResource(icon),
                contentDescription = description,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AboutDialogAction(
    label: String,
    outlineColor: Color,
    contentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, outlineColor.copy(alpha = if (enabled) 1f else 0.22f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor)
    ) {
        Text("ⓘ", fontSize = 18.sp)
        Spacer(Modifier.width(6.dp))
        Text(label, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun openAboutLink(context: android.content.Context, link: String) {
    val uri = Uri.parse(link)
    val action = if (uri.scheme == "mailto") Intent.ACTION_SENDTO else Intent.ACTION_VIEW
    runCatching { context.startActivity(Intent(action, uri)) }
        .onFailure {
            android.widget.Toast.makeText(
                context,
                R.string.about_link_unavailable,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun <T> ChoiceSetting(title: String, options: List<Pair<String, T>>, selected: T, onSelected: (T) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (label, value) ->
                val isSelected = selected == value
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelected(value) },
                    modifier = Modifier.heightIn(min = 44.dp),
                    label = { Text(label) },
                    leadingIcon = if (isSelected) {
                        {
                            Icon(
                                painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        selectedLabelColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}
