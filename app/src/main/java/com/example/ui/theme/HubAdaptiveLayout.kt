package com.example.ui.theme

import android.app.ActivityManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class HubViewportSpec(
    val maxWidth: Dp = 400.dp,
    val maxHeight: Dp = 800.dp,
    val isLowRamDevice: Boolean = false
) {
    val isNarrowWidth: Boolean
        get() = maxWidth <= 360.dp

    val isShortHeight: Boolean
        get() = maxHeight <= 600.dp

    val isCompactPda: Boolean
        get() = isNarrowWidth || isShortHeight

    val isStandardScreen: Boolean
        get() = !isCompactPda

    val screenPadding: Dp
        get() = when {
            isNarrowWidth -> 8.dp
            isCompactPda -> 10.dp
            else -> 16.dp
        }

    val cardPadding: Dp
        get() = when {
            isNarrowWidth -> 10.dp
            isCompactPda -> 12.dp
            else -> 16.dp
        }

    val itemSpacing: Dp
        get() = if (isCompactPda) 8.dp else 12.dp

    val sectionSpacing: Dp
        get() = if (isCompactPda) 10.dp else 16.dp

    val buttonMinHeight: Dp
        get() = 44.dp

    val topBarHeight: Dp
        get() = if (isCompactPda) 44.dp else 64.dp

    val bottomBarHeight: Dp
        get() = if (isCompactPda) 52.dp else 80.dp
}

val LocalHubViewportSpec = compositionLocalOf { HubViewportSpec() }

fun isLowRamDevice(context: Context): Boolean {
    return runCatching {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val lowRamFlag = am?.isLowRamDevice == true
        val memClassLow = (am?.memoryClass ?: 512) <= 128
        val heapLow = Runtime.getRuntime().maxMemory() <= 256L * 1024L * 1024L
        lowRamFlag || memClassLow || heapLow
    }.getOrDefault(false)
}

@Composable
fun ProvideHubViewportSpec(
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val lowRam = remember(context) { isLowRamDevice(context) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val spec = remember(maxWidth, maxHeight, lowRam) {
            HubViewportSpec(
                maxWidth = maxWidth,
                maxHeight = maxHeight,
                isLowRamDevice = lowRam
            )
        }
        CompositionLocalProvider(LocalHubViewportSpec provides spec) {
            content()
        }
    }
}

fun Modifier.minActionHeight(min: Dp = 44.dp): Modifier = this.heightIn(min = min)

/**
 * Intercepts hardware barcode scanner / physical keypad Enter (`Key.Enter`, `Key.NumPadEnter`)
 * without inserting a newline into single-line fields or reloading the screen.
 */
fun Modifier.pdaScannerEnter(
    onEnter: () -> Unit
): Modifier = this.onPreviewKeyEvent { keyEvent ->
    if (keyEvent.key == Key.Enter || keyEvent.key == Key.NumPadEnter) {
        if (keyEvent.type == KeyEventType.KeyDown) {
            onEnter()
        }
        true
    } else {
        false
    }
}

/**
 * Enables physical PDA keypad Tab / Shift+Tab and optional Enter focus traversal across form fields.
 */
fun Modifier.pdaFormFieldOrder(
    focusManager: FocusManager,
    moveNextOnEnter: Boolean = true,
    onTerminalAction: (() -> Unit)? = null
): Modifier = this.onPreviewKeyEvent { keyEvent ->
    when (keyEvent.key) {
        Key.Tab -> {
            if (keyEvent.type == KeyEventType.KeyDown) {
                focusManager.moveFocus(
                    if (keyEvent.isShiftPressed) FocusDirection.Previous else FocusDirection.Next
                )
            }
            true
        }
        Key.Enter, Key.NumPadEnter -> {
            if (moveNextOnEnter || onTerminalAction != null) {
                if (keyEvent.type == KeyEventType.KeyDown) {
                    if (onTerminalAction != null) {
                        onTerminalAction()
                    } else {
                        focusManager.moveFocus(FocusDirection.Next)
                    }
                }
                true
            } else {
                false
            }
        }
        else -> false
    }
}

@Composable
fun Modifier.hubAdaptiveDialogWidth(): Modifier {
    val spec = LocalHubViewportSpec.current
    return if (spec.isNarrowWidth) {
        this.fillMaxWidth(0.97f)
    } else {
        this.fillMaxWidth(0.92f).widthIn(max = 560.dp)
    }
}

@Composable
fun HubResponsivePair(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 10.dp,
    verticalSpacing: Dp = 8.dp,
    firstWeight: Float = 1f,
    secondWeight: Float = 1f,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit
) {
    val spec = LocalHubViewportSpec.current
    if (spec.isNarrowWidth) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
        ) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            first(Modifier.weight(firstWeight))
            second(Modifier.weight(secondWeight))
        }
    }
}

@Composable
fun HubResponsiveThree(
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
    third: @Composable (Modifier) -> Unit
) {
    val spec = LocalHubViewportSpec.current
    if (spec.isNarrowWidth) {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first(Modifier.fillMaxWidth())
            second(Modifier.fillMaxWidth())
            third(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
            third(Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HubAdaptiveTopBar(
    title: String,
    subtitle: String? = null,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    containerColor: Color = HubRoyalBlue,
    contentColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val spec = LocalHubViewportSpec.current
    if (spec.isCompactPda) {
        Surface(
            color = containerColor,
            contentColor = contentColor,
            shadowElevation = 2.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(44.dp)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    navigationIcon()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            lineHeight = 16.sp,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank() && !spec.isNarrowWidth) {
                            Text(
                                text = subtitle,
                                fontSize = 10.sp,
                                lineHeight = 11.sp,
                                color = contentColor.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions
                    )
                }
            }
        }
    } else {
        TopAppBar(
            modifier = modifier,
            navigationIcon = navigationIcon,
            title = {
                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.sp,
                            color = contentColor.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            actions = actions,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = containerColor,
                titleContentColor = contentColor,
                navigationIconContentColor = contentColor,
                actionIconContentColor = contentColor
            )
        )
    }
}

@Immutable
data class HubAdaptiveNavItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val badgeCount: Int = 0,
    val testTag: String? = null,
    val onClick: () -> Unit
)

@Composable
fun HubAdaptiveNavigationBar(
    items: List<HubAdaptiveNavItem>,
    modifier: Modifier = Modifier,
    containerColor: Color = HubSurfaceColor
) {
    val spec = LocalHubViewportSpec.current
    if (spec.isCompactPda) {
        Surface(
            color = containerColor,
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = HubCardBorder.copy(alpha = 0.65f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .height(52.dp)
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val itemModifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = item.onClick)
                            .let { base -> if (item.testTag != null) base.testTag(item.testTag) else base }

                        Box(
                            modifier = itemModifier,
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (item.selected) HubBlueContainer else Color.Transparent)
                                        .padding(horizontal = 10.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (item.badgeCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text(
                                                        text = if (item.badgeCount > 99) "99+" else "${item.badgeCount}",
                                                        fontSize = 9.sp
                                                    )
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = item.label,
                                                tint = if (item.selected) HubAccent else HubInkMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = item.label,
                                            tint = if (item.selected) HubAccent else HubInkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(1.dp))
                                Text(
                                    text = item.label,
                                    fontSize = 10.sp,
                                    lineHeight = 11.sp,
                                    fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (item.selected) HubAccent else HubInkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        NavigationBar(
            modifier = modifier,
            containerColor = containerColor,
            tonalElevation = 4.dp,
            windowInsets = NavigationBarDefaults.windowInsets
        ) {
            items.forEach { item ->
                NavigationBarItem(
                    selected = item.selected,
                    onClick = item.onClick,
                    icon = {
                        if (item.badgeCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge {
                                        Text(if (item.badgeCount > 99) "99+" else "${item.badgeCount}")
                                    }
                                }
                            ) {
                                Icon(imageVector = item.icon, contentDescription = item.label)
                            }
                        } else {
                            Icon(imageVector = item.icon, contentDescription = item.label)
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = HubAccent,
                        selectedTextColor = HubAccent,
                        unselectedIconColor = HubInkMuted,
                        unselectedTextColor = HubInkMuted,
                        indicatorColor = HubBlueContainer
                    ),
                    modifier = if (item.testTag != null) Modifier.testTag(item.testTag) else Modifier
                )
            }
        }
    }
}
