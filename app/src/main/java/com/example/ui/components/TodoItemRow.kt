package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TodoItem
import com.example.ui.theme.PriorityHigh
import com.example.ui.theme.PriorityLow
import com.example.ui.theme.PriorityMedium
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TodoItemRow(
    item: TodoItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardBgColor by animateColorAsState(
        targetValue = if (item.isCompleted) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
        } else if (item.priority.equals("high", ignoreCase = true)) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "TodoItemBg"
    )

    val contentAlpha = if (item.isCompleted) 0.6f else 1f

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("todo_item_${item.id}")
            .clip(RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = onToggle,
                onLongClick = onEdit
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (item.isCompleted) 0.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checked/Unchecked Indicator - squricle design matching the spec
            IconButton(
                onClick = onToggle,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("todo_item_checkbox_${item.id}")
            ) {
                val borderColor = if (item.isCompleted) {
                    MaterialTheme.colorScheme.primary
                } else if (item.priority.equals("high", ignoreCase = true)) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                }

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (item.isCompleted) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                        .border(
                            width = 2.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(6.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.isCompleted) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Completed",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Task texts
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
            ) {
                // Title
                val titleColor = if (item.isCompleted) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                } else if (item.priority.equals("high", ignoreCase = true)) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }

                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = titleColor,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Notes Description (optional)
                if (item.notes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.priority.equals("high", ignoreCase = true) && !item.isCompleted) {
                            MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = contentAlpha * 0.7f)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Badges Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Category Chip
                    val categoryBg = if (item.priority.equals("high", ignoreCase = true) && !item.isCompleted) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = contentAlpha)
                    }
                    val categoryText = if (item.priority.equals("high", ignoreCase = true) && !item.isCompleted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = contentAlpha)
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = categoryBg,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = categoryText,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Priority Badge
                    val priorityColor = when (item.priority.lowercase()) {
                        "high" -> PriorityHigh
                        "medium" -> PriorityMedium
                        else -> PriorityLow
                    }

                    val priorityBg = if (item.priority.equals("high", ignoreCase = true) && !item.isCompleted) {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.08f)
                    } else {
                        priorityColor.copy(alpha = 0.15f * contentAlpha)
                    }

                    val priorityText = if (item.priority.equals("high", ignoreCase = true) && !item.isCompleted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        priorityColor.copy(alpha = contentAlpha)
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = priorityBg,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = item.priority.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = priorityText,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Due Date Badge (if present)
                    item.dueDate?.let { due ->
                        Spacer(modifier = Modifier.width(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Due Date",
                                tint = if (isOverdue(due) && !item.isCompleted) PriorityHigh else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f * contentAlpha),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatDueDate(due),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOverdue(due) && !item.isCompleted) PriorityHigh else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f * contentAlpha),
                                fontWeight = if (isOverdue(due) && !item.isCompleted) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Action Items
            Row {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Task",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Task",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun isOverdue(timestamp: Long): Boolean {
    val calendar = Calendar.getInstance()
    // Align to start of today to make overdue correct
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return timestamp < calendar.timeInMillis
}

private fun formatDueDate(timestamp: Long): String {
    val now = Calendar.getInstance()
    now.set(Calendar.HOUR_OF_DAY, 0)
    now.set(Calendar.MINUTE, 0)
    now.set(Calendar.SECOND, 0)
    now.set(Calendar.MILLISECOND, 0)

    val itemDate = Calendar.getInstance().apply { timeInMillis = timestamp }
    itemDate.set(Calendar.HOUR_OF_DAY, 0)
    itemDate.set(Calendar.MINUTE, 0)
    itemDate.set(Calendar.SECOND, 0)
    itemDate.set(Calendar.MILLISECOND, 0)

    val diff = itemDate.timeInMillis - now.timeInMillis
    val oneDayMs = 24 * 60 * 60 * 1000L

    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val formattedDate = sdf.format(Date(timestamp))

    return when {
        diff == 0L -> "Today"
        diff == oneDayMs -> "Tomorrow"
        diff == -oneDayMs -> "Yesterday"
        diff < 0 -> "Overdue ($formattedDate)"
        else -> formattedDate
    }
}
