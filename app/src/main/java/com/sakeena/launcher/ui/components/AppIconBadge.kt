package com.sakeena.launcher.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakeena.core.ui.LocalSakinaTokens
import com.sakeena.launcher.system.AppCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppTile(
    packageName: String,
    label: String,
    iconSize: Dp,
    labelSizeSp: Int,
    showLabel: Boolean,
    badgeCount: Int,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap? = { null },
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    var bitmap by remember(packageName, iconCacheVersion) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(packageName, iconCacheVersion) {
        bitmap = withContext(Dispatchers.IO) {
            iconLoader(packageName) ?: AppCatalog.loadSystemIconBitmap(context, packageName)
        }
    }

    val iconShape = RoundedCornerShape((tokens.cornerRadius.value * 0.72f).coerceIn(6f, 24f).dp)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(tokens.cornerRadius))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(iconShape)
                    .background(tokens.surfaceElevated)
                    .border(1.dp, tokens.border, iconShape),
                contentAlignment = Alignment.Center
            ) {
                val bmp = bitmap
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = label,
                        modifier = Modifier
                            .size(iconSize - 6.dp)
                            .clip(iconShape)
                    )
                } else {
                    Text(
                        text = label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.accent
                    )
                }
            }

            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 4.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(tokens.badgeBg)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else "$badgeCount",
                        color = tokens.badgeText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                color = tokens.textPrimary,
                fontSize = labelSizeSp.sp,
                lineHeight = (labelSizeSp + 3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AppIconImage(
    packageName: String,
    label: String,
    iconSize: Dp,
    badgeCount: Int,
    iconCacheVersion: Int,
    iconLoader: (String) -> Bitmap? = { null },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = LocalSakinaTokens.current
    var bitmap by remember(packageName, iconCacheVersion) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(packageName, iconCacheVersion) {
        bitmap = withContext(Dispatchers.IO) {
            iconLoader(packageName) ?: AppCatalog.loadSystemIconBitmap(context, packageName)
        }
    }

    val iconShape = RoundedCornerShape((iconSize.value * 0.24f).coerceIn(5f, 14f).dp)

    Box(modifier = modifier, contentAlignment = Alignment.TopEnd) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(iconShape)
                .background(tokens.surfaceElevated.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = label,
                    modifier = Modifier
                        .size(iconSize - 2.dp)
                        .clip(iconShape)
                )
            } else {
                Text(
                    text = label.take(1).uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = tokens.accent
                )
            }
        }
        if (badgeCount > 0) {
            Box(
                modifier = Modifier
                    .offset(x = 3.dp, y = (-3).dp)
                    .clip(CircleShape)
                    .background(tokens.badgeBg)
                    .padding(horizontal = 4.dp, vertical = 0.5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (badgeCount > 99) "99+" else "$badgeCount",
                    color = tokens.badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
