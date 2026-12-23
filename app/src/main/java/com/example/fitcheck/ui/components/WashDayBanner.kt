package com.example.fitcheck.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.fitcheck.model.WashDayStatus
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun WashDayBanner(
    status: WashDayStatus,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors
    val containerColor = if (status.isWashDay) colors.washDayContainer else colors.regularDayContainer
    val contentColor = if (status.isWashDay) colors.onWashDayContainer else colors.onRegularDayContainer
    val accentColor = if (status.isWashDay) colors.washDay else colors.regularDay
    val title = if (status.isWashDay) "Wash Day" else "Regular Uniform Day"
    val icon = if (status.isWashDay) Icons.Rounded.Checkroom else Icons.Rounded.School

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = accentColor.copy(alpha = 0.16f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (status.isOverride) {
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.18f),
                            contentColor = contentColor,
                        ) {
                            Text(
                                text = "Override",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(
                    text = status.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = contentColor.copy(alpha = 0.85f),
                )
            }
        }
    }
}

@Preview(name = "Wash Day Banner - Light")
@Preview(name = "Wash Day Banner - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WashDayBannerPreview() {
    FitCheckTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                WashDayBanner(
                    status = WashDayStatus(
                        isWashDay = false,
                        label = "Mon–Tue, Thu–Fri: Complete STI uniform required",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                WashDayBanner(
                    status = WashDayStatus(
                        isWashDay = true,
                        label = "Wednesday Wash Day: Civilian attire allowed",
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                WashDayBanner(
                    status = WashDayStatus(
                        isWashDay = true,
                        label = "Foundation Week Special Override",
                        isOverride = true,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}
