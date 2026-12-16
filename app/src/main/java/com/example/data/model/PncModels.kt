package com.example.data.model

object PncRoutes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val COMPLETE_PROFILE = "complete_profile"
    const val CITIZEN_CARD = "citizen_card"
    const val DIGITAL_VAULT = "digital_vault"
    const val OFFLINE_MODE = "offline_mode"
    const val DASHBOARD = "dashboard"
    const val OFFICIAL_ALERTS = "official_alerts"
    const val INCIDENT_MAP = "incident_map"
    const val POLICE_STATIONS = "police_stations"
    const val REPORT_STEP1 = "report_step1"
    const val REPORT_STEP2 = "report_step2"
    const val REPORT_STEP3 = "report_step3"
    const val MY_ALERTS = "my_alerts"
    const val FILE_COMPLAINT = "file_complaint"
    const val COMPLAINTS_HISTORY = "complaints_history"
    const val LIVE_TRACKING = "live_tracking"
    const val DOC_VERIFICATION = "doc_verification"
    const val SOS_ALERT = "sos_alert"
    const val SILENT_ALERT = "silent_alert"
    const val PREVENTION_CENTER = "prevention_center"
    const val EMERGENCY_DIRECTORY = "emergency_directory"
    const val DISPATCH_CHAT = "dispatch_chat"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
    const val SETTINGS = "settings"
}

enum class OfficialAlertCategory(val key: String, val label: String) {
    SECURITE("securite", "Sécurité"),
    AVIS("avis", "Avis de recherche"),
    INFO("info", "Info");

    companion object {
        fun fromKey(key: String): OfficialAlertCategory =
            entries.firstOrNull { it.key == key } ?: INFO
    }
}

enum class ReportStatus(val label: String) {
    NOUVELLE("Nouvelle"),
    EN_VERIFICATION("En vérification"),
    CONFIRMEE("Confirmée"),
    AFFECTEE("Affectée à une équipe"),
    INTERVENTION("Intervention en cours"),
    RESOLUE("Résolue"),
    CLOTUREE("Clôturée");

    companion object {
        fun fromLabel(label: String): ReportStatus =
            entries.firstOrNull { it.label == label } ?: NOUVELLE
    }
}

enum class AttachmentType(val key: String) {
    PHOTO("photo"),
    VIDEO("video"),
    AUDIO("audio");

    companion object {
        fun fromKey(key: String): AttachmentType =
            entries.firstOrNull { it.key == key } ?: PHOTO
    }
}

data class MediaAttachment(
    val id: String,
    val type: AttachmentType,
    val name: String,
    val sizeOrDuration: String,
    val uriString: String? = null
)

data class IncidentReport(
    val id: String,
    val reference: String,
    val category: String,
    val description: String,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: String,
    val createdAt: Long,
    val status: ReportStatus,
    val filterKey: String,
    val anonymous: Boolean,
    val reporterId: String? = null,
    val reporterName: String? = null,
    val reporterPhone: String? = null,
    val attachments: List<MediaAttachment> = emptyList(),
    val etaMinutes: Int? = null,
    val patrolUnit: String? = null,
    val assignedStationId: String? = null,
    val validatedBy: String? = null,
    val validationNotes: String? = null,
    val isSos: Boolean = false,
    val silentAlert: Boolean = false,
    val notifiedContacts: List<String> = emptyList()
)

data class PublicMapIncident(
    val id: String,
    val reference: String,
    val category: String,
    val location: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: String,
    val status: ReportStatus,
    val isSos: Boolean
)

enum class ComplaintStatus(val label: String) {
    RECUE("Reçue"),
    ENQUETE("En cours d'enquête"),
    PARQUET("Transmise au parquet"),
    CLOTUREE("Clôturée");

    companion object {
        fun fromLabel(label: String): ComplaintStatus =
            entries.firstOrNull { it.label == label } ?: RECUE
    }
}

data class Complaint(
    val id: String,
    val reference: String,
    val type: String,
    val location: String,
    val description: String,
    val date: String,
    val createdAt: Long,
    val status: ComplaintStatus,
    val attachments: List<String> = emptyList(),
    val assignedStation: String,
    val citizenId: String = "",
    val citizenName: String = "",
    val citizenPhone: String = ""
)

data class OfficialAlert(
    val id: String,
    val title: String,
    val category: OfficialAlertCategory,
    val categoryLabel: String,
    val summary: String,
    val fullDetails: String,
    val location: String,
    val timeAgo: String,
    val icon: String,
    val priority: String,
    val publishedBy: String
)

data class PoliceStation(
    val id: String,
    val name: String,
    val address: String,
    val commune: String,
    val phone: String,
    val hours: String,
    val isFavorite: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val operationalStatus: String = "Opérationnel",
    val activeUnits: Int = 5
)

data class VerifiableDocument(
    val number: String,
    val type: String,
    val holderName: String,
    val issuedBy: String,
    val issuedDate: String,
    val status: String
)

enum class AppLanguage(val label: String) {
    FRANCAIS("Français"),
    LINGALA("Lingala"),
    SWAHILI("Swahili");

    companion object {
        fun fromLabel(label: String): AppLanguage =
            entries.firstOrNull { it.label == label } ?: FRANCAIS
    }
}

data class UserProfile(
    val id: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val commune: String = "Kinshasa",
    val defaultAnonymous: Boolean = false,
    val profileCompleted: Boolean = false,
    val citizenCardId: String = "",
    val dateOfBirth: String = "",
    val placeOfBirth: String = "Kinshasa",
    val docType: String = "Carte d'électeur",
    val docNumber: String = "",
    val nationality: String = "Congolaise (RDC)",
    val profession: String = "",
    val address: String = "",
    val city: String = "Kinshasa",
    val emergencyContact: String = "",
    val photoUri: String = "",
    val biometricEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.FRANCAIS
)

data class ChatMessage(
    val id: String,
    val reportId: String? = null,
    val citizenId: String? = null,
    val sender: String, // "user" | "dispatch"
    val senderName: String = "",
    val text: String,
    val time: String,
    val createdAt: Long
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val createdAt: Long,
    val read: Boolean,
    val targetScreen: String? = null
)

data class ReportDraft(
    val category: String = "Braquage",
    val description: String = "",
    val location: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val attachments: List<MediaAttachment> = emptyList(),
    val anonymous: Boolean = false,
    val contactName: String = "",
    val contactPhone: String = ""
)

data class AssistantTurn(
    val id: String,
    val role: String, // "user" | "model"
    val text: String
)

data class PreventionGuide(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val tips: List<String>,
    val iconKey: String
)

data class EmergencyNumber(
    val id: String,
    val name: String,
    val number: String,
    val description: String,
    val iconKey: String,
    val tone: String
)

data class AppGuideStep(
    val step: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val iconKey: String,
    val tone: String
)

object PncReferenceData {
    val KINSHASA_COMMUNES = listOf(
        "Bandalungwa, Kinshasa",
        "Barumbu, Kinshasa",
        "Bumbu, Kinshasa",
        "Gombe, Kinshasa",
        "Kalamu, Kinshasa",
        "Kasa-Vubu, Kinshasa",
        "Kimbanseke, Kinshasa",
        "Kinshasa, Kinshasa",
        "Kintambo, Kinshasa",
        "Kisenso, Kinshasa",
        "Lemba, Kinshasa",
        "Limete, Kinshasa",
        "Lingwala, Kinshasa",
        "Makala, Kinshasa",
        "Maluku, Kinshasa",
        "Masina, Kinshasa",
        "Matete, Kinshasa",
        "Mont-Ngafula, Kinshasa",
        "Ndjili, Kinshasa",
        "Ngaba, Kinshasa",
        "Ngaliema, Kinshasa",
        "Ngiri-Ngiri, Kinshasa",
        "Nsele, Kinshasa",
        "Selembao, Kinshasa"
    )

    val COMMUNE_COORDS: Map<String, Pair<Double, Double>> = mapOf(
        "bandalungwa" to (-4.3496 to 15.2768),
        "barumbu" to (-4.3168 to 15.3204),
        "bumbu" to (-4.3765 to 15.2912),
        "gombe" to (-4.3042 to 15.3016),
        "kalamu" to (-4.3418 to 15.3054),
        "kasa" to (-4.3411 to 15.2943),
        "kimbanseke" to (-4.4552 to 15.4241),
        "kinshasa" to (-4.3245 to 15.3058),
        "kisenso" to (-4.3958 to 15.3442),
        "kintambo" to (-4.3266 to 15.2724),
        "lemba" to (-4.3976 to 15.3282),
        "limete" to (-4.3534 to 15.3416),
        "lingwala" to (-4.3268 to 15.2966),
        "makala" to (-4.3768 to 15.3078),
        "maluku" to (-4.0512 to 15.5521),
        "masina" to (-4.3834 to 15.3982),
        "matete" to (-4.3871 to 15.3474),
        "mont" to (-4.4215 to 15.2964),
        "ndjili" to (-4.3974 to 15.3782),
        "ngaba" to (-4.3794 to 15.3198),
        "ngaliema" to (-4.3412 to 15.2494),
        "ngiri" to (-4.3612 to 15.2934),
        "nsele" to (-4.1558 to 15.4758),
        "selembao" to (-4.3812 to 15.2784)
    )

    val APP_USAGE_STEPS = listOf(
        AppGuideStep(
            step = 1,
            title = "Votre compte simple",
            subtitle = "Numéro ou e-mail + code à 6 chiffres",
            description = "Entrez dans l’application avec votre nom, votre numéro ou e-mail. Vous pourrez compléter votre profil plus tard dans Mon Compte.",
            iconKey = "badge",
            tone = "navy"
        ),
        AppGuideStep(
            step = 2,
            title = "Bouton SOS urgence",
            subtitle = "Un appui depuis l’accueil",
            description = "En cas de danger, appuyez sur le bouton rouge SOS pour prévenir tout de suite la police avec votre position.",
            iconKey = "emergency",
            tone = "sos"
        ),
        AppGuideStep(
            step = 3,
            title = "Signaler avec preuve",
            subtitle = "Photo, vidéo ou message vocal",
            description = "Choisissez ce qui s’est passé, ajoutez une photo, une vidéo ou un audio, et décidez si vous voulez rester anonyme.",
            iconKey = "report",
            tone = "primary"
        ),
        AppGuideStep(
            step = 4,
            title = "Suivi et messages",
            subtitle = "Réponse directe de la police",
            description = "Regardez l’avancement de vos alertes dans Mes alertes et discutez directement avec un agent de la police.",
            iconKey = "local_police",
            tone = "success"
        ),
        AppGuideStep(
            step = 5,
            title = "Conseils et numéros 112",
            subtitle = "Aide et appels rapides",
            description = "Posez vos questions à l’assistant sécurité dans Conseils, consultez les alertes officielles et appelez le 112, 118 ou 116.",
            iconKey = "shield",
            tone = "warning"
        )
    )

    val PREVENTION_GUIDES = listOf(
        PreventionGuide(
            id = "prev-1",
            category = "Sécurité dans la rue",
            title = "Comment éviter les agressions (Kuluna)",
            summary = "Les bons réflexes le soir et dans les zones peu éclairées.",
            tips = listOf(
                "Passez par les grandes avenues éclairées et prévenez un proche de votre trajet.",
                "En cas d’agression, protégez votre vie avant vos affaires.",
                "Appuyez sur le bouton rouge SOS depuis l’accueil pour envoyer votre position à la police."
            ),
            iconKey = "shield"
        ),
        PreventionGuide(
            id = "prev-2",
            category = "Sur la route",
            title = "En cas d’accident ou de contrôle",
            summary = "Ce qu’il faut faire sur les routes de Kinshasa.",
            tips = listOf(
                "Allumez vos feux de détresse avant de sortir de la voiture.",
                "Prenez des photos des véhicules et des plaques pour votre signalement.",
                "Si quelqu’un s’enfuit après un accident, notez le numéro de plaque et prévenez la police."
            ),
            iconKey = "directions_car"
        ),
        PreventionGuide(
            id = "prev-3",
            category = "Téléphone et argent",
            title = "Éviter les arnaques Mobile Money",
            summary = "Protégez votre argent contre les faux appels et messages.",
            tips = listOf(
                "Ne donnez jamais votre code secret ni les chiffres reçus par SMS à personne.",
                "Vérifiez toujours un document officiel dans l’application avant d’y croire.",
                "Gardez les captures d’écran et le numéro de l’arnaqueur pour porter plainte."
            ),
            iconKey = "lock"
        ),
        PreventionGuide(
            id = "prev-4",
            category = "Famille et enfants",
            title = "Si un proche ou un enfant disparaît",
            summary = "N’attendez pas : agissez tout de suite.",
            tips = listOf(
                "Vous n’avez pas besoin d’attendre 24 heures pour signaler une disparition.",
                "Préparez une photo récente et notez les vêtements portés par la personne.",
                "Appelez tout de suite le 112 ou allez au poste de police le plus proche."
            ),
            iconKey = "family_restroom"
        )
    )

    val EMERGENCY_NUMBERS = listOf(
        EmergencyNumber(
            id = "em-1",
            name = "Police Nationale (Urgence)",
            number = "112",
            description = "Appel gratuit jour et nuit pour toute urgence",
            iconKey = "local_police",
            tone = "primary"
        ),
        EmergencyNumber(
            id = "em-2",
            name = "Pompiers / Incendie",
            number = "118",
            description = "Feu, secours et accidents graves",
            iconKey = "local_fire_department",
            tone = "sos"
        ),
        EmergencyNumber(
            id = "em-3",
            name = "Protection de l’Enfant",
            number = "116",
            description = "Aide gratuite si un enfant est en danger ou disparu",
            iconKey = "child_care",
            tone = "warning"
        )
    )

    val QUICK_AI_QUESTIONS = listOf(
        "Que faire en cas de vol ou agression ?",
        "Comment éviter les arnaques Mobile Money ?",
        "Un proche a disparu, que faire ?",
        "Comment signaler sans donner mon nom ?"
    )
}
