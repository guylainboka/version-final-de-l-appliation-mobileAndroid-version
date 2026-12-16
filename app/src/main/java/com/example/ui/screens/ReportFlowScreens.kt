package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AttachmentType
import com.example.data.model.MediaAttachment
import com.example.data.model.PncReferenceData
import com.example.data.model.ReportDraft
import com.example.data.model.UserProfile
import com.example.ui.components.PncTopHeader
import com.example.ui.theme.LocalPncSemanticColors
import com.example.util.GeoResult
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.launch

private data class IncidentCategoryOption(
    val title: String,
    val icon: ImageVector
)

private val INCIDENT_CATEGORIES = listOf(
    IncidentCategoryOption("Braquage", Icons.Rounded.Warning),
    IncidentCategoryOption("Accident", Icons.Rounded.DirectionsCar),
    IncidentCategoryOption("Corruption", Icons.Rounded.Gavel),
    IncidentCategoryOption("Violence", Icons.Rounded.ReportProblem),
    IncidentCategoryOption("Activité suspecte", Icons.Rounded.Security),
    IncidentCategoryOption("Autre urgence", Icons.Rounded.Warning)
)

@Composable
private fun ReportStepProgress(step: Int, title: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Étape $step sur 3",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { step / 3f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportStep1Screen(
    draft: ReportDraft,
    onUpdateDraft: ((ReportDraft) -> ReportDraft) -> Unit,
    onFetchLocation: suspend (Context) -> GeoResult?,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalPncSemanticColors.current

    var showCommuneMenu by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    val locPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch {
                val geo = onFetchLocation(context)
                if (geo != null) {
                    onUpdateDraft {
                        it.copy(
                            location = geo.address,
                            latitude = geo.latitude,
                            longitude = geo.longitude
                        )
                    }
                    gpsStatus = "Position GPS enregistrée"
                } else {
                    gpsStatus = "Signal GPS faible, choisissez une commune."
                }
            }
        } else {
            gpsStatus = "Permission localisation refusée."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Signaler un incident",
            subtitle = "Informations principales",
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
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ReportStepProgress(step = 1, title = "Type & Lieu")

                Text(
                    text = "Que s’est-il passé ?",
                    style = MaterialTheme.typography.titleMedium
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    INCIDENT_CATEGORIES.forEach { cat ->
                        val selected = draft.category == cat.title
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onUpdateDraft { it.copy(category = cat.title) }
                                errorText = null
                            },
                            label = { Text(cat.title) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = draft.location,
                        onValueChange = { text ->
                            onUpdateDraft { it.copy(location = text) }
                            errorText = null
                        },
                        label = { Text("Lieu ou commune à Kinshasa") },
                        placeholder = { Text("Ex : Rond-point Victoire, Kalamu") },
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                        trailingIcon = {
                            IconButton(
                                onClick = { showCommuneMenu = true },
                                modifier = Modifier.testTag("report_commune_dropdown")
                            ) {
                                Icon(Icons.Rounded.MyLocation, contentDescription = "Choisir commune")
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_location_input")
                    )

                    DropdownMenu(
                        expanded = showCommuneMenu,
                        onDismissRequest = { showCommuneMenu = false }
                    ) {
                        PncReferenceData.KINSHASA_COMMUNES.forEach { commune ->
                            DropdownMenuItem(
                                text = { Text(commune) },
                                onClick = {
                                    onUpdateDraft { it.copy(location = commune) }
                                    showCommuneMenu = false
                                    errorText = null
                                }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            scope.launch {
                                val geo = onFetchLocation(context)
                                if (geo != null) {
                                    onUpdateDraft {
                                        it.copy(
                                            location = geo.address,
                                            latitude = geo.latitude,
                                            longitude = geo.longitude
                                        )
                                    }
                                    gpsStatus = "Position GPS enregistrée"
                                } else {
                                    gpsStatus = "Signal GPS indisponible, sélectionnez une commune."
                                }
                            }
                        } else {
                            locPermLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("report_gps_button")
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Utiliser ma position GPS actuelle")
                }

                if (!gpsStatus.isNullOrBlank()) {
                    Text(
                        text = gpsStatus.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = draft.description,
                    onValueChange = { text ->
                        onUpdateDraft { it.copy(description = text) }
                        errorText = null
                    },
                    label = { Text("Description courte") },
                    placeholder = { Text("Expliquez brièvement la situation, les véhicules ou les personnes concernées…") },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_description_input")
                )

                if (!errorText.isNullOrBlank()) {
                    Surface(
                        color = semantic.sosContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            color = semantic.onSosContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        when {
                            draft.location.trim().length < 3 ->
                                errorText = "Précisez le lieu ou la commune de l’incident."
                            draft.description.trim().length < 6 ->
                                errorText = "Ajoutez une brève description (au moins 6 caractères)."
                            else -> onNext()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("report_step1_next")
                ) {
                    Text("Continuer vers les preuves", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ReportStep2Screen(
    draft: ReportDraft,
    onUpdateDraft: ((ReportDraft) -> ReportDraft) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val semantic = LocalPncSemanticColors.current

    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                recorder?.stop()
                recorder?.release()
            }
        }
    }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val isVideo = mime.startsWith("video")
            val att = MediaAttachment(
                id = "att-${UUID.randomUUID().toString().take(6)}",
                type = if (isVideo) AttachmentType.VIDEO else AttachmentType.PHOTO,
                name = if (isVideo) "Vidéo jointe" else "Photo jointe",
                sizeOrDuration = if (isVideo) "Vidéo galerie" else "Photo galerie",
                uriString = uri.toString()
            )
            onUpdateDraft { it.copy(attachments = it.attachments + att) }
            errorText = null
            infoMessage = "Fichier ajouté au signalement."
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val file = File(context.cacheDir, "rep_cam_${System.currentTimeMillis()}.jpg")
            runCatching {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                val att = MediaAttachment(
                    id = "att-${UUID.randomUUID().toString().take(6)}",
                    type = AttachmentType.PHOTO,
                    name = "Photo prise à l'instant",
                    sizeOrDuration = "${(file.length() / 1024).coerceAtLeast(1)} Ko",
                    uriString = Uri.fromFile(file).toString()
                )
                onUpdateDraft { it.copy(attachments = it.attachments + att) }
                errorText = null
                infoMessage = "Photo ajoutée."
            }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
        else infoMessage = "Permission caméra refusée."
    }

    fun startVoiceNote() {
        val outFile = File(context.cacheDir, "rep_voice_${System.currentTimeMillis()}.m4a")
        runCatching {
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setOutputFile(outFile.absolutePath)
            rec.prepare()
            rec.start()
            recorder = rec
            audioFile = outFile
            isRecording = true
            errorText = null
            infoMessage = "Enregistrement vocal en cours…"
        }.onFailure {
            infoMessage = "Microphone indisponible sur cet appareil."
        }
    }

    fun stopVoiceNote() {
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        isRecording = false
        val file = audioFile
        if (file != null && file.exists()) {
            val att = MediaAttachment(
                id = "att-${UUID.randomUUID().toString().take(6)}",
                type = AttachmentType.AUDIO,
                name = "Note vocale citoyenne",
                sizeOrDuration = "${(file.length() / 1024).coerceAtLeast(1)} Ko",
                uriString = Uri.fromFile(file).toString()
            )
            onUpdateDraft { it.copy(attachments = it.attachments + att) }
            infoMessage = "Message vocal ajouté."
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceNote()
        else infoMessage = "Permission microphone refusée."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        PncTopHeader(
            title = "Preuves obligatoires",
            subtitle = "Photo, vidéo ou message vocal",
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
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ReportStepProgress(step = 2, title = "Médias & Audio")

                Surface(
                    color = semantic.infoContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Pour éviter les fausses alertes, joignez au moins une preuve : photo, vidéo ou message vocal expliquant la situation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.onInfoContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EvidenceActionCard(
                        icon = Icons.Rounded.CameraAlt,
                        label = "Appareil photo",
                        subtitle = "Prendre photo",
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) cameraLauncher.launch(null)
                            else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                        },
                        testTag = "evidence_camera_button",
                        modifier = Modifier.weight(1f)
                    )

                    EvidenceActionCard(
                        icon = Icons.Rounded.PhotoLibrary,
                        label = "Galerie",
                        subtitle = "Photo / Vidéo",
                        onClick = {
                            mediaPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        testTag = "evidence_gallery_button",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Voice Note Recorder Card
                Surface(
                    color = if (isRecording) semantic.sosContainer else MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(
                        1.dp,
                        if (isRecording) semantic.sos else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isRecording) {
                                stopVoiceNote()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) startVoiceNote()
                                else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                        .testTag("evidence_audio_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isRecording) semantic.sos
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                contentDescription = if (isRecording) "Arrêter l'enregistrement" else "Enregistrer un vocal",
                                tint = if (isRecording) Color.White else MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isRecording) "Appuyez pour arrêter le vocal"
                                else "Enregistrer un message vocal",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isRecording) semantic.onSosContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isRecording) "Capture microphone active…"
                                else "Décrivez ce que vous voyez à haute voix",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isRecording) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = semantic.sos
                            )
                        }
                    }
                }

                if (!infoMessage.isNullOrBlank()) {
                    Text(
                        text = infoMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (draft.attachments.isNotEmpty()) {
                    Text(
                        text = "Pièces jointes (${draft.attachments.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    draft.attachments.forEach { att ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Icon(
                                    imageVector = when (att.type) {
                                        AttachmentType.PHOTO -> Icons.Rounded.Image
                                        AttachmentType.VIDEO -> Icons.Rounded.VideoLibrary
                                        AttachmentType.AUDIO -> Icons.Rounded.AudioFile
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(att.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        att.sizeOrDuration,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        onUpdateDraft {
                                            it.copy(attachments = it.attachments.filterNot { item -> item.id == att.id })
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Retirer la pièce",
                                        tint = semantic.sos
                                    )
                                }
                            }
                        }
                    }
                }

                if (!errorText.isNullOrBlank()) {
                    Surface(
                        color = semantic.sosContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorText.orEmpty(),
                            color = semantic.onSosContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isRecording) stopVoiceNote()
                        if (draft.attachments.isEmpty()) {
                            errorText = "Ajoutez au moins une photo, vidéo ou note vocale pour continuer."
                        } else {
                            onNext()
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("report_step2_next")
                ) {
                    Text("Vérifier et envoyer", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun EvidenceActionCard(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ReportStep3Screen(
    user: UserProfile?,
    draft: ReportDraft,
    onUpdateDraft: ((ReportDraft) -> ReportDraft) -> Unit,
    onSubmit: () -> Unit,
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
            title = "Confirmation",
            subtitle = "Identité & envoi au Commandement",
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
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ReportStepProgress(step = 3, title = "Validation finale")

                // Summary Card
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Récapitulatif du signalement",
                            style = MaterialTheme.typography.titleMedium
                        )
                        SummaryLine("Catégorie", draft.category)
                        SummaryLine("Lieu", draft.location)
                        SummaryLine("Description", draft.description)
                        SummaryLine("Preuves jointes", "${draft.attachments.size} fichier(s)")
                    }
                }

                // Anonymity Toggle
                Surface(
                    color = if (draft.anonymous) semantic.successContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonOff,
                                contentDescription = null,
                                tint = if (draft.anonymous) semantic.onSuccessContainer
                                else MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Rester anonyme",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Votre nom et numéro ne seront pas transmis",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = draft.anonymous,
                            onCheckedChange = { checked ->
                                onUpdateDraft { it.copy(anonymous = checked) }
                            },
                            modifier = Modifier.testTag("report_anonymous_switch")
                        )
                    }
                }

                if (!draft.anonymous) {
                    OutlinedTextField(
                        value = draft.contactName.ifBlank { user?.fullName.orEmpty() },
                        onValueChange = { name -> onUpdateDraft { it.copy(contactName = name) } },
                        label = { Text("Nom de contact (facultatif)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = draft.contactPhone.ifBlank { user?.phone.orEmpty() },
                        onValueChange = { phone -> onUpdateDraft { it.copy(contactPhone = phone) } },
                        label = { Text("Téléphone de rappel (facultatif)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = onSubmit,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("report_submit_button")
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Envoyer à la Police Nationale", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
