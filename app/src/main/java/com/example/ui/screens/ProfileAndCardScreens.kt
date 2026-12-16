package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.Complaint
import com.example.data.model.PncRoutes
import com.example.data.model.UserProfile
import com.example.ui.components.PncTopHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldMid
import com.example.ui.theme.LocalPncSemanticColors
import com.example.ui.theme.PncMonoFont

@Composable
fun AccountProfileScreen(
    user: UserProfile?,
    reportsCount: Int,
    complaintsCount: Int,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            PncTopHeader(
                title = "Mon Compte",
                subtitle = user?.commune ?: "Kinshasa, RDC",
                darkNavy = true,
                trailingContent = {
                    IconButton(
                        onClick = { onNavigate(PncRoutes.SETTINGS) },
                        modifier = Modifier.testTag("profile_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Paramètres",
                            tint = Color.White
                        )
                    }
                }
            )
        }

        // Identity Card Header
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(BrandNavy)
                                .border(2.dp, GoldMid, CircleShape)
                        ) {
                            if (!user?.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = user?.photoUri,
                                    contentDescription = "Photo de profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                val initials = user?.fullName
                                    ?.split(" ")
                                    ?.filter { it.isNotBlank() }
                                    ?.take(2)
                                    ?.joinToString("") { it.first().uppercase() }
                                    ?.ifBlank { "CN" } ?: "CN"
                                Text(
                                    text = initials,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.fullName?.ifBlank { "Citoyen RDC" } ?: "Citoyen RDC",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = user?.phone?.takeIf { it.isNotBlank() }?.let { "+243 $it" }
                                    ?: user?.email.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                text = if (user?.profileCompleted == true) "Carte Gold active"
                                else "Profil à compléter",
                                containerColor = if (user?.profileCompleted == true) Color(0xFFFEF3C7)
                                else semantic.warningContainer,
                                contentColor = if (user?.profileCompleted == true) GoldDark
                                else semantic.onWarningContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        StatCounterBox(
                            label = "Signalements",
                            value = reportsCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        StatCounterBox(
                            label = "Plaintes",
                            value = complaintsCount.toString(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                ProfileMenuRow(
                    icon = Icons.Rounded.Badge,
                    title = if (user?.profileCompleted == true) "Modifier mon profil citoyen"
                    else "Compléter mon profil citoyen",
                    subtitle = "Identité, adresse et contact d’urgence",
                    onClick = { onNavigate(PncRoutes.COMPLETE_PROFILE) },
                    testTag = "profile_complete_row"
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Ma Carte Citoyenne Gold",
                    subtitle = user?.citizenCardId?.ifBlank { "Générer ma carte avec QR" } ?: "Carte numérique officielle",
                    onClick = { onNavigate(PncRoutes.CITIZEN_CARD) },
                    testTag = "profile_card_row"
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Description,
                    title = "Mes plaintes",
                    subtitle = "Suivi et récépissés déposés",
                    onClick = { onNavigate(PncRoutes.COMPLAINTS_HISTORY) },
                    testTag = "profile_complaints_row"
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.FolderShared,
                    title = "Coffre-fort numérique",
                    subtitle = "Vos attestations et récépissés enregistrés",
                    onClick = { onNavigate(PncRoutes.DIGITAL_VAULT) },
                    testTag = "profile_vault_row"
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.CloudOff,
                    title = "Mode hors ligne",
                    subtitle = "Sauvegarde locale et accès d’urgence sans réseau",
                    onClick = { onNavigate(PncRoutes.OFFLINE_MODE) },
                    testTag = "profile_offline_row"
                )
                ProfileMenuRow(
                    icon = Icons.Rounded.Settings,
                    title = "Paramètres & Langue",
                    subtitle = "Mode sombre, confidentialité, anonymat",
                    onClick = { onNavigate(PncRoutes.SETTINGS) },
                    testTag = "profile_settings_row"
                )

                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onLogout,
                    border = BorderStroke(1.dp, semantic.sos.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = semantic.sos),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("profile_logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Se déconnecter")
                }
            }
        }
    }
}

@Composable
private fun StatCounterBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag)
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
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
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
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CompleteProfileScreen(
    user: UserProfile?,
    onSave: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember(user) { mutableStateOf(user?.fullName.orEmpty()) }
    var docType by remember(user) { mutableStateOf(user?.docType ?: "Carte d'électeur") }
    var docNumber by remember(user) { mutableStateOf(user?.docNumber.orEmpty()) }
    var dateOfBirth by remember(user) { mutableStateOf(user?.dateOfBirth.orEmpty()) }
    var commune by remember(user) { mutableStateOf(user?.commune ?: "Gombe, Kinshasa") }
    var address by remember(user) { mutableStateOf(user?.address.orEmpty()) }
    var profession by remember(user) { mutableStateOf(user?.profession.orEmpty()) }
    var emergencyContact by remember(user) { mutableStateOf(user?.emergencyContact.orEmpty()) }
    var photoUri by remember(user) { mutableStateOf(user?.photoUri.orEmpty()) }

    BackHandler { onBack() }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Profil citoyen",
            subtitle = "Pour activer votre Carte Gold PNC",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                // Avatar + Quick Document Autofill helper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(BrandNavy)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        if (photoUri.isNotBlank()) {
                            AsyncImage(
                                model = photoUri,
                                contentDescription = "Photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = "Choisir photo", tint = Color.White)
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            docType = "Carte d'électeur"
                            if (docNumber.isBlank()) docNumber = "RDC-KIN-2026-4418"
                            if (dateOfBirth.isBlank()) dateOfBirth = "14/05/1992"
                            if (address.isBlank()) address = "Av. de la Justice n°12"
                            if (profession.isBlank()) profession = "Commerçant(e)"
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoFixHigh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pré-remplir pièce d'identité")
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Nom complet") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = docNumber,
                    onValueChange = { docNumber = it },
                    label = { Text("N° $docType") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = dateOfBirth,
                    onValueChange = { dateOfBirth = it },
                    label = { Text("Date de naissance (JJ/MM/AAAA)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = commune,
                    onValueChange = { commune = it },
                    label = { Text("Commune") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Adresse complète") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = profession,
                    onValueChange = { profession = it },
                    label = { Text("Profession") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyContact,
                    onValueChange = { emergencyContact = it },
                    label = { Text("Contact d'urgence (+243 ...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val base = user ?: UserProfile()
                        onSave(
                            base.copy(
                                fullName = fullName.trim().ifBlank { base.fullName },
                                docType = docType,
                                docNumber = docNumber.trim(),
                                dateOfBirth = dateOfBirth.trim(),
                                commune = commune.trim(),
                                address = address.trim(),
                                profession = profession.trim(),
                                emergencyContact = emergencyContact.trim(),
                                photoUri = photoUri,
                                profileCompleted = true
                            )
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("profile_save_button")
                ) {
                    Text("Enregistrer et activer ma Carte Gold", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CitizenCardGoldScreen(
    user: UserProfile?,
    onCompleteProfile: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val cardId = user?.citizenCardId?.ifBlank { "PNC-CIT-2026-8841" } ?: "PNC-CIT-2026-8841"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Carte Citoyenne Gold",
            subtitle = "République Démocratique du Congo · PNC",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Gold Gradient Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GoldLight, GoldMid, Color(0xFFC59B27))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.pnc_crest),
                                contentDescription = "Emblème PNC",
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "CARTE CITOYENNE OR",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrandNavy,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Police Nationale Congolaise",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandNavy.copy(alpha = 0.8f)
                                )
                            }
                        }
                        Text(
                            text = "RDC",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandNavy,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(BrandNavy)
                                .border(2.dp, Color.White, RoundedCornerShape(16.dp))
                        ) {
                            if (!user?.photoUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = user?.photoUri,
                                    contentDescription = "Photo citoyen",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = user?.fullName?.take(2)?.uppercase() ?: "CN",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user?.fullName?.ifBlank { "Citoyen RDC" } ?: "Citoyen RDC",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrandNavy,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = user?.commune ?: "Kinshasa, RDC",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrandNavy.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = cardId,
                                fontFamily = PncMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavy
                            )
                        }

                        // Deterministic vector QR code representation
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                                val cell = size.width / 7f
                                val seed = cardId.hashCode()
                                for (r in 0 until 7) {
                                    for (c in 0 until 7) {
                                        val isCorner = (r < 2 && c < 2) || (r < 2 && c > 4) || (r > 4 && c < 2)
                                        val bit = ((seed shr ((r * 7 + c) % 31)) and 1) == 1
                                        if (isCorner || bit) {
                                            drawRect(
                                                color = BrandNavy,
                                                topLeft = Offset(c * cell, r * cell),
                                                size = Size(cell * 0.88f, cell * 0.88f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Pièce : ${user?.docType ?: "Carte d'électeur"} ${user?.docNumber?.ifBlank { "Non renseignée" } ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrandNavy.copy(alpha = 0.88f)
                    )
                }
            }

            if (user?.profileCompleted != true) {
                Button(
                    onClick = onCompleteProfile,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Compléter mes informations")
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    user: UserProfile?,
    darkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onToggleDefaultAnonymous: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenQuickGuide: () -> Unit,
    onBack: () -> Unit
) {
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var rating by remember { mutableIntStateOf(5) }
    var feedbackNote by remember { mutableStateOf("") }
    var feedbackSubmitted by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Paramètres",
            subtitle = "Préférences et confidentialité",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
            ) {
                SettingSwitchCard(
                    icon = Icons.Rounded.DarkMode,
                    title = "Mode sombre",
                    subtitle = "Interface confortable la nuit",
                    checked = darkMode,
                    onCheckedChange = onToggleDarkMode,
                    testTag = "settings_dark_switch"
                )
                SettingSwitchCard(
                    icon = Icons.Rounded.PersonOff,
                    title = "Signalement anonyme par défaut",
                    subtitle = "Masque votre identité lors des signalements",
                    checked = user?.defaultAnonymous == true,
                    onCheckedChange = onToggleDefaultAnonymous,
                    testTag = "settings_anon_switch"
                )
                SettingSwitchCard(
                    icon = Icons.Rounded.Fingerprint,
                    title = "Verrouillage biométrique",
                    subtitle = "Protéger l’accès à votre Carte Gold",
                    checked = user?.biometricEnabled != false,
                    onCheckedChange = onToggleBiometric,
                    testTag = "settings_bio_switch"
                )

                // Language picker
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Langue de l’application", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = (user?.language ?: AppLanguage.FRANCAIS) == lang,
                                    onClick = { onSelectLanguage(lang) },
                                    label = { Text(lang.label) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }

                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Mode d’emploi rapide",
                    subtitle = "Revoir le guide citoyen en 5 étapes",
                    onClick = onOpenQuickGuide,
                    testTag = "settings_guide_row"
                )

                ProfileMenuRow(
                    icon = Icons.Rounded.Star,
                    title = "Donner votre avis",
                    subtitle = "Aidez-nous à améliorer PNC Alerte",
                    onClick = { showFeedbackDialog = true },
                    testTag = "settings_feedback_row"
                )
            }
        }
    }

    if (showFeedbackDialog) {
        AlertDialog(
            onDismissRequest = { showFeedbackDialog = false },
            title = { Text("Votre avis sur PNC Alerte") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$star étoiles",
                                    tint = if (star <= rating) GoldMid else MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = feedbackNote,
                        onValueChange = { feedbackNote = it },
                        label = { Text("Commentaire (facultatif)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (feedbackSubmitted) {
                        Text(
                            text = "Merci pour votre retour citoyen !",
                            color = LocalPncSemanticColors.current.success,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        feedbackSubmitted = true
                        showFeedbackDialog = false
                    }
                ) {
                    Text("Envoyer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFeedbackDialog = false }) { Text("Fermer") }
            }
        )
    }
}

@Composable
private fun SettingSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
fun DigitalVaultScreen(
    user: UserProfile?,
    complaints: List<Complaint>,
    onOpenCitizenCard: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Coffre-fort numérique",
            subtitle = "Documents officiels conservés sur l’appareil",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, GoldMid.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCitizenCard)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = null, tint = GoldDark, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Carte Citoyenne Gold", style = MaterialTheme.typography.titleSmall)
                            Text(
                                user?.citizenCardId?.ifBlank { "Non activée" } ?: "Non activée",
                                fontFamily = PncMonoFont,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }
            }

            items(complaints, key = { it.id }) { cmp ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(cmp.reference, fontFamily = PncMonoFont, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("Récépissé · ${cmp.type}", style = MaterialTheme.typography.titleSmall)
                        Text("${cmp.assignedStation} · ${cmp.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineModeScreen(
    offlineSaved: Boolean,
    onToggleOfflineSaved: (Boolean) -> Unit,
    onCall112: () -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Mode hors ligne",
            subtitle = "Continuité sans connexion internet",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                color = if (offlineSaved) semantic.successContainer else semantic.warningContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = if (offlineSaved) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = if (offlineSaved) semantic.onSuccessContainer else semantic.onWarningContainer,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (offlineSaved) "Données de secours prêtes hors ligne"
                            else "Synchronisation hors ligne désactivée",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Les commissariats de Kinshasa, vos dossiers et les numéros 112/118/116 restent accessibles sans internet.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            SettingSwitchCard(
                icon = Icons.Rounded.CloudDone,
                title = "Conserver les fiches et postes hors ligne",
                subtitle = "Enregistrement local sécurisé sur votre téléphone",
                checked = offlineSaved,
                onCheckedChange = onToggleOfflineSaved,
                testTag = "offline_mode_switch"
            )

            Button(
                onClick = onCall112,
                colors = ButtonDefaults.buttonColors(containerColor = semantic.sos),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("Appeler le 112 sans internet", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
