package com.darexsh.usb_otg_gallery.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.darexsh.usb_otg_gallery.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

internal enum class LegalDocumentKind(
    val remotePath: String,
    val cacheKey: String,
    val titleResource: Int,
    val languageNoteResource: Int,
    val cachedMessageResource: Int
) {
    PRIVACY_POLICY(
        remotePath = "PRIVACY_POLICY.md",
        cacheKey = "privacy_policy_english",
        titleResource = R.string.about_privacy_title,
        languageNoteResource = R.string.legal_privacy_language_note,
        cachedMessageResource = R.string.legal_privacy_cached
    ),
    LICENSE(
        remotePath = "LICENSE",
        cacheKey = "license_gpl_3",
        titleResource = R.string.about_license_action,
        languageNoteResource = R.string.legal_license_language_note,
        cachedMessageResource = R.string.legal_license_cached
    )
}

private const val LEGAL_DOCUMENT_BASE_URL =
    "https://raw.githubusercontent.com/Darexsh/USB_OTG_Gallery/main/"
private const val LEGAL_DOCUMENT_PREFERENCES = "legal_document_cache"
private const val MAX_LEGAL_DOCUMENT_CHARS = 512_000
private const val URL_ANNOTATION_TAG = "legal_document_url"
private val LegalAccentBlue = Color(0xFF2D7FF9)

private sealed interface LegalDocumentLoadResult {
    data class Loaded(val markdown: String, val fromCache: Boolean) : LegalDocumentLoadResult
    data object Failed : LegalDocumentLoadResult
}

private enum class LegalBlockType { PARAGRAPH, SUBHEADING, BULLET }
private data class LegalBlock(val type: LegalBlockType, val text: String)
private data class LegalSection(val title: String, val blocks: List<LegalBlock>)
private data class ParsedLegalDocument(val lastUpdated: String?, val sections: List<LegalSection>)

@Composable
internal fun LegalDocumentDialog(kind: LegalDocumentKind, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val title = stringResource(kind.titleResource)
    val cachedMessage = stringResource(kind.cachedMessageResource)
    var retryCounter by remember(kind) { mutableIntStateOf(0) }
    var loadResult by remember(kind) { mutableStateOf<LegalDocumentLoadResult?>(null) }

    LaunchedEffect(kind, retryCounter) {
        loadResult = null
        loadResult = withContext(Dispatchers.IO) { loadLegalDocument(context, kind) }
    }

    LaunchedEffect(loadResult) {
        if ((loadResult as? LegalDocumentLoadResult.Loaded)?.fromCache == true) {
            Toast.makeText(context, cachedMessage, Toast.LENGTH_LONG).show()
        }
    }

    when (val result = loadResult) {
        is LegalDocumentLoadResult.Loaded -> LegalDocumentContentDialog(
            kind = kind,
            title = title,
            markdown = result.markdown,
            onDismiss = onDismiss
        )

        LegalDocumentLoadResult.Failed -> AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(title) },
            text = { Text(stringResource(R.string.legal_load_failed)) },
            confirmButton = {
                TextButton(
                    onClick = { retryCounter++ },
                    colors = ButtonDefaults.textButtonColors(contentColor = LegalAccentBlue)
                ) {
                    Text(stringResource(R.string.legal_retry))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = LegalAccentBlue)
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )

        else -> AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text(title) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(26.dp),
                        color = LegalAccentBlue,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(R.string.legal_loading_from_github))
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun LegalDocumentContentDialog(
    kind: LegalDocumentKind,
    title: String,
    markdown: String,
    onDismiss: () -> Unit
) {
    val parsed = remember(markdown) { parseLegalDocument(markdown, kind) }
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val maxDialogHeight = (screenHeight - 64.dp).coerceAtLeast(360.dp)
    val maxContentHeight = (maxDialogHeight - 136.dp).coerceIn(180.dp, 560.dp)
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    val cardColor = if (isDark) Color(0xFF303030) else Color(0xFFF6F6F6)
    val outlineColor = scheme.onSurface.copy(alpha = 0.16f)
    val languageNote = stringResource(kind.languageNoteResource)
    val lastUpdated = parsed.lastUpdated
    val lastUpdatedLabel = if (lastUpdated != null) {
        stringResource(R.string.legal_last_updated, lastUpdated)
    } else {
        null
    }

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
            color = scheme.surface
        ) {
            Column(Modifier.fillMaxWidth()) {
                Text(
                    text = title,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 12.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxContentHeight)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LegalSummaryCard(
                        note = languageNote,
                        lastUpdated = lastUpdatedLabel,
                        cardColor = cardColor,
                        outlineColor = outlineColor
                    )
                    parsed.sections.forEach { section ->
                        LegalSectionCard(
                            section = section,
                            cardColor = cardColor,
                            outlineColor = outlineColor
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(stringResource(R.string.about_ok), color = LegalAccentBlue)
                }
            }
        }
    }
}

@Composable
private fun LegalSummaryCard(
    note: String,
    lastUpdated: String?,
    cardColor: Color,
    outlineColor: Color
) {
    LegalCardSurface(cardColor, outlineColor) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(note, color = LegalAccentBlue, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            if (lastUpdated != null) {
                Text(
                    text = lastUpdated,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun LegalSectionCard(section: LegalSection, cardColor: Color, outlineColor: Color) {
    LegalCardSurface(cardColor, outlineColor) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(section.title, color = LegalAccentBlue, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            HorizontalDivider(
                modifier = Modifier.padding(top = 12.dp, bottom = 10.dp),
                color = LegalAccentBlue.copy(alpha = 0.22f)
            )
            var hasContent = false
            section.blocks.forEach { block ->
                when (block.type) {
                    LegalBlockType.SUBHEADING -> {
                        if (hasContent) Spacer(Modifier.height(12.dp))
                        LegalRichText(
                            text = block.text,
                            color = LegalAccentBlue,
                            bold = true
                        )
                    }

                    LegalBlockType.BULLET -> {
                        if (hasContent) Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp, end = 12.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(LegalAccentBlue)
                            )
                            LegalRichText(
                                text = block.text,
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                            )
                        }
                    }

                    LegalBlockType.PARAGRAPH -> {
                        if (hasContent) Spacer(Modifier.height(8.dp))
                        LegalRichText(
                            text = block.text,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f)
                        )
                    }
                }
                hasContent = true
            }
        }
    }
}

@Composable
private fun LegalCardSurface(
    cardColor: Color,
    outlineColor: Color,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = cardColor,
        border = BorderStroke(1.dp, outlineColor),
        content = content
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LegalRichText(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    bold: Boolean = false
) {
    val uriHandler = LocalUriHandler.current
    val accent = LegalAccentBlue
    val annotatedText = remember(text, accent) { buildLegalAnnotatedString(text, accent) }
    ClickableText(
        text = annotatedText,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium.copy(
            color = color,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        ),
        onClick = { offset ->
            annotatedText.getStringAnnotations(URL_ANNOTATION_TAG, offset, offset)
                .firstOrNull()
                ?.let { link -> runCatching { uriHandler.openUri(link.item) } }
        }
    )
}

private fun buildLegalAnnotatedString(text: String, accent: Color): AnnotatedString {
    val clean = text.replace("**", "").replace("`", "")
    val urlRegex = Regex("https?://[^\\s<>]+")
    return buildAnnotatedString {
        var cursor = 0
        urlRegex.findAll(clean).forEach { match ->
            append(clean.substring(cursor, match.range.first))
            val matchedText = match.value
            val url = matchedText.trimEnd('.', ',', ';', ':', ')', ']')
            val trailing = matchedText.substring(url.length)
            pushStringAnnotation(URL_ANNOTATION_TAG, url)
            pushStyle(SpanStyle(color = accent, textDecoration = TextDecoration.Underline))
            append(url)
            pop()
            pop()
            append(trailing)
            cursor = match.range.last + 1
        }
        append(clean.substring(cursor))
    }
}

private fun parseLegalDocument(markdown: String, kind: LegalDocumentKind): ParsedLegalDocument {
    val sections = mutableListOf<LegalSection>()
    val sectionBlocks = mutableListOf<LegalBlock>()
    var sectionTitle: String? = null
    var paragraph = StringBuilder()
    var lastUpdated: String? = null

    fun finishParagraph() {
        if (paragraph.isNotEmpty()) {
            if (sectionTitle == null) sectionTitle = defaultSectionTitle(kind)
            sectionBlocks += LegalBlock(LegalBlockType.PARAGRAPH, paragraph.toString().trim())
            paragraph = StringBuilder()
        }
    }

    fun finishSection() {
        finishParagraph()
        val title = sectionTitle
        if (title != null && sectionBlocks.isNotEmpty()) {
            sections += LegalSection(title, sectionBlocks.toList())
        }
        sectionBlocks.clear()
        sectionTitle = null
    }

    fun beginSection(title: String) {
        finishSection()
        sectionTitle = title
    }

    markdown.lineSequence().forEach { rawLine ->
        var line = rawLine.trim()
        if (line.isEmpty()) {
            finishParagraph()
            return@forEach
        }
        if (line.startsWith("> ")) line = line.removePrefix("> ").trim()
        if (line.startsWith("# ")) return@forEach
        if (line.startsWith("Last updated:")) {
            lastUpdated = line.substringAfter(':').trim()
            return@forEach
        }
        if (line == "GNU GENERAL PUBLIC LICENSE" || line.startsWith("Version 3, 29 June 2007")) {
            return@forEach
        }
        if (line.startsWith("## ")) {
            beginSection(line.removePrefix("## ").replaceFirst(Regex("^\\d+\\.\\s*"), ""))
            return@forEach
        }
        if (line.startsWith("### ")) {
            finishParagraph()
            if (sectionTitle == null) sectionTitle = defaultSectionTitle(kind)
            sectionBlocks += LegalBlock(LegalBlockType.SUBHEADING, line.removePrefix("### ").trim())
            return@forEach
        }
        if (line.startsWith("- ")) {
            finishParagraph()
            if (sectionTitle == null) sectionTitle = defaultSectionTitle(kind)
            sectionBlocks += LegalBlock(LegalBlockType.BULLET, line.removePrefix("- ").trim())
            return@forEach
        }
        if (kind == LegalDocumentKind.LICENSE && isLicenseSectionHeading(line)) {
            beginSection(line.replaceFirst(Regex("^\\d+\\.\\s*"), "").removeSuffix("."))
            return@forEach
        }
        if (sectionTitle == null) sectionTitle = defaultSectionTitle(kind)
        if (paragraph.isNotEmpty()) paragraph.append(' ')
        paragraph.append(line)
    }
    finishSection()

    return ParsedLegalDocument(lastUpdated = lastUpdated, sections = sections)
}

private fun defaultSectionTitle(kind: LegalDocumentKind): String = when (kind) {
    LegalDocumentKind.PRIVACY_POLICY -> "Privacy Policy"
    LegalDocumentKind.LICENSE -> "License"
}

private fun isLicenseSectionHeading(line: String): Boolean =
    line.equals("Preamble", ignoreCase = true) ||
        line.equals("TERMS AND CONDITIONS", ignoreCase = true) ||
        line.equals("END OF TERMS AND CONDITIONS", ignoreCase = true) ||
        line.startsWith("How to Apply These Terms to Your New Programs", ignoreCase = true) ||
        Regex("^\\d+\\.\\s+.+\\.$").matches(line)

private fun loadLegalDocument(context: Context, kind: LegalDocumentKind): LegalDocumentLoadResult {
    return try {
        val markdown = fetchLegalDocument(kind)
        context.getSharedPreferences(LEGAL_DOCUMENT_PREFERENCES, Context.MODE_PRIVATE)
            .edit()
            .putString(kind.cacheKey, markdown)
            .apply()
        LegalDocumentLoadResult.Loaded(markdown = markdown, fromCache = false)
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        val cached = context.getSharedPreferences(LEGAL_DOCUMENT_PREFERENCES, Context.MODE_PRIVATE)
            .getString(kind.cacheKey, null)
        if (cached.isNullOrBlank()) LegalDocumentLoadResult.Failed
        else LegalDocumentLoadResult.Loaded(markdown = cached, fromCache = true)
    }
}

@Throws(IOException::class)
private fun fetchLegalDocument(kind: LegalDocumentKind): String {
    var connection: HttpURLConnection? = null
    try {
        connection = (URL(LEGAL_DOCUMENT_BASE_URL + kind.remotePath).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            useCaches = false
            setRequestProperty("Accept", "text/markdown, text/plain;q=0.9, */*;q=0.8")
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "USBPhotoTransfer-App")
        }
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            throw IOException("GitHub document request failed")
        }

        val content = StringBuilder()
        BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use { reader ->
            val buffer = CharArray(8_192)
            while (true) {
                val count = reader.read(buffer)
                if (count < 0) break
                content.append(buffer, 0, count)
                if (content.length > MAX_LEGAL_DOCUMENT_CHARS) {
                    throw IOException("GitHub document is too large")
                }
            }
        }
        val text = content.toString()
        val looksValid = when (kind) {
            LegalDocumentKind.PRIVACY_POLICY -> text.contains("Privacy Policy", ignoreCase = true)
            LegalDocumentKind.LICENSE -> text.contains("GNU GENERAL PUBLIC LICENSE", ignoreCase = true)
        }
        if (!looksValid) throw IOException("GitHub returned an unexpected document")
        return text
    } finally {
        connection?.disconnect()
    }
}
