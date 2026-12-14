package com.moyu.reader.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moyu.reader.R

/**
 * The one header every page in the app wears.
 *
 * Reading and settings are two areas of one app, so they open the same way: a serif title and that
 * page's own actions on the right. The heights and paddings are fixed here rather than per page,
 * because a header that shifts by a few dp when the tab changes is exactly what makes an app feel
 * assembled instead of designed.
 *
 * The subtitle is optional and off by default. A signature line repeated on every screen turns a
 * line worth reading once into furniture you learn to skip.
 *
 * There is no back arrow: the areas are siblings under the bottom bar, not a stack.
 */
@Composable
internal fun PageHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier.fillMaxWidth().padding(start = MoyuSpace.gutter, end = MoyuSpace.snug, top = MoyuSpace.tight)
            .height(if (subtitle == null) 60.dp else 68.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 28.sp,
                ),
                maxLines = 1,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        actions()
    }
}

/**
 * What an empty shelf says, whatever kind of shelf it is.
 *
 * Both shelves invite the first item in the same shape — mark, one sentence, one filled button —
 * so importing an ebook into an empty shelf reads as the same moment as importing a comic.
 */
@Composable
internal fun ShelfInvite(
    title: String,
    actionLabel: String,
    importing: Boolean,
    onImport: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxWidth().padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
    ) {
        Image(painterResource(R.drawable.ic_moyu), null, Modifier.size(64.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
        PaperAction(
            if (importing) "正在导入…" else actionLabel,
            onImport,
            enabled = !importing,
            primary = true,
        )
    }
}
