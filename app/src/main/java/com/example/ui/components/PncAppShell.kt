package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PncReferenceData
import com.example.data.model.PncRoutes
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.LocalPncSemanticColors
import com.example.ui.theme.SosRed

fun iconForKey(key: String): ImageVector = when (key) {
    "badge" -> Icons.Rounded.Badge
    "emergency" -> Icons.Rounded.Emergency
    "report" -> Icons.Rounded.ReportProblem
    "local_police" -> Icons.Rounded.LocalPolice
    "shield" -> Icons.Rounded.Shield
    "directions_car" -> Icons.Rounded.DirectionsCar
    "lock" -> Icons.Rounded.Lock
    "family_restroom" -> Icons.Rounded.FamilyRestroom
    "local_fire_department" -> Icons.Rounded.LocalFireDepartment
    "child_care" -> Icons.Rounded.ChildCare
    "campaign" -> Icons.Rounded.Campaign
    else -> Icons.Rounded.Security
}

@Composable
fun PncTopHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    darkNavy: Boolean = false,
    trailingContent: @Composable () -> Unit = {}
) {
    val bgColor = if (darkNavy) BrandNavy else MaterialTheme.colorScheme.surfaceContainerLowest
    val contentColor = if (darkNavy) Color.White else MaterialTheme.colorScheme.onSurface
    val subColor = if (darkNavy) Color.White.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        color = bgColor,
        shadowElevation = if (darkNavy) 0.dp else 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Retour",
                        tint = contentColor
                    )
                }
            } else {
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            trailingContent()
        }
    }
}

@Composable
fun PncBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalPncSemanticColors.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.97f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavSlotItem(
                label = "Accueil",
                icon = Icons.Rounded.Home,
                selected = currentRoute == PncRoutes.DASHBOARD,
                onClick = { onNavigate(PncRoutes.DASHBOARD) },
                testTag = "nav_home",
                modifier = Modifier.weight(1f)
            )
            NavSlotItem(
                label = "Signaler",
                icon = Icons.Rounded.ReportProblem,
                selected = currentRoute.startsWith("report_step"),
                onClick = { onNavigate(PncRoutes.REPORT_STEP1) },
                testTag = "nav_report",
                modifier = Modifier.weight(1f)
            )

            // Elevated Center Silent Emergency Button ("Je suis en danger")
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1.15f)
                    .testTag("nav_silent_danger")
                    .clickable(
                        role = Role.Button,
                        onClickLabel = "Je suis en danger",
                        onClick = { onNavigate(PncRoutes.SILENT_ALERT) }
                    )
                    .padding(vertical = 2.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset(y = (-6).dp)
                        .size(52.dp)
                        .shadow(8.dp, CircleShape, ambientColor = semantic.sos, spotColor = semantic.sos)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(semantic.sos, Color(0xFFB71C1C))
                            )
                        )
                        .border(3.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sos,
                        contentDescription = "Alerte silencieuse je suis en danger",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Text(
                    text = "En danger",
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.sos,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.offset(y = (-4).dp)
                )
            }

            NavSlotItem(
                label = "Mes alertes",
                icon = Icons.Rounded.NotificationsActive,
                selected = currentRoute == PncRoutes.MY_ALERTS || currentRoute == PncRoutes.LIVE_TRACKING,
                onClick = { onNavigate(PncRoutes.MY_ALERTS) },
                testTag = "nav_alerts",
                modifier = Modifier.weight(1f)
            )
            NavSlotItem(
                label = "Compte",
                icon = Icons.Rounded.AccountCircle,
                selected = currentRoute == PncRoutes.PROFILE || currentRoute == PncRoutes.CITIZEN_CARD,
                onClick = { onNavigate(PncRoutes.PROFILE) },
                testTag = "nav_profile",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavSlotItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    else Color.Transparent
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) activeColor else inactiveColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = if (selected) activeColor else inactiveColor,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PncSideRail(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        NavigationRailItem(
            selected = currentRoute == PncRoutes.DASHBOARD,
            onClick = { onNavigate(PncRoutes.DASHBOARD) },
            icon = { Icon(Icons.Rounded.Home, contentDescription = "Accueil") },
            label = { Text("Accueil") }
        )
        NavigationRailItem(
            selected = currentRoute.startsWith("report_step"),
            onClick = { onNavigate(PncRoutes.REPORT_STEP1) },
            icon = { Icon(Icons.Rounded.ReportProblem, contentDescription = "Signaler") },
            label = { Text("Signaler") }
        )
        NavigationRailItem(
            selected = currentRoute == PncRoutes.SILENT_ALERT,
            onClick = { onNavigate(PncRoutes.SILENT_ALERT) },
            icon = {
                Icon(
                    Icons.Rounded.Sos,
                    contentDescription = "Je suis en danger",
                    tint = semantic.sos
                )
            },
            label = { Text("En danger", color = semantic.sos) }
        )
        NavigationRailItem(
            selected = currentRoute == PncRoutes.MY_ALERTS,
            onClick = { onNavigate(PncRoutes.MY_ALERTS) },
            icon = { Icon(Icons.Rounded.NotificationsActive, contentDescription = "Mes alertes") },
            label = { Text("Alertes") }
        )
        NavigationRailItem(
            selected = currentRoute == PncRoutes.PROFILE,
            onClick = { onNavigate(PncRoutes.PROFILE) },
            icon = { Icon(Icons.Rounded.AccountCircle, contentDescription = "Compte") },
            label = { Text("Compte") }
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun QuickGuideModal(
    onClose: () -> Unit
) {
    val steps = PncReferenceData.APP_USAGE_STEPS
    var currentIndex by remember { mutableIntStateOf(0) }
    val step = steps[currentIndex]
    val semantic = LocalPncSemanticColors.current

    val accentColor = when (step.tone) {
        "sos" -> semantic.sos
        "success" -> semantic.success
        "warning" -> semantic.warning
        "primary" -> MaterialTheme.colorScheme.primary
        else -> BrandNavy
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .widthIn(max = 460.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(
                        text = "Mode d’emploi · ${currentIndex + 1}/${steps.size}",
                        containerColor = accentColor.copy(alpha = 0.14f),
                        contentColor = accentColor
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("guide_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fermer le guide"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1f) / steps.size },
                    color = accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )

                Spacer(modifier = Modifier.height(22.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(accentColor.copy(alpha = 0.12f))
                    ) {
                        Icon(
                            imageVector = iconForKey(step.iconKey),
                            contentDescription = step.title,
                            tint = accentColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = step.subtitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    steps.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(8.dp)
                                .width(if (idx == currentIndex) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (idx == currentIndex) accentColor
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (currentIndex > 0) {
                        OutlinedButton(
                            onClick = { currentIndex-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("guide_prev_button")
                        ) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Précédent")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onClose,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("guide_skip_button")
                        ) {
                            Text("Passer")
                        }
                    }

                    Button(
                        onClick = {
                            if (currentIndex < steps.lastIndex) currentIndex++ else onClose()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(48.dp)
                            .testTag("guide_next_button")
                    ) {
                        Text(
                            text = if (currentIndex < steps.lastIndex) "Suivant" else "J'ai compris",
                            color = Color.White
                        )
                        if (currentIndex < steps.lastIndex) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
