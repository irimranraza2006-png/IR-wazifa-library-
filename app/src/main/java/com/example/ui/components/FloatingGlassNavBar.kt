package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.MainTab
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

import androidx.compose.material.icons.filled.ImportContacts
import androidx.compose.material.icons.outlined.ImportContacts

private data class NavTabSpec(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun rememberNavTabSpecs(): List<NavTabSpec> {
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    val libraryLabel = when (lang) {
        AppLanguage.BANGLA -> "লাইব্রেরি"
        AppLanguage.URDU -> "لائبریری"
        AppLanguage.ENGLISH -> "Library"
    }
    val hadithLabel = when (lang) {
        AppLanguage.BANGLA -> "হাদিস"
        AppLanguage.URDU -> "حدیث"
        AppLanguage.ENGLISH -> "Hadith"
    }
    val toolsLabel = when (lang) {
        AppLanguage.BANGLA -> "টুলস"
        AppLanguage.URDU -> "ٹولز"
        AppLanguage.ENGLISH -> "Tools"
    }

    return remember(lang, strings.navHome, strings.navQuran) {
        listOf(
            NavTabSpec(MainTab.HOME, strings.navHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTabSpec(MainTab.LIBRARY, libraryLabel, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_library"),
            NavTabSpec(MainTab.QURAN, strings.navQuran, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_quran"),
            NavTabSpec(MainTab.HADITH, hadithLabel, Icons.Filled.ImportContacts, Icons.Outlined.ImportContacts, "nav_hadith"),
            NavTabSpec(MainTab.TOOLS, toolsLabel, Icons.Filled.GridView, Icons.Outlined.GridView, "nav_tools")
        )
    }
}

@Composable
fun FloatingGlassNavBar(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val tabs = rememberNavTabSpecs()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 10.dp else 7.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = colors.shadowColor,
                    spotColor = colors.shadowColor
                )
                .clip(RoundedCornerShape(30.dp))
                .background(colors.navBarSurface.copy(alpha = if (colors.isDark) 0.94f else 0.97f))
                .border(BorderStroke(1.dp, colors.glassBorder.copy(alpha = if (colors.isDark) 0.80f else 0.88f)), RoundedCornerShape(30.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { spec ->
                NavPillItem(
                    label = spec.label,
                    selectedIcon = spec.selectedIcon,
                    unselectedIcon = spec.unselectedIcon,
                    selected = activeTab == spec.tab,
                    testTag = spec.testTag,
                    onClick = { onSelectTab(spec.tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun FloatingGlassNavRail(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val tabs = rememberNavTabSpecs()

    Box(
        modifier = modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 10.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("floating_glass_nav_rail"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(84.dp)
                .shadow(
                    elevation = if (colors.isDark) 10.dp else 7.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = colors.shadowColor,
                    spotColor = colors.shadowColor
                )
                .clip(RoundedCornerShape(30.dp))
                .background(colors.navBarSurface.copy(alpha = if (colors.isDark) 0.94f else 0.97f))
                .border(BorderStroke(1.dp, colors.glassBorder.copy(alpha = if (colors.isDark) 0.80f else 0.88f)), RoundedCornerShape(30.dp))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            tabs.forEach { spec ->
                NavPillItem(
                    label = spec.label,
                    selectedIcon = spec.selectedIcon,
                    unselectedIcon = spec.unselectedIcon,
                    selected = activeTab == spec.tab,
                    testTag = spec.testTag,
                    onClick = { onSelectTab(spec.tab) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HorizontalDivider(
                color = colors.glassBorder.copy(alpha = 0.5f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
            NavPillItem(
                label = strings.navSettings,
                selectedIcon = Icons.Filled.Settings,
                unselectedIcon = Icons.Outlined.Settings,
                selected = activeTab == MainTab.SETTINGS,
                testTag = "nav_settings",
                onClick = { onSelectTab(MainTab.SETTINGS) },
                modifier = Modifier.fillMaxWidth()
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
        animationSpec = tween(220),
        label = "nav_pill_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.30f else 0.18f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(220),
        label = "nav_pill_border"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) colors.primaryAccent else colors.mutedText,
        animationSpec = tween(220),
        label = "nav_pill_fg"
    )
    val pillScale by animateFloatAsState(
        targetValue = if (selected) 1.0f else 0.96f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "nav_pill_scale"
    )

    Column(
        modifier = modifier
            .heightIn(min = 54.dp)
            .graphicsLayer {
                scaleX = pillScale
                scaleY = pillScale
            }
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .border(BorderStroke(0.8.dp, borderColor), RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = colors.primaryAccent),
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 3.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 12.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
