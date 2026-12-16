package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AttachmentType
import com.example.data.model.MediaAttachment
import com.example.data.model.UserProfile
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.LocalPncSemanticColors
import com.example.ui.theme.SosRed
import com.example.ui.theme.SosRedDark
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SosAlertScreen(
    user: UserProfile?,
    onFetchLocation: suspend (Context) -> com.example.util.GeoResult?,
    onTriggerSos: (location: String, lat: Double?, lng: Double?, silentMode: Boolean) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var countdown by remember { mutableIntStateOf(5) }
    var silentMode by remember { mutableStateOf(false) }
    var gpsAddress by remember { mutableStateOf(user?.commune ?: "Localisation en cours…") }
    var gpsLat by remember { mutableStateOf<Double?>(null) }
    var gpsLng by remember { mutableStateOf<Double?>(null) }
    var sent by remember { mutableStateOf(false) }

    BackHandler { onCancel() }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            // Re-fetch once permission granted
        }
    }

    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasFine) {
            locationLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
        val geo = onFetchLocation(context)
        if (geo != null) {
            gpsAddress = geo.address
            gpsLat = geo.latitude
            gpsLng = geo.longitude
        } else if (user?.commune?.isNotBlank() == true) {
            gpsAddress = user.commune
        } else {
            gpsAddress = "Kinshasa, RDC"
        }
    }

    LaunchedEffect(countdown, silentMode, sent) {
        if (sent) return@LaunchedEffect
        if (!silentMode && countdown > 0) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_ALARM, 85)
                tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
                delay(260)
                tone.release()
            }
        }
        if (countdown > 0) {
            delay(850)
            countdown--
        } else {
            sent = true
            onTriggerSos(gpsAddress, gpsLat, gpsLng, silentMode)
        }
    }

    val pulse = rememberInfiniteTransition(label = "sosCountdownPulse")
    val ringScale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SosRedDark, SosRed, Color(0xFF7F1D1D))))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 480.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = gpsAddress,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("sos_close_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Annuler SOS", tint = Color.White)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ALERTE SOS EN COURS",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Envoi automatique de votre position à la Police Nationale",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(34.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .scale(ringScale)
                        .size(176.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Text(
                            text = countdown.toString(),
                            fontSize = 62.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SosRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (silentMode) Icons.AutoMirrored.Rounded.VolumeOff
                                else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Mode discret sans bip",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Couper le son de compte à rebours",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }
                        Switch(
                            checked = silentMode,
                            onCheckedChange = { silentMode = it }
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = {
                        if (!sent) {
                            sent = true
                            onTriggerSos(gpsAddress, gpsLat, gpsLng, silentMode)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = SosRed
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("sos_send_now_button")
                ) {
                    Icon(Icons.Rounded.Sos, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Envoyer maintenant", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onCancel,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("sos_cancel_button")
                ) {
                    Text("Annuler l'alerte")
                }
            }
        }
    }
}

@Composable
fun SilentAlertScreen(
    user: UserProfile?,
    onFetchLocation: suspend (Context) -> com.example.util.GeoResult?,
    onSendSilentAlert: (
        location: String,
        lat: Double?,
        lng: Double?,
        attachments: List<MediaAttachment>
    ) -> Unit,
    onCall112: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val semantic = LocalPncSemanticColors.current

    var gpsAddress by remember { mutableStateOf(user?.commune ?: "Position en cours…") }
    var gpsLat by remember { mutableStateOf<Double?>(null) }
    var gpsLng by remember { mutableStateOf<Double?>(null) }
    var alertSent by remember { mutableStateOf(false) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var currentAudioFile by remember { mutableStateOf<File?>(null) }
    var collectedAttachments by remember { mutableStateOf<List<MediaAttachment>>(emptyList()) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    BackHandler { onBack() }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                recorder?.stop()
                recorder?.release()
            }
        }
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch {
                val geo = onFetchLocation(context)
                if (geo != null) {
                    gpsAddress = geo.address
                    gpsLat = geo.latitude
                    gpsLng = geo.longitude
                }
            }
        }
    }

    val cameraPreviewLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val file = File(context.cacheDir, "silent_${System.currentTimeMillis()}.jpg")
            runCatching {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                val att = MediaAttachment(
                    id = "att-${UUID.randomUUID().toString().take(6)}",
                    type = AttachmentType.PHOTO,
                    name = "Capture discrète",
                    sizeOrDuration = "Photo jointe",
                    uriString = Uri.fromFile(file).toString()
                )
                collectedAttachments = collectedAttachments + att
                statusBanner = "Photo discrète ajoutée à votre alerte."
            }
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraPreviewLauncher.launch(null)
        else statusBanner = "Permission caméra refusée."
    }

    fun startAudioCapture() {
        val outFile = File(context.cacheDir, "silent_audio_${System.currentTimeMillis()}.m4a")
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
            currentAudioFile = outFile
            isRecordingAudio = true
            statusBanner = "Enregistrement audio discret actif…"
        }.onFailure {
            statusBanner = "Microphone indisponible sur cet appareil."
        }
    }

    fun stopAudioCapture() {
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        isRecordingAudio = false
        val file = currentAudioFile
        if (file != null && file.exists()) {
            val att = MediaAttachment(
                id = "att-${UUID.randomUUID().toString().take(6)}",
                type = AttachmentType.AUDIO,
                name = "Audio ambiant discret",
                sizeOrDuration = "${(file.length() / 1024).coerceAtLeast(1)} Ko",
                uriString = Uri.fromFile(file).toString()
            )
            collectedAttachments = collectedAttachments + att
            statusBanner = "Note audio ajoutée au signalement."
        }
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startAudioCapture()
        else statusBanner = "Permission microphone refusée."
    }

    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine) {
            val geo = onFetchLocation(context)
            if (geo != null) {
                gpsAddress = geo.address
                gpsLat = geo.latitude
                gpsLng = geo.longitude
            }
        } else {
            locationPermLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Surface(
        color = BrandNavy,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Je suis en danger",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Mode silencieux · Zéro bruit · Zéro flash",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Status Card
                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(
                        1.dp,
                        if (alertSent) semantic.success else semantic.sos.copy(alpha = 0.6f)
                    ),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(
                                    if (alertSent) semantic.success.copy(alpha = 0.22f)
                                    else semantic.sos.copy(alpha = 0.22f)
                                )
                        ) {
                            Icon(
                                imageVector = if (alertSent) Icons.Rounded.CheckCircle else Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (alertSent) Color(0xFF4ADE80) else Color(0xFFFF8A80),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (alertSent) "Alerte silencieuse transmise"
                            else "Prêt à alerter discrètement",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Position détectée : $gpsAddress",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                        if (!user?.emergencyContact.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Contact d’urgence : ${user?.emergencyContact}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFF5D77F)
                            )
                        }
                    }
                }

                // Discreet Evidence Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = if (isRecordingAudio) semantic.sos else Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("silent_audio_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (isRecordingAudio) {
                                        stopAudioCapture()
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) startAudioCapture()
                                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (isRecordingAudio) Icons.Rounded.Stop
                                    else Icons.Rounded.Mic,
                                    contentDescription = if (isRecordingAudio) "Arrêter audio" else "Enregistrer audio",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = if (isRecordingAudio) "Arrêter audio" else "Audio discret",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = if (isRecordingAudio) "Captation active" else "Son ambiant",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("silent_photo_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) cameraPreviewLauncher.launch(null)
                                    else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Photo rapide",
                                    tint = Color.White
                                )
                            }
                            Text(
                                text = "Photo rapide",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = "${collectedAttachments.count { it.type == AttachmentType.PHOTO }} jointe(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                if (!statusBanner.isNullOrBlank()) {
                    Surface(
                        color = Color.White.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = statusBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        if (isRecordingAudio) stopAudioCapture()
                        alertSent = true
                        onSendSilentAlert(gpsAddress, gpsLat, gpsLng, collectedAttachments)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.sos),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("silent_send_button")
                ) {
                    Icon(Icons.Rounded.Sos, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (alertSent) "Mettre à jour & suivre" else "Envoyer alerte silencieuse",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onCall112,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("silent_call_112_button")
                ) {
                    Icon(Icons.Rounded.PhoneInTalk, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Appeler le 112")
                }
            }
        }
    }
}
