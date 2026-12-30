package com.qingxu.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.time.LocalDate
import java.time.YearMonth

private enum class PickerLevel { MONTH, YEAR }

/**
 * Microsoft-style month/year flyout:
 * DAY title -> months of a year -> tap the year title again -> decade year grid.
 */
@Composable
fun MonthYearPickerDialog(
    initialMonth: YearMonth,
    onDismiss: () -> Unit,
    onSelect: (YearMonth) -> Unit,
) {
    var level by remember(initialMonth) { mutableStateOf(PickerLevel.MONTH) }
    var year by remember(initialMonth) { mutableIntStateOf(initialMonth.year) }
    val decadeStart = remember(year) { (year / 10) * 10 }
    val today = remember { LocalDate.now() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .testTag("month_year_picker"),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 12.dp,
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppIconButton(
                        icon = Icons.Outlined.KeyboardArrowLeft,
                        contentDescription = if (level == PickerLevel.MONTH) "上一年" else "上一个十年",
                        onClick = {
                            year = if (level == PickerLevel.MONTH) year - 1 else year - 10
                        },
                        size = 36.dp,
                        iconSize = 24.dp,
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Surface(
                            onClick = {
                                level = if (level == PickerLevel.MONTH) PickerLevel.YEAR else PickerLevel.MONTH
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (level == PickerLevel.MONTH) "${year}年" else "$decadeStart - ${decadeStart + 9}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = if (level == PickerLevel.MONTH) {
                                        Icons.Outlined.KeyboardArrowDown
                                    } else {
                                        Icons.Outlined.KeyboardArrowUp
                                    },
                                    contentDescription = if (level == PickerLevel.MONTH) "展开年份" else "收起年份",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                    AppIconButton(
                        icon = Icons.Outlined.KeyboardArrowRight,
                        contentDescription = if (level == PickerLevel.MONTH) "下一年" else "下一个十年",
                        onClick = {
                            year = if (level == PickerLevel.MONTH) year + 1 else year + 10
                        },
                        size = 36.dp,
                        iconSize = 24.dp,
                    )
                }

                Spacer(Modifier.height(10.dp))

                when (level) {
                    PickerLevel.MONTH -> {
                        for (row in 0 until 4) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                for (col in 0 until 3) {
                                    val month = row * 3 + col + 1
                                    val selected = year == initialMonth.year && month == initialMonth.monthValue
                                    val isThisMonth = year == today.year && month == today.monthValue
                                    Box(
                                        modifier = Modifier.weight(1f).height(54.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            onClick = { onSelect(YearMonth.of(year, month)) },
                                            shape = CircleShape,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            },
                                            border = if (!selected && isThisMonth) {
                                                androidx.compose.foundation.BorderStroke(
                                                    1.2.dp,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                                )
                                            } else {
                                                null
                                            },
                                        ) {
                                            Box(
                                                modifier = Modifier.size(width = 68.dp, height = 40.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "${month}月",
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                    textAlign = TextAlign.Center,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }

                    PickerLevel.YEAR -> {
                        val years = (decadeStart - 2)..(decadeStart + 13)
                        years.toList().chunked(4).forEach { rowYears ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                rowYears.forEach { y ->
                                    val inDecade = y in decadeStart..(decadeStart + 9)
                                    val selected = y == year
                                    Box(
                                        modifier = Modifier.weight(1f).height(50.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            onClick = {
                                                year = y
                                                level = PickerLevel.MONTH
                                            },
                                            shape = CircleShape,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            },
                                        ) {
                                            Box(
                                                modifier = Modifier.size(width = 68.dp, height = 38.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = y.toString(),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = when {
                                                        selected -> MaterialTheme.colorScheme.onPrimary
                                                        inDecade -> MaterialTheme.colorScheme.onSurface
                                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
