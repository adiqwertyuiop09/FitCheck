package com.example.fitcheck.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun SyncStatusChip(
    pendingCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors
    val isPending = pendingCount > 0
    val containerColor = if (isPending) colors.warningContainer else colors.washDayContainer
    val contentColor = if (isPending) colors.onWarningContainer else colors.onWashDayContainer
    val icon = if (isPending) Icons.Rounded.CloudUpload else Icons.Rounded.CloudDone
    val label = if (isPending) "$pendingCount Pending" else "Synced"

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Preview(name = "Sync Status Chip - Light")
@Preview(name = "Sync Status Chip - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SyncStatusChipPreview() {
    FitCheckTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SyncStatusChip(pendingCount = 0)
                SyncStatusChip(pendingCount = 3)
            }
        }
    }
}
