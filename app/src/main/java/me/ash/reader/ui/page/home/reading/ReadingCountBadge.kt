package me.ash.reader.ui.page.home.reading

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ash.reader.ui.page.adaptive.ReadingListCount

/**
 * A small, always-visible badge showing the current list's read/unread counts.
 * It overlays the reading page root so it stays visible in full-screen mode;
 * the top bar reserves its measured width, so it never overlaps the
 * palette/share buttons however wide the counts get.
 */
@Composable
fun ReadingCountBadge(
    count: ReadingListCount,
    modifier: Modifier = Modifier,
) {
    if (count.total <= 0) return

    val container = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.88f)
    val onContainer = MaterialTheme.colorScheme.onSurfaceVariant
    val unreadColor = MaterialTheme.colorScheme.primary

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(container)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "${count.read}/${count.total}",
            color = onContainer,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            text = "  ·  ",
            color = onContainer,
            fontSize = 12.sp,
        )
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(7.dp)
                .clip(RoundedCornerShape(50))
                .background(if (count.unread > 0) unreadColor else Color.Transparent),
        )
        Text(
            text = " ${count.unread}",
            color = if (count.unread > 0) unreadColor else onContainer,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
