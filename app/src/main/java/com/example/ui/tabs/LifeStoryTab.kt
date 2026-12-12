package com.example.ui.tabs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.PinoyAudioManager
import com.example.model.EventCategory
import com.example.model.SavedLife
import com.example.ui.AiTwistState
import com.example.ui.components.categoryColor
import com.example.ui.theme.ManilaSunGold
import com.example.ui.theme.PinoyPurple
import kotlinx.coroutines.launch

@Composable
fun LifeStoryTab(
    life: SavedLife,
    aiTwistState: AiTwistState,
    onTriggerAiTwist: () -> Unit,
    onFallbackHandcrafted: () -> Unit,
    onDismissAiError: () -> Unit
) {
    val allEntries = remember(life.journalEntries) { life.parsedJournal() }
    var selectedCategory by remember { mutableStateOf<EventCategory?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val entries = remember(allEntries, selectedCategory, searchQuery) {
        allEntries.filter { item ->
            val catMatch = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim()
            val queryMatch = q.isEmpty() ||
                item.text.contains(q, ignoreCase = true) ||
                item.category.badge.contains(q, ignoreCase = true) ||
                "edad ${item.age}".contains(q, ignoreCase = true)
            catMatch && queryMatch
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val extra = life.extraState()
    val estimatedBirthYear = extra.calendarYear - life.age.toInt()

    val isScrolledUp by remember(entries.size) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            entries.size > 4 && lastVisible < entries.size - 1
        }
    }

    LaunchedEffect(entries.size, entries.lastOrNull()?.text, selectedCategory, searchQuery) {
        if (entries.isNotEmpty() && selectedCategory == null && searchQuery.isBlank()) {
            listState.animateScrollToItem(entries.size + 1)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // AI Surprise Plot Twist Trigger Strip
            item(key = "ai_twist_bar") {
                when (aiTwistState) {
                    is AiTwistState.Loading -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = ManilaSunGold.copy(alpha = 0.16f)),
                            border = BorderStroke(1.dp, ManilaSunGold)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = PinoyPurple,
                                    strokeWidth = 2.5.dp
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Nag-iisip ng AI Plot Twist...",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Gumagawa ng fresh Taglish scenario base sa buhay mo!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    is AiTwistState.Error -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Hindi nakagawa ng AI Plot Twist",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = aiTwistState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onTriggerAiTwist,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("retry_ai_twist_button")
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Subukan Ulit")
                                    }
                                    OutlinedButton(
                                        onClick = onFallbackHandcrafted,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("fallback_pinoy_event_button")
                                    ) {
                                        Text("Classic Event")
                                    }
                                    OutlinedButton(
                                        onClick = onDismissAiError,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("OK")
                                    }
                                }
                            }
                        }
                    }

                    AiTwistState.Idle -> {
                        if (life.alive) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = PinoyPurple.copy(alpha = 0.09f),
                                border = BorderStroke(1.dp, PinoyPurple.copy(alpha = 0.28f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Filled.AutoAwesome,
                                        contentDescription = "AI Plot Twist",
                                        tint = PinoyPurple,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Gusto mo ng biglaang ganap?",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "35+ Taglish AI plot twists base sa trabaho at bills mo.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            PinoyAudioManager.playTap()
                                            onTriggerAiTwist()
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = PinoyPurple),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("ai_plot_twist_button")
                                    ) {
                                        Text("Plot Twist", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category Filter & Collapsible Search Strip
            item(key = "kwento_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = {
                                        PinoyAudioManager.playTap()
                                        selectedCategory = null
                                    },
                                    label = { Text("Lahat (${allEntries.size})", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            items(EventCategory.entries) { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        PinoyAudioManager.playTap()
                                        selectedCategory = if (selectedCategory == cat) null else cat
                                    },
                                    label = { Text(cat.badge, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                PinoyAudioManager.playTap()
                                showSearch = !showSearch
                                if (!showSearch) searchQuery = ""
                            },
                            modifier = Modifier.testTag("kwento_search_toggle")
                        ) {
                            Icon(
                                imageVector = if (showSearch) Icons.Filled.Close else Icons.Filled.Search,
                                contentDescription = "Hanapin sa Kwento",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    AnimatedVisibility(visible = showSearch) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Hanapin (hal. MP2, Medalya, Sakit, Promoted)...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("kwento_search_input")
                        )
                    }
                }
            }

            if (entries.isEmpty()) {
                item(key = "empty_filter") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Walang nahanap na kwento para sa filter na ito.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Chronological BitLife-style Journal Entries
            itemsIndexed(entries, key = { idx, item -> "${idx}_${item.age}_${item.text.hashCode()}" }) { index, entry ->
                val prevAge = if (index > 0) entries[index - 1].age else -1
                val showAgeHeader = entry.age != prevAge

                Column(modifier = Modifier.fillMaxWidth()) {
                    if (showAgeHeader) {
                        val approxYear = (estimatedBirthYear + entry.age).coerceAtLeast(1950)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = if (index == 0) 2.dp else 8.dp, bottom = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Edad ${entry.age} • $approxYear",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(1.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                            )
                        }
                    }

                    val catColor = categoryColor(entry.category)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, catColor.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Surface(
                                color = catColor.copy(alpha = 0.13f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = entry.category.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = catColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = entry.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Floating Jump-to-Latest Pill when scrolled up
        if (isScrolledUp) {
            SmallFloatingActionButton(
                onClick = {
                    PinoyAudioManager.playTap()
                    scope.launch {
                        if (entries.isNotEmpty()) {
                            listState.animateScrollToItem(entries.size + 1)
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .testTag("kwento_jump_latest_fab")
            ) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = "Pinakabago")
            }
        }
    }
}
