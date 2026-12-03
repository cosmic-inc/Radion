package org.helium.tv.browser.ui.components

import android.app.DownloadManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.webkit.URLUtil
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import org.helium.tv.browser.engine.ContextMenuData
import org.helium.tv.browser.engine.GeckoEngineManager
import org.helium.tv.browser.ui.theme.LiquidGlassSurface
import org.helium.tv.browser.ui.theme.RadionColors

@Composable
fun ContextMenuSheet(
    data: ContextMenuData,
    engine: GeckoEngineManager,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val hasLink = !data.linkUri.isNullOrBlank()
    val hasImage = !data.srcUri.isNullOrBlank()

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(26.dp),
            surfaceColor = Color(0xEB0A1124),
            borderBrush = RadionColors.GlassBorderBrush,
            elevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Header with optional image preview & title/url
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasImage) {
                        AsyncImage(
                            model = data.srcUri,
                            contentDescription = data.altText ?: "Image preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(RadionColors.GlassSurface)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    } else {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RadionColors.GlowCyan.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = RadionColors.AccentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = data.title?.takeIf { it.isNotBlank() }
                                ?: data.altText?.takeIf { it.isNotBlank() }
                                ?: if (hasImage && hasLink) "Link & Image" else if (hasImage) "Image" else "Link",
                            color = RadionColors.TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = data.linkUri ?: data.srcUri.orEmpty(),
                            color = RadionColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = RadionColors.TextSecondary
                        )
                    }
                }

                // LINK ACTIONS SECTION
                if (hasLink) {
                    val linkUrl = data.linkUri!!
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = RadionColors.GlassBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "LINK ACTIONS",
                        color = RadionColors.AccentCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )

                    ContextMenuActionRow(
                        icon = Icons.Default.OpenInNew,
                        label = "Open in new tab",
                        onClick = {
                            engine.createTab(url = linkUrl, selectTab = true)
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.AddToQueue,
                        label = "Open in background tab",
                        onClick = {
                            engine.createTab(url = linkUrl, selectTab = false)
                            Toast.makeText(context, "Opened in background tab", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.ContentCopy,
                        label = "Copy link address",
                        onClick = {
                            copyToClipboard(context, "Link", linkUrl)
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.Share,
                        label = "Share link",
                        onClick = {
                            shareUrl(context, linkUrl)
                            onDismiss()
                        }
                    )
                }

                // IMAGE ACTIONS SECTION
                if (hasImage) {
                    val imageUrl = data.srcUri!!
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = RadionColors.GlassBorder)
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "IMAGE ACTIONS",
                        color = RadionColors.AccentPurple,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )

                    ContextMenuActionRow(
                        icon = Icons.Default.Image,
                        label = "Open image in new tab",
                        onClick = {
                            engine.createTab(url = imageUrl, selectTab = true)
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.Download,
                        label = "Download image",
                        onClick = {
                            downloadImage(context, imageUrl)
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.ContentCopy,
                        label = "Copy image address",
                        onClick = {
                            copyToClipboard(context, "Image URL", imageUrl)
                            onDismiss()
                        }
                    )
                    ContextMenuActionRow(
                        icon = Icons.Default.Share,
                        label = "Share image link",
                        onClick = {
                            shareUrl(context, imageUrl)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextMenuActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isFocused) RadionColors.GlassSurfaceHover else Color.Transparent)
            .focusable(interactionSource = interactionSource)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isFocused) RadionColors.AccentCyan else RadionColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = RadionColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    try {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
    } catch (t: Throwable) {
        Toast.makeText(context, "Unable to copy", Toast.LENGTH_SHORT).show()
    }
}

private fun shareUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    } catch (t: Throwable) {
        Toast.makeText(context, "Unable to share", Toast.LENGTH_SHORT).show()
    }
}

private fun downloadImage(context: Context, imageUrl: String) {
    try {
        val fileName = URLUtil.guessFileName(imageUrl, null, "image/jpeg")
        val request = DownloadManager.Request(Uri.parse(imageUrl)).apply {
            setTitle(fileName)
            setDescription("Downloading image via Radion")
            setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            setAllowedOverMetered(true)
            setAllowedOverRoaming(true)
        }
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
        dm?.enqueue(request)
        Toast.makeText(context, "Downloading $fileName...", Toast.LENGTH_SHORT).show()
    } catch (t: Throwable) {
        Toast.makeText(context, "Download failed: ${t.message}", Toast.LENGTH_SHORT).show()
    }
}
