package com.wdtt.client

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ConnectionPipelineCard(
    state: ConnectionPipelineState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val surface = if (isDark) WDTTColors.terminalBgDark else MaterialTheme.colorScheme.surface
    val border = WDTTColors.terminalBlue.copy(alpha = if (isDark) 0.28f else 0.18f)

    Card(
        modifier = modifier.fillMaxWidth().padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, border),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Схема подключения",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (state.timedOut && state.timeoutSec != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color(0xFFB45309).copy(alpha = if (isDark) 0.22f else 0.14f),
                    ) {
                        Text(
                            text = "таймаут ${state.timeoutSec}с",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF59E0B),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val shownSteps = state.stepsToShow()
            if (shownSteps.isEmpty()) {
                Text(
                    text = "Пока нет активных шагов",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                return@Column
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                shownSteps.forEach { step ->
                    val isCompleted = step in state.completed
                    val isCurrent = state.current == step
                    val isFailed = state.failed == step
                    val tint = when {
                        isFailed -> Color(0xFFEF4444)
                        isCompleted -> Color(0xFF22C55E)
                        isCurrent -> WDTTColors.terminalBlue
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    val icon = when {
                        isFailed -> Icons.Filled.Error
                        isCompleted -> Icons.Filled.CheckCircle
                        isCurrent -> Icons.Filled.HourglassTop
                        else -> Icons.Filled.Circle
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = tint,
                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (isFailed) {
                            Text(
                                text = "ошибка",
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                            )
                        } else if (isCompleted) {
                            Text(
                                text = "готово",
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                            )
                        } else if (isCurrent) {
                            Text(
                                text = "идёт",
                                style = MaterialTheme.typography.labelSmall,
                                color = tint,
                            )
                        }
                    }
                }
            }
        }
    }
}
