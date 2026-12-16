package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.Complaint
import com.example.data.model.VerifiableDocument
import com.example.ui.components.PncTopHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalPncSemanticColors
import com.example.ui.theme.PncMonoFont
import kotlinx.coroutines.launch

private val COMPLAINT_TYPES = listOf(
    "Vol / Cambriolage",
    "Escroquerie Mobile Money",
    "Perte de pièce officielle",
    "Agression / Menaces",
    "Conflit de voisinage"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileComplaintScreen(
    onSubmitComplaint: (type: String, location: String, description: String, attachments: List<String>) -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    var selectedType by remember { mutableStateOf(COMPLAINT_TYPES.first()) }
    var location by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var attachmentNames by remember { mutableStateOf<List<String>>(emptyList()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            attachmentNames = attachmentNames + "Pièce justificative #${attachmentNames.size + 1}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Déposer une plainte",
            subtitle = "Avec récépissé officiel vérifiable",
            onBack = onBack,
            trailingContent = {
                TextButton(
                    onClick = onOpenHistory,
                    modifier = Modifier.testTag("complaint_history_shortcut")
                ) {
                    Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Historique")
                }
            }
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
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Motif de la plainte", style = MaterialTheme.typography.titleMedium)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    COMPLAINT_TYPES.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = location,
                    onValueChange = {
                        location = it
                        errorMsg = null
                    },
                    label = { Text("Lieu des faits") },
                    placeholder = { Text("Ex : Avenue Kasa-Vubu, Bandalungwa") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_location_input")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        errorMsg = null
                    },
                    label = { Text("Récit détaillé des faits") },
                    placeholder = { Text("Date, heure, personnes ou objets concernés…") },
                    minLines = 4,
                    maxLines = 7,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_description_input")
                )

                OutlinedButton(
                    onClick = {
                        picker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("complaint_attach_button")
                ) {
                    Icon(Icons.Rounded.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (attachmentNames.isEmpty()) "Joindre une preuve (facultatif)"
                        else "${attachmentNames.size} pièce(s) ajoutée(s) · Ajouter"
                    )
                }

                if (!errorMsg.isNullOrBlank()) {
                    Surface(
                        color = semantic.sosContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg.orEmpty(),
                            color = semantic.onSosContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        when {
                            location.trim().length < 3 ->
                                errorMsg = "Indiquez le lieu des faits."
                            description.trim().length < 10 ->
                                errorMsg = "Décrivez les faits plus en détail (au moins 10 caractères)."
                            else -> onSubmitComplaint(selectedType, location.trim(), description.trim(), attachmentNames)
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("complaint_submit_button")
                ) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enregistrer ma plainte", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ComplaintsHistoryScreen(
    complaints: List<Complaint>,
    onNewComplaint: () -> Unit,
    onBack: () -> Unit
) {
    val semantic = LocalPncSemanticColors.current
    var selectedComplaint by remember { mutableStateOf<Complaint?>(null) }

    BackHandler { onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Mes plaintes",
            subtitle = "${complaints.size} dossier(s) officiel(s)",
            onBack = onBack,
            trailingContent = {
                TextButton(onClick = onNewComplaint) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nouvelle")
                }
            }
        )

        if (complaints.isEmpty()) {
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
                    modifier = Modifier.widthIn(max = 380.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Aucune plainte enregistrée", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Chaque plainte déposée génère un récépissé vérifiable par la police.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onNewComplaint,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Déposer une plainte")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(complaints, key = { it.id }) { cmp ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .clickable { selectedComplaint = cmp }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = cmp.reference,
                                    fontFamily = PncMonoFont,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                StatusPill(
                                    text = cmp.status.label,
                                    containerColor = semantic.infoContainer,
                                    contentColor = semantic.onInfoContainer
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(cmp.type, style = MaterialTheme.typography.titleSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                cmp.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "${cmp.assignedStation} · ${cmp.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    selectedComplaint?.let { cmp ->
        AlertDialog(
            onDismissRequest = { selectedComplaint = null },
            title = { Text("Récépissé ${cmp.reference}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Motif : ${cmp.type}", style = MaterialTheme.typography.titleSmall)
                    Text("Lieu : ${cmp.location}", style = MaterialTheme.typography.bodySmall)
                    Text("Statut : ${cmp.status.label}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Commissariat : ${cmp.assignedStation}", style = MaterialTheme.typography.bodySmall)
                    Text(cmp.description, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedComplaint = null }) { Text("Fermer") }
            }
        )
    }
}

@Composable
fun DocVerificationScreen(
    onVerifyNumber: suspend (String) -> VerifiableDocument?,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalPncSemanticColors.current

    var docNumber by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf(false) }
    var resultDoc by remember { mutableStateOf<VerifiableDocument?>(null) }
    var scanHint by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    val qrPreviewLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bmp: Bitmap? ->
        if (bmp != null) {
            scanHint = "Image QR reçue. Si le numéro n’apparaît pas automatiquement, saisissez la référence imprimée (ex : PL-2026-000001)."
        }
    }

    val camPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) qrPreviewLauncher.launch(null)
        else scanHint = "Permission caméra refusée."
    }

    fun runCheck(query: String) {
        scope.launch {
            resultDoc = onVerifyNumber(query)
            searched = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Vérifier un document",
            subtitle = "Contrôle d’authenticité PNC",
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
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Entrez la référence du récépissé ou de l’attestation",
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedTextField(
                            value = docNumber,
                            onValueChange = {
                                docNumber = it
                                searched = false
                            },
                            label = { Text("Numéro de document") },
                            placeholder = { Text("Ex : PL-2026-000001") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("doc_verify_input")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { runCheck(docNumber) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("doc_verify_submit")
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Vérifier")
                            }

                            OutlinedButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) qrPreviewLauncher.launch(null)
                                    else camPermLauncher.launch(Manifest.permission.CAMERA)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(50.dp)
                                    .testTag("doc_scan_qr_button")
                            ) {
                                Icon(Icons.Rounded.QrCodeScanner, contentDescription = "Scanner QR")
                            }
                        }

                        // Sample reference chips for quick verification
                        Text(
                            text = "Exemples enregistrés :",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("PL-2026-000001", "PNC-DOC-2026-884").forEach { sample ->
                                FilterChip(
                                    selected = docNumber.equals(sample, ignoreCase = true),
                                    onClick = {
                                        docNumber = sample
                                        runCheck(sample)
                                    },
                                    label = { Text(sample, fontFamily = PncMonoFont) },
                                    modifier = Modifier.height(48.dp)
                                )
                            }
                        }
                    }
                }

                if (!scanHint.isNullOrBlank()) {
                    Text(
                        text = scanHint.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (searched) {
                    val doc = resultDoc
                    if (doc != null) {
                        Surface(
                            color = semantic.successContainer,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, semantic.success),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = semantic.onSuccessContainer
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Document authentique (${doc.status})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = semantic.onSuccessContainer
                                    )
                                }
                                Text("Référence : ${doc.number}", fontFamily = PncMonoFont, color = semantic.onSuccessContainer)
                                Text("Type : ${doc.type}", color = semantic.onSuccessContainer)
                                Text("Titulaire : ${doc.holderName}", color = semantic.onSuccessContainer)
                                Text("Émis par : ${doc.issuedBy} (${doc.issuedDate})", color = semantic.onSuccessContainer)
                            }
                        }
                    } else {
                        Surface(
                            color = semantic.sosContainer,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(Icons.Rounded.Cancel, contentDescription = null, tint = semantic.onSosContainer)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Aucun document officiel trouvé pour « $docNumber ». Vérifiez le numéro auprès d’un commissariat.",
                                    color = semantic.onSosContainer,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
