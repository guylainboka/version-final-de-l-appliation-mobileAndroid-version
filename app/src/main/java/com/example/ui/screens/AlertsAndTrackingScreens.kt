package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.IncidentReport
import com.example.data.model.OfficialAlert
import com.example.data.model.OfficialAlertCategory
import com.example.data.model.ReportStatus
import com.example.ui.components.PncTopHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPncSemanticColors
import com.example.ui.theme.PncMonoFont

@Composable
fun MyAlertsScreen(
    reports: List<IncidentReport>,
    onSelectReport: (String) -> Unit,
    onNewReport: () -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    var selectedFilter by remember { mutableStateOf("toutes") }

    BackHandler { onBack() }

    val filtered = remember(reports, selectedFilter) {
        when (selectedFilter) {
            "encours" -> reports.filter {
                it.status != ReportStatus.RESOLUE && it.status != ReportStatus.CLOTUREE
            }
            "cloturees" -> reports.filter {
                it.status == ReportStatus.RESOLUE || it.status == ReportStatus.CLOTUREE
            }
            else -> reports
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Mes alertes",
            subtitle = "${reports.size} dossier(s) transmis",
            onBack = onBack,
            trailingContent = {
                TextButton(
                    onClick = onNewReport,
                    modifier = Modifier.testTag("my_alerts_new_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Signaler")
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "toutes" to "Toutes",
                "encours" to "En cours",
                "cloturees" to "Clôturées"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = selectedFilter == key,
                    onClick = { selectedFilter = key },
                    label = { Text(label) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.widthIn(max = 400.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Aucun signalement pour le moment",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Vos signalements, SOS et suivis d'intervention apparaîtront ici.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onNewReport,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Envoyer un signalement")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(filtered, key = { it.id }) { report ->
                    val statusColors = when {
                        report.isSos -> semantic.sosContainer to semantic.onSosContainer
                        report.status == ReportStatus.RESOLUE || report.status == ReportStatus.CLOTUREE ->
                            semantic.successContainer to semantic.onSuccessContainer
                        else -> semantic.infoContainer to semantic.onInfoContainer
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            1.dp,
                            if (report.isSos) semantic.sos.copy(alpha = 0.45f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clickable { onSelectReport(report.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.reference,
                                    fontFamily = PncMonoFont,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusPill(
                                    text = report.status.label,
                                    containerColor = statusColors.first,
                                    contentColor = statusColors.second
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (report.isSos) {
                                    Icon(
                                        imageVector = Icons.Rounded.Sos,
                                        contentDescription = null,
                                        tint = semantic.sos,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                Text(
                                    text = report.category,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = report.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = report.location,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = report.timestamp,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiveTrackingScreen(
    report: IncidentReport?,
    onOpenChat: () -> Unit,
    onCall112: () -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    BackHandler { onBack() }

    val stages = ReportStatus.entries
    val currentStageIdx = report?.let { stages.indexOf(it.status).coerceAtLeast(0) } ?: 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Suivi en direct",
            subtitle = report?.reference ?: "Dossier citoyen",
            onBack = onBack
        )

        if (report == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp)
            ) {
                Text("Aucun dossier sélectionné.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Hero Status Banner
                item {
                    Surface(
                        color = if (report.isSos) semantic.sosContainer else semantic.infoContainer,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = report.category,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (report.isSos) semantic.onSosContainer else semantic.onInfoContainer
                                )
                                Text(
                                    text = report.reference,
                                    fontFamily = PncMonoFont,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (report.isSos) semantic.onSosContainer else semantic.onInfoContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (report.isSos) semantic.onSosContainer else semantic.onInfoContainer
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = report.location,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (report.isSos) semantic.onSosContainer else semantic.onInfoContainer
                                )
                            }
                            if (!report.patrolUnit.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    color = Color.White.copy(alpha = 0.72f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DirectionsCar,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "${report.patrolUnit} · Arrivée estimée ~${report.etaMinutes ?: 6} min",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 7-Stage Progress Timeline
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Progression de l’intervention",
                                style = MaterialTheme.typography.titleMedium
                            )
                            stages.forEachIndexed { idx, stage ->
                                val completed = idx <= currentStageIdx
                                val active = idx == currentStageIdx
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when {
                                            completed -> Icons.Rounded.CheckCircle
                                            else -> Icons.Rounded.RadioButtonUnchecked
                                        },
                                        contentDescription = null,
                                        tint = when {
                                            active -> MaterialTheme.colorScheme.primary
                                            completed -> semantic.success
                                            else -> MaterialTheme.colorScheme.outline
                                        },
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stage.label,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        color = if (completed) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Action Buttons
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                    ) {
                        Button(
                            onClick = onOpenChat,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("tracking_chat_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Discuter avec l’agent PNC")
                        }

                        Button(
                            onClick = onCall112,
                            colors = ButtonDefaults.buttonColors(containerColor = semantic.sos),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("tracking_call_112_button")
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Appeler le 112 en urgence", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OfficialAlertsScreen(
    alerts: List<OfficialAlert>,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    var selectedAlert by remember { mutableStateOf<OfficialAlert?>(null) }

    BackHandler { onBack() }

    val filtered = remember(alerts, categoryFilter) {
        if (categoryFilter == null) alerts else alerts.filter { it.category.key == categoryFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Alertes officielles",
            subtitle = "Communiqués du Commandement PNC",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = categoryFilter == null,
                    onClick = { categoryFilter = null },
                    label = { Text("Toutes") },
                    modifier = Modifier.height(48.dp)
                )
            }
            items(OfficialAlertCategory.entries) { cat ->
                FilterChip(
                    selected = categoryFilter == cat.key,
                    onClick = { categoryFilter = cat.key },
                    label = { Text(cat.label) },
                    modifier = Modifier.height(48.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(filtered, key = { it.id }) { alert ->
                val pillColors = when (alert.category) {
                    OfficialAlertCategory.SECURITE -> semantic.sosContainer to semantic.onSosContainer
                    OfficialAlertCategory.AVIS -> semantic.warningContainer to semantic.onWarningContainer
                    OfficialAlertCategory.INFO -> semantic.infoContainer to semantic.onInfoContainer
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .clickable { selectedAlert = alert }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = alert.categoryLabel,
                                containerColor = pillColors.first,
                                contentColor = pillColors.second
                            )
                            Text(
                                text = alert.timeAgo,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(alert.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            alert.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "${alert.location} · ${alert.publishedBy}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }

    selectedAlert?.let { alert ->
        AlertDialog(
            onDismissRequest = { selectedAlert = null },
            icon = {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                ) {
                    Icon(Icons.Rounded.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            title = { Text(alert.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${alert.location} · ${alert.timeAgo}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(alert.fullDetails, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Publié par : ${alert.publishedBy}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAlert = null }) {
                    Text("Fermer")
                }
            }
        )
    }
}
