package com.workswithoutsignal.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.workswithoutsignal.domain.model.Visit
import com.workswithoutsignal.domain.repository.SyncWorkStatus
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun TodayRoute(
    onAddVisit: () -> Unit,
    onEditVisit: (Visit) -> Unit,
    onShowSynced: () -> Unit,
    viewModel: VisitViewModel = hiltViewModel(),
) {
    val visits by viewModel.visits.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    VisitScreen(visits = visits, isLoading = isLoading, isOnline = isOnline, syncStatus = syncStatus, onAddVisit = onAddVisit, onRetrySync = viewModel::retrySync, onEditVisit = onEditVisit, onDeleteVisit = viewModel::deleteVisit, onShowSynced = onShowSynced)
}

@Composable
fun SyncedVisitsRoute(viewModel: VisitViewModel = hiltViewModel(), onBack: () -> Unit) {
    val visits by viewModel.syncedVisits.collectAsState()
    val isLoading by viewModel.syncedVisitsLoading.collectAsState()
    val error by viewModel.syncedVisitsError.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadSyncedVisits() }
    SyncedVisitsScreen(visits = visits, isLoading = isLoading, error = error, onRefresh = viewModel::loadSyncedVisits, onBack = onBack)
}

@Composable
fun LogVisitRoute(
    onSaved: () -> Unit,
    onCancel: () -> Unit,
    visit: Visit? = null,
    viewModel: VisitViewModel = hiltViewModel(),
) {
    LogVisitScreen(
        onSave = { shop, outcome, note -> if (visit == null) viewModel.saveVisit(shop, outcome, note) else viewModel.updateVisit(visit, shop, outcome, note); onSaved() },
        visit = visit,
        onCancel = onCancel,
    )
}

@Composable
fun VisitScreen(visits: List<Visit>, isLoading: Boolean, isOnline: Boolean, syncStatus: SyncWorkStatus, onAddVisit: () -> Unit, onRetrySync: () -> Unit, onEditVisit: (Visit) -> Unit, onDeleteVisit: (String) -> Unit, onShowSynced: () -> Unit) {
    val ink = Color(0xFF16231E); val muted = Color(0xFF6C7971)
    val green = Color(0xFF216B4B); val paper = Color(0xFFF5F6F1)

    Scaffold(containerColor = paper, floatingActionButton = {
        FloatingActionButton(onClick = onAddVisit, containerColor = green, contentColor = Color.White) {
            Text("＋", style = MaterialTheme.typography.headlineMedium)
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(24.dp))
            Text("FIELD NOTES   /   TODAY", style = MaterialTheme.typography.labelMedium, color = green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Text("Good work\nout there.", style = MaterialTheme.typography.headlineLarge, color = ink, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(9.dp))
            Text(SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()).uppercase(), color = muted, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(10.dp))
            Surface(color = if (isOnline) Color(0xFFE1F2E7) else Color(0xFFFFE9E6), shape = RoundedCornerShape(50)) {
                Text(
                    text = if (isOnline) "●  ONLINE · READY TO SYNC" else "●  OFFLINE · SAVING ON DEVICE",
                    color = if (isOnline) Color(0xFF216B4B) else Color(0xFFB3261E),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                )
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column { Text("TODAY'S VISITS", color = muted, style = MaterialTheme.typography.labelSmall); Text("${visits.size}", color = ink, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
                Text("●  ${visits.count { it.synced }} synced  ·  ${visits.count { !it.synced }} queued", color = green, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("VISIT LOG", style = MaterialTheme.typography.labelMedium, color = muted, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val canRetry = visits.any { !it.synced } && syncStatus != SyncWorkStatus.RUNNING
                    OutlinedButton(onClick = onShowSynced, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("Synced")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onRetrySync,
                        enabled = canRetry,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDDEFE2),
                            contentColor = green,
                            disabledContainerColor = Color(0xFFEAEDEA),
                            disabledContentColor = muted,
                        ),
                    ) { Text("↻ Retry") }
                }
            }
            val syncMessage = when {
                !isOnline && visits.any { !it.synced } -> "Offline: queued visits will sync when the connection returns."
                syncStatus == SyncWorkStatus.RUNNING -> "Syncing visits…"
                syncStatus == SyncWorkStatus.RETRYING -> "Sync failed. Retry is scheduled."
                syncStatus == SyncWorkStatus.QUEUED -> "Sync queued; waiting for network or worker availability."
                else -> null
            }
            if (syncMessage != null) Text(syncMessage, color = muted, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = green)
                }
            } else if (visits.isEmpty()) EmptyVisits(ink, muted, green)
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(visits, key = Visit::id) { VisitCard(it, ink, muted, green, onEditVisit, onDeleteVisit) } }
        }
    }
}

@Composable
fun SyncedVisitsScreen(
    visits: List<Visit>,
    isLoading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
) {
    val green = Color(0xFF216B4B); val muted = Color(0xFF6C7971)
    Scaffold(containerColor = Color(0xFFF5F6F1)) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp)) {
            TextButton(onClick = onBack) { Text("← Today", color = green) }
            Text("SYNCED VISITS", color = green, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp)); Text("On the server", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(top = 36.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = green)
                }
            } else if (error != null) {
                Text(error, color = Color(0xFFB3261E), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onRefresh) { Text("Try again", color = green) }
            } else if (visits.isEmpty()) Text("No visits found on the server.", color = muted)
            else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visits, key = Visit::id) { VisitCard(it, Color(0xFF16231E), muted, green, onEdit = {}, onDelete = {}) }
            }
        }
    }
}

@Composable
fun LogVisitScreen(onSave: (String, String, String) -> Unit, onCancel: () -> Unit, visit: Visit? = null) {
    var shop by remember(visit?.id) { mutableStateOf(visit?.shop.orEmpty()) }
    var note by remember(visit?.id) { mutableStateOf(visit?.note.orEmpty()) }
    var outcome by remember(visit?.id) { mutableStateOf(visit?.outcome ?: "Visited") }
    val muted = Color(0xFF6C7971); val green = Color(0xFF216B4B); val paper = Color(0xFFF5F6F1)
    Scaffold(containerColor = paper) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp)) {
            Spacer(Modifier.height(24.dp))
            Text(if (visit == null) "FIELD NOTES   /   NEW VISIT" else "FIELD NOTES   /   EDIT VISIT", style = MaterialTheme.typography.labelMedium, color = green, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp)); Text(if (visit == null) "Log a visit" else "Edit visit", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(24.dp)); Text("SHOP DETAILS", color = muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = shop,
                    onValueChange = { if (it.length <= SHOP_NAME_MAX_LENGTH) shop = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Shop name") },
                    supportingText = { Text("${shop.length}/$SHOP_NAME_MAX_LENGTH") },
                    singleLine = true,
                )
                Spacer(Modifier.height(12.dp))
                Text("OUTCOME", color = muted, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 10.dp)) {
                    listOf("Visited", "Order placed", "Follow-up").forEach { FilterChip(selected = outcome == it, onClick = { outcome = it }, label = { Text(it) }) }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= NOTE_MAX_LENGTH) note = it },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    label = { Text("Note (optional)") },
                    supportingText = { Text("${note.length}/$NOTE_MAX_LENGTH") },
                )
                Spacer(Modifier.height(16.dp))
            Button(onClick = { onSave(shop, outcome, note) }, enabled = shop.isNotBlank(), modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = green)) { Text(if (visit == null) "Save visit · sync when online" else "Update visit") }
            TextButton(onClick = onCancel, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Cancel", color = muted) }
        }
    }
}

@Composable private fun EmptyVisits(ink: Color, muted: Color, green: Color) {
    Column(Modifier.fillMaxWidth().padding(top = 54.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("◎", color = green, style = MaterialTheme.typography.displaySmall); Spacer(Modifier.height(12.dp))
        Text("A fresh page", color = ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
        Text("Your visits will show up here.", color = muted)
    }
}

@Composable private fun VisitCard(visit: Visit, ink: Color, muted: Color, green: Color, onEdit: (Visit) -> Unit, onDelete: (String) -> Unit) {
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    if (showDeleteConfirmation) AlertDialog(
        onDismissRequest = { showDeleteConfirmation = false },
        title = { Text("Delete visit?") },
        text = { Text("This will permanently remove the visit to ${visit.shop} from this device.") },
        confirmButton = { TextButton(onClick = { onDelete(visit.id); showDeleteConfirmation = false }) { Text("Delete") } },
        dismissButton = { TextButton(onClick = { showDeleteConfirmation = false }) { Text("Cancel") } },
    )
    Column(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(visit.shop, color = ink, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f).padding(end = 8.dp), maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(if (visit.synced) "✓ Synced" else "◷ Queued", color = if (visit.synced) green else Color(0xFFAC7224), style = MaterialTheme.typography.labelMedium)
        }
        Spacer(Modifier.height(5.dp))
        Text(visit.outcome + "  ·  " + SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(visit.createdAt)), color = muted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (visit.note.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(visit.note, color = ink, style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis) }
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = { onEdit(visit) }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit ${visit.shop}", tint = green, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { showDeleteConfirmation = true }) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete ${visit.shop}", tint = Color(0xFFB3261E), modifier = Modifier.size(18.dp))
            }
        }
    }
}

private const val SHOP_NAME_MAX_LENGTH = 80
private const val NOTE_MAX_LENGTH = 500
