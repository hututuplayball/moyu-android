package com.moyu.reader.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/** The app's top-level areas, one per item on the bottom bar. */
internal enum class AppTab(val label: String, val icon: ImageVector) {
    Reading("阅读", Icons.AutoMirrored.Outlined.MenuBook),
    Settings("设置", Icons.Outlined.Settings),
}

/**
 * The frame every in-app screen lives in: the content in the middle, navigation at the bottom.
 *
 * Window insets belong to the shell rather than to each screen. The content area gives the bottom
 * inset to the bar, so a toolbar or a snackbar inside the content can never end up underneath it —
 * which is what makes the shelf's organize bar and the bar coexist without either hiding.
 */
@Composable
internal fun AppShell(
    tab: AppTab,
    onTab: (AppTab) -> Unit,
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) { content() }
        AppBottomBar(tab, onTab)
    }
}

@Composable
private fun AppBottomBar(tab: AppTab, onTab: (AppTab) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().background(colors.surface)) {
        // A hairline, not a shadow: the shelf already reads as paper and lift would fight it.
        Box(Modifier.fillMaxWidth().height(1.dp).background(MoyuStrokeColor))
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.navigationBars).height(60.dp),
        ) {
            AppTab.entries.forEach { item ->
                TabItem(item, item == tab, Modifier.weight(1f)) { onTab(item) }
            }
        }
    }
}

@Composable
private fun TabItem(tab: AppTab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.primary else colors.onSurfaceVariant
    // The tint alone was too quiet to say where you are: at a glance the tabs looked the same.
    // A pill behind the selected tab gives the bar one clear mark, and the label rides inside it.
    val pill by animateColorAsState(
        if (selected) colors.primaryContainer else Color.Transparent,
        animationSpec = if (LocalMoyuReduceMotion.current) snap() else tween(160),
        label = "tab pill",
    )
    Box(
        modifier.fillMaxHeight().selectable(
            selected = selected, role = Role.Tab,
            interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick,
        ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.clip(RoundedCornerShape(MoyuRadius.control)).background(pill)
                .padding(horizontal = MoyuSpace.roomy, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(tab.icon, null, Modifier.size(22.dp), tint = tint)
            Text(tab.label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
        }
    }
}
