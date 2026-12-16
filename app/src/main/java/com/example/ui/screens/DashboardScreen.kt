package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.OfficialAlert
import com.example.data.model.OfficialAlertCategory
import com.example.data.model.PncRoutes
import com.example.data.model.UserProfile
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.BrandRoyalBlueContainer
import com.example.ui.theme.GoldLight
import com.example.ui.theme.LocalPncSemanticColors

private data class DashboardQuickTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val tint: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    user: UserProfile?,
    officialAlerts: List<OfficialAlert>,
    unreadCount: Int,
    activeReportsCount: Int,
    onNavigate: (String) -> Unit,
    onOpenQuickGuide: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    var showMoreServicesSheet by remember { mutableStateOf(false) }
    var selectedAlert by remember { mutableStateOf<OfficialAlert?>(null) }

    val pulse = rememberInfiniteTransition(label = "sosPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "sosRingScale"
    )

    val quickTiles = listOf(
        DashboardQuickTile(
            title = "Signaler",
            subtitle = "Incident + preuve",
            icon = Icons.Rounded.ReportProblem,
            tint = MaterialTheme.colorScheme.primary,
            testTag = "tile_report",
            onClick = { onNavigate(PncRoutes.REPORT_STEP1) }
        ),
        DashboardQuickTile(
            title = "Mes alertes",
            subtitle = if (activeReportsCount > 0) "$activeReportsCount en cours" else "Suivi direct",
            icon = Icons.Rounded.NotificationsActive,
            tint = semantic.warning,
            testTag = "tile_my_alerts",
            onClick = { onNavigate(PncRoutes.MY_ALERTS) }
        ),
        DashboardQuickTile(
            title = "Conseils & IA",
            subtitle = "Assistant 24h/24",
            icon = Icons.Rounded.Shield,
            tint = semantic.success,
            testTag = "tile_prevention",
            onClick = { onNavigate(PncRoutes.PREVENTION_CENTER) }
        ),
        DashboardQuickTile(
            title = "Postes PNC",
            subtitle = "Commissariats",
            icon = Icons.Rounded.LocalPolice,
            tint = BrandNavy,
            testTag = "tile_stations",
            onClick = { onNavigate(PncRoutes.POLICE_STATIONS) }
        ),
        DashboardQuickTile(
            title = "Numéros 112",
            subtitle = "Appels d'urgence",
            icon = Icons.Rounded.PhoneInTalk,
            tint = semantic.sos,
            testTag = "tile_directory",
            onClick = { onNavigate(PncRoutes.EMERGENCY_DIRECTORY) }
        ),
        DashboardQuickTile(
            title = "Plus de services",
            subtitle = "Carte, plainte, doc",
            icon = Icons.Rounded.Apps,
            tint = semantic.info,
            testTag = "tile_more_services",
            onClick = { showMoreServicesSheet = true }
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(BrandNavy, BrandRoyalBlueContainer))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(modifier = Modifier.widthIn(max = 600.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.pnc_crest),
                                contentDescription = "Logo PNC Alerte",
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .border(1.dp, GoldLight.copy(alpha = 0.55f), CircleShape)
                                    .padding(5.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Bonjour, ${user?.fullName?.substringBefore(' ')?.ifBlank { "Citoyen" } ?: "Citoyen"}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = user?.commune?.ifBlank { "Kinshasa, RDC" } ?: "Kinshasa, RDC",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onOpenQuickGuide,
                                modifier = Modifier.testTag("dashboard_guide_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = "Mode d'emploi",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = { onNavigate(PncRoutes.NOTIFICATIONS) },
                                modifier = Modifier.testTag("dashboard_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadCount > 0) {
                                            Badge(containerColor = semantic.sos) {
                                                Text(unreadCount.coerceAtMost(9).toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Big Circular SOS Emergency Widget Card
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .scale(ringScale)
                                    .size(134.dp)
                                    .clip(CircleShape)
                                    .background(semantic.sos.copy(alpha = 0.24f))
                                    .padding(12.dp)
                            ) {
                                Surface(
                                    color = semantic.sos,
                                    shape = CircleShape,
                                    shadowElevation = 12.dp,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .clickable(
                                            role = Role.Button,
                                            onClick = { onNavigate(PncRoutes.SOS_ALERT) }
                                        )
                                        .testTag("dashboard_sos_button")
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Sos,
                                            contentDescription = "Bouton SOS Urgence",
                                            tint = Color.White,
                                            modifier = Modifier.size(38.dp)
                                        )
                                        Text(
                                            text = "URGENCE",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Alerte immédiate avec position GPS",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Appuyez pour prévenir la patrouille la plus proche · Mode discret disponible en bas",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Complete Profile nudge if incomplete
        if (user != null && !user.profileCompleted) {
            item {
                Surface(
                    color = semantic.warningContainer,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .clickable { onNavigate(PncRoutes.COMPLETE_PROFILE) }
                        .testTag("dashboard_complete_profile_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = semantic.onWarningContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Obtenez votre Carte Gold PNC",
                                style = MaterialTheme.typography.titleSmall,
                                color = semantic.onWarningContainer
                            )
                            Text(
                                text = "Complétez votre profil citoyen en 1 minute",
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.onWarningContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // 6 Quick Action Tiles (2 rows x 3 cols)
        item {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Actions rapides",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    quickTiles.chunked(3).forEach { rowTiles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowTiles.forEach { tile ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    ),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(role = Role.Button, onClick = tile.onClick)
                                        .testTag(tile.testTag)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 14.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(tile.tint.copy(alpha = 0.12f))
                                        ) {
                                            Icon(
                                                imageVector = tile.icon,
                                                contentDescription = tile.title,
                                                tint = tile.tint,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = tile.title,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontSize = 12.5.sp,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tile.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Secondary Feature Cards (Déposer une plainte / Carte de sécurité)
        item {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(PncRoutes.FILE_COMPLAINT) }
                        .testTag("dashboard_complaint_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Gavel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Déposer plainte", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Récépissé officiel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate(PncRoutes.INCIDENT_MAP) }
                        .testTag("dashboard_map_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            tint = semantic.info
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Carte Kinshasa", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Postes & incidents",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Official Command Feed Header
        item {
            Row(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Informations du Commandement",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(
                    onClick = { onNavigate(PncRoutes.OFFICIAL_ALERTS) },
                    modifier = Modifier.testTag("dashboard_all_alerts_button")
                ) {
                    Text("Tout voir")
                }
            }
        }

        // Official Alerts list
        items(officialAlerts.take(4), key = { it.id }) { alert ->
            val pillColors = when (alert.category) {
                OfficialAlertCategory.SECURITE -> semantic.sosContainer to semantic.onSosContainer
                OfficialAlertCategory.AVIS -> semantic.warningContainer to semantic.onWarningContainer
                OfficialAlertCategory.INFO -> semantic.infoContainer to semantic.onInfoContainer
            }
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 5.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .clickable { selectedAlert = alert }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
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
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = alert.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${alert.location} · ${alert.publishedBy}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    // "Plus de services" Modal Sheet
    if (showMoreServicesSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreServicesSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Tous les services PNC Alerte",
                    style = MaterialTheme.typography.titleLarge
                )
                MoreServiceRow(
                    icon = Icons.Rounded.Map,
                    title = "Carte de sécurité",
                    subtitle = "Incidents en cours et postes de police à Kinshasa",
                    onClick = {
                        showMoreServicesSheet = false
                        onNavigate(PncRoutes.INCIDENT_MAP)
                    }
                )
                MoreServiceRow(
                    icon = Icons.Rounded.Gavel,
                    title = "Déposer une plainte",
                    subtitle = "Enregistrement avec récépissé vérifiable",
                    onClick = {
                        showMoreServicesSheet = false
                        onNavigate(PncRoutes.FILE_COMPLAINT)
                    }
                )
                MoreServiceRow(
                    icon = Icons.Rounded.Description,
                    title = "Mes plaintes",
                    subtitle = "Historique et transmission au parquet",
                    onClick = {
                        showMoreServicesSheet = false
                        onNavigate(PncRoutes.COMPLAINTS_HISTORY)
                    }
                )
                MoreServiceRow(
                    icon = Icons.Rounded.QrCodeScanner,
                    title = "Vérifier un document",
                    subtitle = "Contrôler l’authenticité d’une pièce ou récépissé PNC",
                    onClick = {
                        showMoreServicesSheet = false
                        onNavigate(PncRoutes.DOC_VERIFICATION)
                    }
                )
                MoreServiceRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Carte Citoyenne Gold",
                    subtitle = "Votre identifiant citoyen officiel",
                    onClick = {
                        showMoreServicesSheet = false
                        onNavigate(PncRoutes.CITIZEN_CARD)
                    }
                )
                MoreServiceRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Revoir le mode d’emploi",
                    subtitle = "Guide rapide en 5 étapes simples",
                    onClick = {
                        showMoreServicesSheet = false
                        onOpenQuickGuide()
                    }
                )
            }
        }
    }

    selectedAlert?.let { alert ->
        AlertDialog(
            onDismissRequest = { selectedAlert = null },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text(alert.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${alert.location} · ${alert.timeAgo}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = alert.fullDetails,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Source : ${alert.publishedBy}",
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

@Composable
private fun MoreServiceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
