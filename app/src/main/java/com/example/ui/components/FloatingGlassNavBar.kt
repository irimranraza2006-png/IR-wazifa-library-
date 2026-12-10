package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.MainTab
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@Composable
fun FloatingGlassNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    val outerSpecularBorder = Brush.linearGradient(
        colors = listOf(
            if (colors.isDark) colors.primaryAccent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.98f),
            colors.glassBorder,
            if (colors.isDark) colors.glassBorder.copy(alpha = 0.60f) else colors.primaryAccent.copy(alpha = 0.28f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 22.dp else 16.dp,
                    shape = CircleShape,
                    ambientColor = colors.shadowColor,
                    spotColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.32f else 0.20f)
                )
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            colors.navBarSurface,
                            colors.navBarSurface.copy(alpha = 0.94f)
                        )
                    )
                )
                .border(BorderStroke(1.2.dp, outerSpecularBorder), CircleShape)
                .padding(horizontal = 7.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavPillItem(
                label = strings.navHome,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                selected = activeTab == MainTab.HOME,
                testTag = "nav_home",
                onClick = { onSelectTab(MainTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = strings.navQuran,
                selectedIcon = Icons.Filled.MenuBook,
                unselectedIcon = Icons.Outlined.MenuBook,
                selected = activeTab == MainTab.QURAN,
                testTag = "nav_quran",
                onClick = { onSelectTab(MainTab.QURAN) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = strings.navSearchSaved,
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                selected = activeTab == MainTab.SEARCH_SAVED,
                testTag = "nav_search_saved",
                onClick = { onSelectTab(MainTab.SEARCH_SAVED) },
                modifier = Modifier.weight(1f)
            )
            NavPillItem(
                label = strings.navSettings,
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                selected = activeTab == MainTab.SETTINGS,
                testTag = "nav_settings",
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val bgColor by animateColorAsState(
        targetValue = if (selected) colors.navBarActivePill else Color.Transparent,
        animationSpec = tween(240),
        label = "nav_pill_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primaryAccent else colors.mutedText,
        animationSpec = tween(240),
        label = "nav_pill_fg"
    )
    val pillScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (selected) 1.03f else 1.0f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
        ),
        label = "nav_pill_scale"
    )
    val pillBorderBrush = if (selected) {
        Brush.linearGradient(
            colors = listOf(
                if (colors.isDark) colors.primaryAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.90f),
                colors.primaryAccent.copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
    }

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .graphicsLayer {
                scaleX = pillScale
                scaleY = pillScale
            }
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = if (colors.isDark) 8.dp else 4.dp,
                        shape = CircleShape,
                        ambientColor = colors.primaryAccent.copy(alpha = 0.35f),
                        spotColor = colors.primaryAccent.copy(alpha = 0.45f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(CircleShape)
            .background(bgColor)
            .border(BorderStroke(1.dp, pillBorderBrush), CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.primaryAccent),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
