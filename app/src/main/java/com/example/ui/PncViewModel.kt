package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.SecurityAssistantService
import com.example.data.local.PncDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppNotification
import com.example.data.model.AssistantTurn
import com.example.data.model.ChatMessage
import com.example.data.model.Complaint
import com.example.data.model.IncidentReport
import com.example.data.model.MediaAttachment
import com.example.data.model.OfficialAlert
import com.example.data.model.PoliceStation
import com.example.data.model.PncReferenceData
import com.example.data.model.PublicMapIncident
import com.example.data.model.ReportDraft
import com.example.data.model.UserProfile
import com.example.data.model.VerifiableDocument
import com.example.data.repository.PncRepository
import com.example.util.GeoResult
import com.example.util.LocationHelper
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AssistantUiState {
    data object Idle : AssistantUiState
    data object Loading : AssistantUiState
    data class Streaming(val partialText: String) : AssistantUiState
    data object Success : AssistantUiState
    data class Error(val message: String) : AssistantUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class PncViewModel(application: Application) : AndroidViewModel(application) {

    private val db = PncDatabase.getInstance(application)
    private val prefs = SessionPreferences(application)
    private val repository = PncRepository(db)
    private val assistantService = SecurityAssistantService()

    val authUserId: StateFlow<String?> = prefs.authUserId
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val darkMode: StateFlow<Boolean> = prefs.darkMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val quickGuideSeen: StateFlow<Boolean> = prefs.quickGuideSeen
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val offlineSaved: StateFlow<Boolean> = prefs.offlineSaved
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val onboardingDone: StateFlow<Boolean> = prefs.onboardingDone
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val currentUser: StateFlow<UserProfile?> = authUserId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null) else repository.observeUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val officialAlerts: StateFlow<List<OfficialAlert>> = repository.officialAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stations: StateFlow<List<PoliceStation>> = repository.stations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val publicMapIncidents: StateFlow<List<PublicMapIncident>> = repository.publicMapIncidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userReports: StateFlow<List<IncidentReport>> = authUserId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeUserReports(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val userComplaints: StateFlow<List<Complaint>> = authUserId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeUserComplaints(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val notifications: StateFlow<List<AppNotification>> = authUserId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeNotifications(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val unreadCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val chatMessages: StateFlow<List<ChatMessage>> = authUserId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeChatMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _selectedReportId = MutableStateFlow<String?>(null)
    val selectedReport: StateFlow<IncidentReport?> = combine(userReports, _selectedReportId) { reports, selectedId ->
        reports.firstOrNull { it.id == selectedId } ?: reports.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _reportDraft = MutableStateFlow(ReportDraft())
    val reportDraft: StateFlow<ReportDraft> = _reportDraft.asStateFlow()

    private val _mapFocusDistrict = MutableStateFlow<String?>(null)
    val mapFocusDistrict: StateFlow<String?> = _mapFocusDistrict.asStateFlow()

    private val _assistantConversation = MutableStateFlow(
        listOf(
            AssistantTurn(
                id = "welcome",
                role = "model",
                text = "Bonjour ! Je suis l’assistant sécurité PNC Alerte. Posez-moi une question simple sur la sécurité, les numéros d’urgence ou l’utilisation de l’application."
            )
        )
    )
    val assistantConversation: StateFlow<List<AssistantTurn>> = _assistantConversation.asStateFlow()

    private val _assistantUiState = MutableStateFlow<AssistantUiState>(AssistantUiState.Idle)
    val assistantUiState: StateFlow<AssistantUiState> = _assistantUiState.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    init {
        viewModelScope.launch {
            repository.seedInitialData()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun setOnboardingDone() {
        viewModelScope.launch {
            prefs.setOnboardingDone(true)
        }
    }

    fun markQuickGuideSeen() {
        viewModelScope.launch {
            prefs.setQuickGuideSeen(true)
        }
    }

    fun toggleDarkMode(enabled: Boolean? = null) {
        viewModelScope.launch {
            prefs.setDarkMode(enabled ?: !darkMode.value)
        }
    }

    fun setOfflineSaved(saved: Boolean) {
        viewModelScope.launch {
            prefs.setOfflineSaved(saved)
        }
    }

    fun login(
        phone: String?,
        email: String?,
        pin: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val res = repository.loginCitizen(phone, email, pin)
            _authLoading.value = false
            res.onSuccess { user ->
                prefs.setAuthUserId(user.id)
                _reportDraft.value = ReportDraft(anonymous = user.defaultAnonymous)
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Connexion impossible."
            }
        }
    }

    fun register(
        fullName: String,
        phone: String?,
        email: String?,
        pin: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val res = repository.registerCitizen(fullName, phone, email, pin)
            _authLoading.value = false
            res.onSuccess { user ->
                prefs.setAuthUserId(user.id)
                _reportDraft.value = ReportDraft(anonymous = user.defaultAnonymous)
                onSuccess()
            }.onFailure { err ->
                _authError.value = err.message ?: "Inscription impossible."
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            prefs.setAuthUserId(null)
            _selectedReportId.value = null
            _reportDraft.value = ReportDraft()
            onDone()
        }
    }

    fun updateProfile(updated: UserProfile, onDone: () -> Unit = {}) {
        val uid = authUserId.value ?: return
        viewModelScope.launch {
            repository.updateProfile(uid, updated)
            onDone()
        }
    }

    fun updateLanguage(language: AppLanguage) {
        val user = currentUser.value ?: return
        updateProfile(user.copy(language = language))
    }

    fun updateBiometric(enabled: Boolean) {
        val user = currentUser.value ?: return
        updateProfile(user.copy(biometricEnabled = enabled))
    }

    fun updateDefaultAnonymous(enabled: Boolean) {
        val user = currentUser.value ?: return
        updateProfile(user.copy(defaultAnonymous = enabled))
        _reportDraft.value = _reportDraft.value.copy(anonymous = enabled)
    }

    fun updateReportDraft(transform: (ReportDraft) -> ReportDraft) {
        _reportDraft.value = transform(_reportDraft.value)
    }

    fun resetReportDraft() {
        val defAnon = currentUser.value?.defaultAnonymous ?: false
        _reportDraft.value = ReportDraft(anonymous = defAnon)
    }

    fun selectReport(reportId: String) {
        _selectedReportId.value = reportId
    }

    fun setMapFocusDistrict(district: String?) {
        _mapFocusDistrict.value = district
    }

    fun submitReportDraft(onCreated: (IncidentReport) -> Unit) {
        val draft = _reportDraft.value
        val user = currentUser.value
        viewModelScope.launch {
            val coords = resolveCoordinates(draft.location, draft.latitude, draft.longitude)
            val created = repository.createReport(
                user = user,
                category = draft.category.ifBlank { "Incident" },
                description = draft.description.ifBlank { "Signalement citoyen envoyé via PNC Alerte." },
                location = draft.location.ifBlank { user?.commune ?: "Kinshasa" },
                latitude = coords.first,
                longitude = coords.second,
                attachments = draft.attachments,
                anonymous = draft.anonymous,
                contactName = draft.contactName,
                contactPhone = draft.contactPhone
            )
            _selectedReportId.value = created.id
            resetReportDraft()
            onCreated(created)
        }
    }

    fun triggerSosReport(
        location: String,
        latitude: Double?,
        longitude: Double?,
        silentMode: Boolean,
        onCreated: (IncidentReport) -> Unit
    ) {
        val user = currentUser.value
        viewModelScope.launch {
            val effectiveLoc = location.ifBlank { user?.commune ?: "Position GPS citoyenne, Kinshasa" }
            val coords = resolveCoordinates(effectiveLoc, latitude, longitude)
            val created = repository.createReport(
                user = user,
                category = "Urgence SOS",
                description = if (silentMode) {
                    "Alerte SOS déclenchée en mode discret avec géolocalisation immédiate."
                } else {
                    "Alerte SOS immédiate déclenchée depuis le bouton d'urgence citoyen."
                },
                location = effectiveLoc,
                latitude = coords.first,
                longitude = coords.second,
                attachments = emptyList(),
                anonymous = false,
                contactName = user?.fullName,
                contactPhone = user?.phone,
                isSos = true,
                silentAlert = silentMode
            )
            _selectedReportId.value = created.id
            onCreated(created)
        }
    }

    fun triggerSilentAlert(
        location: String,
        latitude: Double?,
        longitude: Double?,
        attachments: List<MediaAttachment>,
        onCreated: (IncidentReport) -> Unit
    ) {
        val user = currentUser.value
        val contacts = listOfNotNull(user?.emergencyContact?.takeIf { it.isNotBlank() })
        viewModelScope.launch {
            val effectiveLoc = location.ifBlank { user?.commune ?: "Position GPS citoyenne, Kinshasa" }
            val coords = resolveCoordinates(effectiveLoc, latitude, longitude)
            val created = repository.createReport(
                user = user,
                category = "Je suis en danger (Silencieux)",
                description = "Alerte silencieuse sans signal sonore. Citoyen possiblement sous contrainte.",
                location = effectiveLoc,
                latitude = coords.first,
                longitude = coords.second,
                attachments = attachments,
                anonymous = false,
                contactName = user?.fullName,
                contactPhone = user?.phone,
                isSos = true,
                silentAlert = true,
                notifyContacts = contacts
            )
            _selectedReportId.value = created.id
            onCreated(created)
        }
    }

    fun submitComplaint(
        type: String,
        location: String,
        description: String,
        attachments: List<String>,
        onCreated: (Complaint) -> Unit
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val created = repository.createComplaint(user, type, location, description, attachments)
            onCreated(created)
        }
    }

    fun toggleFavoriteStation(station: PoliceStation) {
        viewModelScope.launch {
            repository.toggleFavoriteStation(station.id, station.isFavorite)
        }
    }

    fun sendDispatchChat(text: String) {
        val uid = authUserId.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendChatMessage(uid, text, _selectedReportId.value)
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        val uid = authUserId.value ?: return
        viewModelScope.launch {
            repository.markAllNotificationsRead(uid)
        }
    }

    suspend fun verifyDocument(query: String): VerifiableDocument? =
        repository.verifyDocument(query)

    suspend fun fetchCurrentLocation(context: Context): GeoResult? =
        LocationHelper.getBestLastLocationAndAddress(context)

    fun askSecurityAssistant(question: String) {
        val trimmed = question.trim()
        if (trimmed.isEmpty() || _assistantUiState.value is AssistantUiState.Loading ||
            _assistantUiState.value is AssistantUiState.Streaming
        ) {
            return
        }

        val currentHistory = _assistantConversation.value
        val userTurn = AssistantTurn(
            id = "u-${UUID.randomUUID().toString().take(8)}",
            role = "user",
            text = trimmed
        )
        _assistantConversation.value = currentHistory + userTurn
        _assistantUiState.value = AssistantUiState.Loading

        viewModelScope.launch {
            try {
                val stationList = stations.value.ifEmpty { repository.getStationsOnce() }
                val finalReply = assistantService.askSecurityAssistantStream(
                    question = trimmed,
                    history = currentHistory,
                    stations = stationList,
                    onPartialReply = { partial ->
                        _assistantUiState.value = AssistantUiState.Streaming(partial)
                    }
                )
                val cleanReply = finalReply.ifBlank {
                    throw IllegalStateException("L’assistant n’a pas renvoyé de réponse.")
                }
                _assistantConversation.value = _assistantConversation.value + AssistantTurn(
                    id = "m-${UUID.randomUUID().toString().take(8)}",
                    role = "model",
                    text = cleanReply
                )
                _assistantUiState.value = AssistantUiState.Success
            } catch (e: Exception) {
                val friendly = when {
                    e.message?.contains("network", ignoreCase = true) == true ||
                        e.message?.contains("unable to resolve host", ignoreCase = true) == true ->
                        "Connexion internet requise pour contacter l’assistant sécurité. En cas d’urgence, appelez le 112 ou consultez les fiches ci-dessous."
                    e.message?.contains("app check", ignoreCase = true) == true ->
                        "Vérification de sécurité App Check en attente. Utilisez les fiches pratiques ci-dessous ou appelez le 112 en cas d’urgence."
                    else ->
                        "L’assistant sécurité est momentanément indisponible (${e.localizedMessage ?: "erreur réseau"}). Consultez les fiches pratiques ci-dessous ou appelez le 112."
                }
                _assistantUiState.value = AssistantUiState.Error(friendly)
            }
        }
    }

    fun clearAssistantError() {
        if (_assistantUiState.value is AssistantUiState.Error) {
            _assistantUiState.value = AssistantUiState.Idle
        }
    }

    fun dialNumber(context: Context, phoneNumber: String) {
        val clean = phoneNumber.filter { it.isDigit() || it == '+' }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun openMapDirections(context: Context, latitude: Double, longitude: Double, label: String) {
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude(${Uri.encode(label)})")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun resolveCoordinates(
        locationText: String,
        lat: Double?,
        lng: Double?
    ): Pair<Double, Double> {
        if (lat != null && lng != null) return lat to lng
        val lower = locationText.lowercase()
        val match = PncReferenceData.COMMUNE_COORDS.entries.firstOrNull { lower.contains(it.key) }
        return match?.value ?: (-4.325 to 15.322)
    }
}
