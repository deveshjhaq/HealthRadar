package com.healthradar.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.*

/**
 * Reusable DatePicker composable for selecting dates
 */
@Composable
fun DatePicker(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    availableDates: List<LocalDate> = generateDefaultDates(),
    title: String = "Select Date"
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(availableDates) { date ->
                    DateCard(
                        date = date,
                        isSelected = date == selectedDate,
                        onDateClick = { onDateSelected(date) }
                    )
                }
            }
        }
    }
}

/**
 * Individual date card component
 */
@Composable
private fun DateCard(
    date: LocalDate,
    isSelected: Boolean,
    onDateClick: () -> Unit
) {
    val isToday = date == LocalDate.now()
    val isPast = date.isBefore(LocalDate.now())
    
    Card(
        modifier = Modifier
            .width(80.dp)
            .clickable(enabled = !isPast) { onDateClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> MaterialTheme.colorScheme.primaryContainer
                isPast -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    isPast -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    isPast -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )
            
            Text(
                text = date.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    isPast -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
            
            // Show "Today" label for current date
            if (isToday && !isSelected) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Compact DatePicker for smaller spaces
 */
@Composable
fun CompactDatePicker(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    availableDates: List<LocalDate> = generateDefaultDates()
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(availableDates) { date ->
            CompactDateCard(
                date = date,
                isSelected = date == selectedDate,
                onDateClick = { onDateSelected(date) }
            )
        }
    }
}

@Composable
private fun CompactDateCard(
    date: LocalDate,
    isSelected: Boolean,
    onDateClick: () -> Unit
) {
    val isPast = date.isBefore(LocalDate.now())
    
    Card(
        modifier = Modifier
            .width(60.dp)
            .clickable(enabled = !isPast) { onDateClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> MaterialTheme.colorScheme.primary
                isPast -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
            
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Generate default available dates (next 14 days)
 */
private fun generateDefaultDates(): List<LocalDate> {
    return (0..13).map { LocalDate.now().plusDays(it.toLong()) }
}

/**
 * Generate available dates with custom range
 */
fun generateAvailableDates(
    startDate: LocalDate = LocalDate.now(),
    numberOfDays: Int = 14,
    excludeWeekends: Boolean = false,
    excludeDates: List<LocalDate> = emptyList()
): List<LocalDate> {
    val dates = mutableListOf<LocalDate>()
    var currentDate = startDate
    var addedDays = 0
    
    while (addedDays < numberOfDays) {
        val shouldExclude = excludeDates.contains(currentDate) ||
                (excludeWeekends && (currentDate.dayOfWeek.value == 6 || currentDate.dayOfWeek.value == 7))
        
        if (!shouldExclude) {
            dates.add(currentDate)
            addedDays++
        }
        
        currentDate = currentDate.plusDays(1)
    }
    
    return dates
}