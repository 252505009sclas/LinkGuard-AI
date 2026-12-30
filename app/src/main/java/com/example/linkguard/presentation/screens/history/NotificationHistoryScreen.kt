package com.example.linkguard.presentation.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.linkguard.domain.model.RiskLevel
import com.example.linkguard.domain.model.ScanRecord
import com.example.linkguard.presentation.components.BackgroundVariant
import com.example.linkguard.presentation.components.BottomNavigationBar
import com.example.linkguard.presentation.components.CustomTextField
import com.example.linkguard.presentation.components.CustomTopBar
import com.example.linkguard.presentation.components.GradientBackground
import com.example.linkguard.presentation.components.NotificationCard
import com.example.linkguard.presentation.components.ReusableDialog
import com.example.linkguard.presentation.components.SecurityCard
import com.example.linkguard.presentation.navigation.ScreenRoutes
import com.example.linkguard.presentation.screens.dashboard.SecurityDashboardViewModel
import com.example.linkguard.presentation.theme.DangerousRed
import com.example.linkguard.presentation.theme.PrimaryPurple
import com.example.linkguard.presentation.theme.SurfaceCard
import com.example.linkguard.presentation.theme.TextMuted
import com.example.linkguard.presentation.theme.TextPrimary
import com.example.linkguard.presentation.theme.TextSecondary

/**
 * Screen 25: Notification History Screen.
 */
@Composable
fun NotificationHistoryScreen(
    viewModel: SecurityDashboardViewModel,
    onNavigateBottom: (String) -> Unit,
    onOpenScan: (ScanRecord) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var filterLevel by remember { mutableStateOf<RiskLevel?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val filtered = remember(state.allScans, query, filterLevel) {
        state.allScans.filter { scan ->
            val matchesLevel = filterLevel == null || scan.riskLevel == filterLevel
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                scan.domain.lowercase().contains(q) ||
                scan.sourceAppName.lowercase().contains(q) ||
                scan.messagePreview.lowercase().contains(q)
            matchesLevel && matchesQuery
        }
    }

    if (showClearDialog) {
        ReusableDialog(
            title = "Clear Scan History?",
            message = "This will remove all stored notification scan records from your device.",
            confirmText = "Clear All",
            confirmColor = DangerousRed,
            onConfirm = {
                viewModel.clearAllHistory()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    GradientBackground(variant = BackgroundVariant.STANDARD) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            CustomTopBar(
                title = "Notification History",
                subtitle = "${filtered.size} scan records stored locally",
                onBackClick = onBack,
                actions = {
                    if (state.allScans.isNotEmpty()) {
                        IconButton(onClick = { showClearDialog = true }) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear history", tint = DangerousRed)
                        }
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    CustomTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = "Search history",
                        placeholder = "Filter by domain, app, or message...",
                        leadingIcon = Icons.Rounded.Search
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filterLevel == null,
                                onClick = { filterLevel = null },
                                label = { Text("All") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                        items(RiskLevel.entries) { level ->
                            FilterChip(
                                selected = filterLevel == level,
                                onClick = { filterLevel = level },
                                label = { Text(level.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimaryPurple,
                                    selectedLabelColor = TextPrimary,
                                    containerColor = SurfaceCard,
                                    labelColor = TextSecondary
                                )
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    item {
                        SecurityCard {
                            Text("No matching scan records.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { scan ->
                        Column {
                            NotificationCard(scan = scan, onClick = { onOpenScan(scan) })
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 6.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Delete entry",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                IconButton(onClick = { viewModel.deleteScan(scan.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = DangerousRed.copy(alpha = 0.75f))
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(6.dp)) }
            }

            BottomNavigationBar(
                currentRoute = ScreenRoutes.HISTORY,
                onNavigate = onNavigateBottom
            )
        }
    }
}
