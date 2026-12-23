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
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun OffenseBadge(
    offenseCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors
    val containerColor = when {
        offenseCount >= 3 -> colors.offenseCriticalContainer
        offenseCount == 2 -> colors.warningContainer
        else -> colors.regularDayContainer
    }
    val contentColor = when {
        offenseCount >= 3 -> colors.onOffenseCriticalContainer
        offenseCount == 2 -> colors.onWarningContainer
        else -> colors.onRegularDayContainer
    }
    val icon = if (offenseCount >= 3) Icons.Rounded.WarningAmber else null

    StatusPill(
        label = offenseCount.toOffenseLabel(),
        containerColor = containerColor,
        contentColor = contentColor,
        icon = icon,
        modifier = modifier,
    )
}

@Composable
fun ExemptedBadge(
    modifier: Modifier = Modifier,
    label: String = "Exempted",
) {
    val colors = FitCheckTheme.colors
    StatusPill(
        label = label,
        containerColor = colors.exemptedContainer,
        contentColor = colors.onExemptedContainer,
        icon = Icons.Rounded.Verified,
        modifier = modifier,
    )
}

@Composable
private fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector?,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private fun Int.toOffenseLabel(): String {
    val count = coerceAtLeast(1)
    val suffix = when {
        count % 100 in 11..13 -> "th"
        count % 10 == 1 -> "st"
        count % 10 == 2 -> "nd"
        count % 10 == 3 -> "rd"
        else -> "th"
    }
    return "$count$suffix Offense"
}

@Preview(name = "Offense Badges - Light")
@Preview(name = "Offense Badges - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun OffenseBadgesPreview() {
    FitCheckTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OffenseBadge(offenseCount = 1)
                OffenseBadge(offenseCount = 2)
                OffenseBadge(offenseCount = 3)
                ExemptedBadge()
            }
        }
    }
}
