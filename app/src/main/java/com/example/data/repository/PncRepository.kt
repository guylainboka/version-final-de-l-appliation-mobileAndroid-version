package com.example.data.repository

import com.example.data.local.ChatMessageEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.OfficialAlertEntity
import com.example.data.local.PncDatabase
import com.example.data.local.ReportEntity
import com.example.data.local.StationEntity
import com.example.data.local.UserEntity
import com.example.data.local.VerifiableDocumentEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppNotification
import com.example.data.model.AttachmentType
import com.example.data.model.ChatMessage
import com.example.data.model.Complaint
import com.example.data.model.ComplaintStatus
import com.example.data.model.IncidentReport
import com.example.data.model.MediaAttachment
import com.example.data.model.OfficialAlert
import com.example.data.model.OfficialAlertCategory
import com.example.data.model.PoliceStation
import com.example.data.model.PublicMapIncident
import com.example.data.model.ReportStatus
import com.example.data.model.UserProfile
import com.example.data.model.VerifiableDocument
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class PncRepository(private val db: PncDatabase) {

    val officialAlerts: Flow<List<OfficialAlert>> =
        db.officialAlertDao().observeAlerts().map { list -> list.map { it.toDomain() } }

    val stations: Flow<List<PoliceStation>> =
        db.stationDao().observeStations().map { list -> list.map { it.toDomain() } }

    val publicMapIncidents: Flow<List<PublicMapIncident>> =
        db.reportDao().observePublicMapReports().map { list ->
            list.map {
                PublicMapIncident(
                    id = it.id,
                    reference = it.reference,
                    category = it.category,
                    location = it.location,
                    latitude = it.latitude,
                    longitude = it.longitude,
                    timestamp = it.timestamp,
                    status = ReportStatus.fromLabel(it.status),
                    isSos = it.isSos
                )
            }
        }

    fun observeUser(userId: String): Flow<UserProfile?> =
        db.userDao().observeUser(userId).map { it?.toDomain() }

    fun observeUserReports(userId: String): Flow<List<IncidentReport>> =
        db.reportDao().observeUserReports(userId).map { list -> list.map { it.toDomain() } }

    fun observeUserComplaints(userId: String): Flow<List<Complaint>> =
        db.complaintDao().observeUserComplaints(userId).map { list -> list.map { it.toDomain() } }

    fun observeNotifications(userId: String): Flow<List<AppNotification>> =
        db.notificationDao().observeNotifications(userId).map { list -> list.map { it.toDomain() } }

    fun observeChatMessages(userId: String): Flow<List<ChatMessage>> =
        db.chatDao().observeMessages(userId).map { list -> list.map { it.toDomain() } }

    suspend fun getStationsOnce(): List<PoliceStation> =
        db.stationDao().getAll().map { it.toDomain() }

    suspend fun seedInitialData() {
        val now = System.currentTimeMillis()
        if (db.officialAlertDao().count() == 0) {
            db.officialAlertDao().insertAllIgnore(
                listOf(
                    OfficialAlertEntity(
                        id = "oa-seed-1",
                        title = "Patrouilles renforcées ce soir à Gombe et Lingwala",
                        category = "securite",
                        categoryLabel = "Sécurité",
                        summary = "Des équipes mobiles circulent dès 20h sur les grands axes.",
                        fullDetails = "Le Centre de Commandement de Kinshasa déploie des équipes supplémentaires le long du Boulevard du 30 Juin, de l’avenue Huileries et autour de Lingwala. En cas de situation suspecte, utilisez le bouton SOS ou le 112.",
                        location = "Gombe & Lingwala",
                        createdAt = now - 18 * 60_000L,
                        timeAgo = "Il y a 18 min",
                        icon = "warning",
                        priority = "high",
                        publishedBy = "Centre de Commandement PNC"
                    ),
                    OfficialAlertEntity(
                        id = "oa-seed-2",
                        title = "Circulation ralentie sur le Boulevard Lumumba",
                        category = "info",
                        categoryLabel = "Info",
                        summary = "Travaux et contrôle routier au niveau de Limete 1ère Rue.",
                        fullDetails = "Une déviation temporaire est mise en place entre l’échangeur de Limete et la 1ère Rue suite à des travaux sur la chaussée. Les agents de la police routière orientent les conducteurs.",
                        location = "Limete, Kinshasa",
                        createdAt = now - 52 * 60_000L,
                        timeAgo = "Il y a 52 min",
                        icon = "campaign",
                        priority = "medium",
                        publishedBy = "Direction Circulation Routière PNC"
                    ),
                    OfficialAlertEntity(
                        id = "oa-seed-3",
                        title = "Attention aux faux messages Mobile Money",
                        category = "avis",
                        categoryLabel = "Avis",
                        summary = "Ne donnez jamais votre code secret par téléphone ou SMS.",
                        fullDetails = "Plusieurs plaintes signalent des appels se faisant passer pour des opérateurs afin de voler votre argent mobile. La police ne demande jamais votre code secret. Signalez tout numéro suspect dans l’application.",
                        location = "Toute la ville de Kinshasa",
                        createdAt = now - 2 * 3600_000L,
                        timeAgo = "Il y a 2 h",
                        icon = "search",
                        priority = "high",
                        publishedBy = "Cellule Prévention PNC"
                    ),
                    OfficialAlertEntity(
                        id = "oa-seed-4",
                        title = "Sécurité aux sorties des écoles",
                        category = "info",
                        categoryLabel = "Info",
                        summary = "Présence policière devant les établissements entre 12h et 17h.",
                        fullDetails = "Des agents sont positionnés aux carrefours des principales écoles de Bandalungwa, Kalamu et Lemba pour protéger les élèves et faciliter la traversée.",
                        location = "Bandalungwa, Kalamu & Lemba",
                        createdAt = now - 5 * 3600_000L,
                        timeAgo = "Il y a 5 h",
                        icon = "campaign",
                        priority = "normal",
                        publishedBy = "Centre de Commandement PNC"
                    )
                )
            )
        }

        if (db.stationDao().count() == 0) {
            db.stationDao().insertAllIgnore(
                listOf(
                    StationEntity(
                        id = "st-gombe",
                        name = "Commissariat Central de la Gombe",
                        address = "Avenue de la Justice, près du Palais de Justice",
                        commune = "Gombe",
                        phone = "+243 81 555 0112",
                        hours = "Ouvert 24h/24",
                        isFavorite = true,
                        latitude = -4.3095,
                        longitude = 15.3012,
                        operationalStatus = "Opérationnel",
                        activeUnits = 8
                    ),
                    StationEntity(
                        id = "st-kalamu",
                        name = "Commissariat de Kalamu (Victoire)",
                        address = "Rond-point Victoire, Avenue Kasa-Vubu",
                        commune = "Kalamu",
                        phone = "+243 81 555 0118",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3389,
                        longitude = 15.3119,
                        operationalStatus = "Opérationnel",
                        activeUnits = 6
                    ),
                    StationEntity(
                        id = "st-limete",
                        name = "Commissariat de Limete (7e Rue)",
                        address = "Boulevard Lumumba, 7e Rue Résidentiel",
                        commune = "Limete",
                        phone = "+243 81 555 0124",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3492,
                        longitude = 15.3418,
                        operationalStatus = "Opérationnel",
                        activeUnits = 5
                    ),
                    StationEntity(
                        id = "st-kintambo",
                        name = "Commissariat de Kintambo Magasin",
                        address = "Avenue Kasa-Vubu / Rond-point Kintambo",
                        commune = "Kintambo",
                        phone = "+243 81 555 0130",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3264,
                        longitude = 15.2768,
                        operationalStatus = "Opérationnel",
                        activeUnits = 5
                    ),
                    StationEntity(
                        id = "st-ngaliema",
                        name = "Sous-Commissariat de Ngaliema (UPN)",
                        address = "Route de Matadi, Arrêt UPN",
                        commune = "Ngaliema",
                        phone = "+243 81 555 0136",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3658,
                        longitude = 15.2494,
                        operationalStatus = "Alerte renforcée",
                        activeUnits = 4
                    ),
                    StationEntity(
                        id = "st-lemba",
                        name = "Commissariat de Lemba (Terminus)",
                        address = "Avenue de l’Université, Terminus Lemba",
                        commune = "Lemba",
                        phone = "+243 81 555 0142",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3974,
                        longitude = 15.3247,
                        operationalStatus = "Opérationnel",
                        activeUnits = 5
                    ),
                    StationEntity(
                        id = "st-matete",
                        name = "Commissariat de Matete",
                        address = "Quartier Tomba, près du Marché Matete",
                        commune = "Matete",
                        phone = "+243 81 555 0148",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3915,
                        longitude = 15.3512,
                        operationalStatus = "Opérationnel",
                        activeUnits = 4
                    ),
                    StationEntity(
                        id = "st-ndjili",
                        name = "Commissariat de Ndjili (Ste Thérèse)",
                        address = "Boulevard Lumumba, Quartier 7 Ndjili",
                        commune = "Ndjili",
                        phone = "+243 81 555 0154",
                        hours = "Ouvert 24h/24",
                        isFavorite = false,
                        latitude = -4.3894,
                        longitude = 15.3886,
                        operationalStatus = "Opérationnel",
                        activeUnits = 6
                    )
                )
            )
        }

        if (db.reportDao().countSeedReports() == 0) {
            db.reportDao().insertAllIgnore(
                listOf(
                    ReportEntity(
                        id = "rep-seed-map-1",
                        reference = "PNC-2026-000101",
                        category = "Accident",
                        description = "Ralentissement suite à un accrochage près de la 1ère Rue Limete. Équipe routière sur place.",
                        location = "Limete 1ère Rue, Kinshasa",
                        latitude = -4.3422,
                        longitude = 15.3358,
                        timestamp = formatTimestampFr(now - 25 * 60_000L),
                        createdAt = now - 25 * 60_000L,
                        status = ReportStatus.INTERVENTION.label,
                        filterKey = "encours",
                        anonymous = true,
                        reporterId = null,
                        reporterName = null,
                        reporterPhone = null,
                        attachmentsJson = "[]",
                        etaMinutes = 4,
                        patrolUnit = "Patrouille Limete-02",
                        assignedStationId = "st-limete",
                        validatedBy = "Centre de Commandement",
                        validationNotes = null,
                        isSos = false,
                        silentAlert = false,
                        notifiedContactsJson = "[]"
                    ),
                    ReportEntity(
                        id = "rep-seed-map-2",
                        reference = "PNC-2026-000102",
                        category = "Activité suspecte",
                        description = "Zone sous surveillance renforcée signalée au Commandement.",
                        location = "Rond-point Victoire, Kalamu",
                        latitude = -4.3401,
                        longitude = 15.3135,
                        timestamp = formatTimestampFr(now - 45 * 60_000L),
                        createdAt = now - 45 * 60_000L,
                        status = ReportStatus.CONFIRMEE.label,
                        filterKey = "encours",
                        anonymous = true,
                        reporterId = null,
                        reporterName = null,
                        reporterPhone = null,
                        attachmentsJson = "[]",
                        etaMinutes = null,
                        patrolUnit = null,
                        assignedStationId = "st-kalamu",
                        validatedBy = "Centre de Commandement",
                        validationNotes = null,
                        isSos = false,
                        silentAlert = false,
                        notifiedContactsJson = "[]"
                    )
                )
            )
        }

        if (db.verifiableDocumentDao().count() == 0) {
            db.verifiableDocumentDao().insertAllIgnore(
                listOf(
                    VerifiableDocumentEntity(
                        number = "PL-2026-000001",
                        type = "Récépissé de dépôt de plainte",
                        holderName = "Jean-Paul Kabila",
                        issuedBy = "Commissariat Central de la Gombe",
                        issuedDate = "14/12/2026",
                        status = "Valide",
                        createdAt = now
                    ),
                    VerifiableDocumentEntity(
                        number = "PNC-DOC-2026-884",
                        type = "Attestation de perte de pièce",
                        holderName = "Marie Nsimba",
                        issuedBy = "Commissariat de Kalamu (Victoire)",
                        issuedDate = "10/12/2026",
                        status = "Valide",
                        createdAt = now
                    ),
                    VerifiableDocumentEntity(
                        number = "PNC-CIT-2026-8841",
                        type = "Carte Citoyenne Or PNC",
                        holderName = "Citoyen Kinshasa",
                        issuedBy = "Direction Générale PNC",
                        issuedDate = "01/12/2026",
                        status = "Valide",
                        createdAt = now
                    )
                )
            )
        }
    }

    suspend fun registerCitizen(
        fullName: String,
        phone: String?,
        email: String?,
        pin: String
    ): Result<UserProfile> {
        val cleanPhone = normalizePhone(phone.orEmpty())
        val cleanEmail = email.orEmpty().trim().lowercase(Locale.ROOT)
        if (cleanPhone.isNotEmpty() && db.userDao().getByPhone(cleanPhone) != null) {
            return Result.failure(IllegalArgumentException("Ce numéro de téléphone est déjà enregistré."))
        }
        if (cleanEmail.isNotEmpty() && db.userDao().getByEmail(cleanEmail) != null) {
            return Result.failure(IllegalArgumentException("Cette adresse e-mail est déjà enregistrée."))
        }

        val now = System.currentTimeMillis()
        val id = "usr-${UUID.randomUUID().toString().take(8)}"
        val entity = UserEntity(
            id = id,
            fullName = fullName.trim(),
            phone = cleanPhone,
            email = cleanEmail,
            commune = "Kinshasa, Kinshasa",
            defaultAnonymous = false,
            pinHash = hashPin(pin),
            createdAt = now,
            profileCompleted = false,
            citizenCardId = "",
            dateOfBirth = "",
            placeOfBirth = "Kinshasa",
            docType = "Carte d'électeur",
            docNumber = "",
            nationality = "Congolaise (RDC)",
            profession = "",
            address = "",
            city = "Kinshasa",
            emergencyContact = "",
            photoUri = "",
            biometricEnabled = true,
            language = AppLanguage.FRANCAIS.label
        )
        db.userDao().upsert(entity)
        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-${UUID.randomUUID().toString().take(8)}",
                userId = id,
                title = "Bienvenue sur PNC Alerte",
                body = "Votre compte est prêt. Complétez votre profil à tout moment pour générer votre Carte Gold.",
                time = formatTimeHm(now),
                createdAt = now,
                read = false,
                targetScreen = "complete_profile"
            )
        )
        return Result.success(entity.toDomain())
    }

    suspend fun loginCitizen(
        phone: String?,
        email: String?,
        pin: String
    ): Result<UserProfile> {
        val cleanPhone = normalizePhone(phone.orEmpty())
        val cleanEmail = email.orEmpty().trim().lowercase(Locale.ROOT)

        val user = when {
            cleanEmail.isNotEmpty() -> db.userDao().getByEmail(cleanEmail)
            cleanPhone.isNotEmpty() -> db.userDao().getByPhone(cleanPhone)
            else -> null
        } ?: return Result.failure(
            IllegalArgumentException("Compte introuvable. Vérifiez vos identifiants ou créez un compte.")
        )

        if (user.pinHash != hashPin(pin)) {
            return Result.failure(IllegalArgumentException("Code à 6 chiffres incorrect."))
        }
        return Result.success(user.toDomain())
    }

    suspend fun updateProfile(userId: String, updated: UserProfile): UserProfile {
        val existing = db.userDao().getById(userId) ?: return updated
        val cardId = if (updated.profileCompleted && existing.citizenCardId.isBlank()) {
            val digits = (userId.filter { it.isDigit() } + "8841").take(4)
            "PNC-CIT-2026-$digits"
        } else {
            updated.citizenCardId.ifBlank { existing.citizenCardId }
        }

        val merged = existing.copy(
            fullName = updated.fullName.ifBlank { existing.fullName },
            phone = normalizePhone(updated.phone).ifBlank { existing.phone },
            email = updated.email.ifBlank { existing.email },
            commune = updated.commune.ifBlank { existing.commune },
            defaultAnonymous = updated.defaultAnonymous,
            profileCompleted = updated.profileCompleted,
            citizenCardId = cardId,
            dateOfBirth = updated.dateOfBirth,
            placeOfBirth = updated.placeOfBirth,
            docType = updated.docType,
            docNumber = updated.docNumber,
            nationality = updated.nationality,
            profession = updated.profession,
            address = updated.address,
            city = updated.city,
            emergencyContact = updated.emergencyContact,
            photoUri = updated.photoUri,
            biometricEnabled = updated.biometricEnabled,
            language = updated.language.label
        )
        db.userDao().upsert(merged)

        if (merged.profileCompleted && cardId.isNotBlank()) {
            db.verifiableDocumentDao().upsert(
                VerifiableDocumentEntity(
                    number = cardId,
                    type = "Carte Citoyenne Or PNC",
                    holderName = merged.fullName,
                    issuedBy = "Police Nationale Congolaise · ${merged.commune}",
                    issuedDate = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date()),
                    status = "Valide",
                    createdAt = System.currentTimeMillis()
                )
            )
        }
        return merged.toDomain()
    }

    suspend fun createReport(
        user: UserProfile?,
        category: String,
        description: String,
        location: String,
        latitude: Double?,
        longitude: Double?,
        attachments: List<MediaAttachment>,
        anonymous: Boolean,
        contactName: String?,
        contactPhone: String?,
        isSos: Boolean = false,
        silentAlert: Boolean = false,
        notifyContacts: List<String> = emptyList()
    ): IncidentReport {
        val now = System.currentTimeMillis()
        val id = "rep-${UUID.randomUUID().toString().take(8)}"
        val prefix = if (isSos) "SOS" else "PNC"
        val refNum = (100000 + (now % 900000)).toInt()
        val reference = "$prefix-2026-$refNum"

        val initialStatus = if (isSos) ReportStatus.AFFECTEE else ReportStatus.CONFIRMEE
        val patrolUnit = if (isSos) "Équipe Intervention Rapide PNC-04" else "Patrouille Secteur Kinshasa"
        val eta = if (isSos) 5 else 12

        val entity = ReportEntity(
            id = id,
            reference = reference,
            category = category,
            description = description,
            location = location.ifBlank { "Kinshasa" },
            latitude = latitude,
            longitude = longitude,
            timestamp = formatTimestampFr(now),
            createdAt = now,
            status = initialStatus.label,
            filterKey = "encours",
            anonymous = anonymous,
            reporterId = user?.id?.takeIf { it.isNotBlank() },
            reporterName = if (anonymous) null else contactName?.takeIf { it.isNotBlank() } ?: user?.fullName,
            reporterPhone = if (anonymous) null else contactPhone?.takeIf { it.isNotBlank() } ?: user?.phone,
            attachmentsJson = serializeAttachments(attachments),
            etaMinutes = eta,
            patrolUnit = patrolUnit,
            assignedStationId = "st-gombe",
            validatedBy = "Centre de Commandement PNC",
            validationNotes = if (silentAlert) "Alerte silencieuse prioritaire transmise sans alarme sonore." else null,
            isSos = isSos,
            silentAlert = silentAlert,
            notifiedContactsJson = JSONArray(notifyContacts).toString()
        )
        db.reportDao().upsert(entity)

        if (!user?.id.isNullOrBlank()) {
            db.notificationDao().insert(
                NotificationEntity(
                    id = "notif-${UUID.randomUUID().toString().take(8)}",
                    userId = user!!.id,
                    title = if (isSos) "SOS reçu · $reference" else "Signalement transmis · $reference",
                    body = "$category à ${entity.location}. $patrolUnit mobilisée (ETA ~$eta min).",
                    time = formatTimeHm(now),
                    createdAt = now,
                    read = false,
                    targetScreen = "live_tracking"
                )
            )
            db.chatDao().insert(
                ChatMessageEntity(
                    id = "msg-${UUID.randomUUID().toString().take(8)}",
                    reportId = id,
                    citizenId = user.id,
                    sender = "dispatch",
                    senderName = "Dispatch PNC",
                    text = "Référence $reference enregistrée (${entity.location}). Nos équipes suivent votre dossier en temps réel.",
                    time = formatTimeHm(now),
                    createdAt = now
                )
            )
        }
        return entity.toDomain()
    }

    suspend fun createComplaint(
        user: UserProfile,
        type: String,
        location: String,
        description: String,
        attachments: List<String>
    ): Complaint {
        val now = System.currentTimeMillis()
        val id = "cmp-${UUID.randomUUID().toString().take(8)}"
        val refNum = (100000 + (now % 900000)).toInt()
        val reference = "PL-2026-$refNum"
        val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE).format(Date(now))
        val station = if (user.commune.contains("Gombe", ignoreCase = true)) {
            "Commissariat Central de la Gombe"
        } else {
            "Commissariat de ${user.commune.substringBefore(',').ifBlank { "Kinshasa" }}"
        }

        val entity = ComplaintEntity(
            id = id,
            reference = reference,
            type = type,
            location = location,
            description = description,
            date = dateStr,
            createdAt = now,
            status = ComplaintStatus.RECUE.label,
            attachmentsJson = JSONArray(attachments).toString(),
            assignedStation = station,
            citizenId = user.id,
            citizenName = user.fullName,
            citizenPhone = user.phone
        )
        db.complaintDao().upsert(entity)

        db.verifiableDocumentDao().upsert(
            VerifiableDocumentEntity(
                number = reference,
                type = "Récépissé de plainte ($type)",
                holderName = user.fullName.ifBlank { "Citoyen" },
                issuedBy = station,
                issuedDate = dateStr,
                status = "Valide",
                createdAt = now
            )
        )

        db.notificationDao().insert(
            NotificationEntity(
                id = "notif-${UUID.randomUUID().toString().take(8)}",
                userId = user.id,
                title = "Plainte enregistrée · $reference",
                body = "Votre plainte pour $type a été transmise à $station.",
                time = formatTimeHm(now),
                createdAt = now,
                read = false,
                targetScreen = "complaints_history"
            )
        )
        return entity.toDomain()
    }

    suspend fun toggleFavoriteStation(stationId: String, currentlyFavorite: Boolean) {
        db.stationDao().setFavorite(stationId, !currentlyFavorite)
    }

    suspend fun sendChatMessage(userId: String, text: String, reportId: String?) {
        val now = System.currentTimeMillis()
        db.chatDao().insert(
            ChatMessageEntity(
                id = "msg-${UUID.randomUUID().toString().take(8)}",
                reportId = reportId,
                citizenId = userId,
                sender = "user",
                senderName = "Vous",
                text = text.trim(),
                time = formatTimeHm(now),
                createdAt = now
            )
        )
        db.chatDao().insert(
            ChatMessageEntity(
                id = "msg-${UUID.randomUUID().toString().take(8)}",
                reportId = reportId,
                citizenId = userId,
                sender = "dispatch",
                senderName = "Agent de garde PNC",
                text = "Message bien reçu par le Centre de Commandement. Un officier vérifie les informations transmises.",
                time = formatTimeHm(now + 1000L),
                createdAt = now + 1000L
            )
        )
    }

    suspend fun markNotificationRead(notificationId: String) {
        db.notificationDao().markRead(notificationId)
    }

    suspend fun markAllNotificationsRead(userId: String) {
        db.notificationDao().markAllRead(userId)
    }

    suspend fun verifyDocument(query: String): VerifiableDocument? {
        val clean = query.trim().uppercase(Locale.ROOT)
        if (clean.length < 4) return null
        return db.verifiableDocumentDao().findByNumber(clean)?.let {
            VerifiableDocument(
                number = it.number,
                type = it.type,
                holderName = it.holderName,
                issuedBy = it.issuedBy,
                issuedDate = it.issuedDate,
                status = it.status
            )
        }
    }

    private fun normalizePhone(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        return if (digits.startsWith("243") && digits.length > 9) digits.drop(3) else digits
    }

    private fun hashPin(pin: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(("pnc_salt_2026_$pin").toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun formatTimestampFr(millis: Long): String =
        SimpleDateFormat("dd MMM · HH:mm", Locale.FRANCE).format(Date(millis))

    private fun formatTimeHm(millis: Long): String =
        SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(millis))

    private fun serializeAttachments(list: List<MediaAttachment>): String {
        val arr = JSONArray()
        list.forEach { att ->
            arr.put(
                JSONObject().apply {
                    put("id", att.id)
                    put("type", att.type.key)
                    put("name", att.name)
                    put("sizeOrDuration", att.sizeOrDuration)
                    if (att.uriString != null) put("uriString", att.uriString)
                }
            )
        }
        return arr.toString()
    }

    private fun parseAttachments(json: String): List<MediaAttachment> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                MediaAttachment(
                    id = obj.optString("id"),
                    type = AttachmentType.fromKey(obj.optString("type")),
                    name = obj.optString("name"),
                    sizeOrDuration = obj.optString("sizeOrDuration"),
                    uriString = obj.optString("uriString").takeIf { it.isNotBlank() }
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseStringList(json: String): List<String> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getString(it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun UserEntity.toDomain() = UserProfile(
        id = id,
        fullName = fullName,
        phone = phone,
        email = email,
        commune = commune,
        defaultAnonymous = defaultAnonymous,
        profileCompleted = profileCompleted,
        citizenCardId = citizenCardId,
        dateOfBirth = dateOfBirth,
        placeOfBirth = placeOfBirth,
        docType = docType,
        docNumber = docNumber,
        nationality = nationality,
        profession = profession,
        address = address,
        city = city,
        emergencyContact = emergencyContact,
        photoUri = photoUri,
        biometricEnabled = biometricEnabled,
        language = AppLanguage.fromLabel(language)
    )

    private fun ReportEntity.toDomain() = IncidentReport(
        id = id,
        reference = reference,
        category = category,
        description = description,
        location = location,
        latitude = latitude,
        longitude = longitude,
        timestamp = timestamp,
        createdAt = createdAt,
        status = ReportStatus.fromLabel(status),
        filterKey = filterKey,
        anonymous = anonymous,
        reporterId = reporterId,
        reporterName = reporterName,
        reporterPhone = reporterPhone,
        attachments = parseAttachments(attachmentsJson),
        etaMinutes = etaMinutes,
        patrolUnit = patrolUnit,
        assignedStationId = assignedStationId,
        validatedBy = validatedBy,
        validationNotes = validationNotes,
        isSos = isSos,
        silentAlert = silentAlert,
        notifiedContacts = parseStringList(notifiedContactsJson)
    )

    private fun ComplaintEntity.toDomain() = Complaint(
        id = id,
        reference = reference,
        type = type,
        location = location,
        description = description,
        date = date,
        createdAt = createdAt,
        status = ComplaintStatus.fromLabel(status),
        attachments = parseStringList(attachmentsJson),
        assignedStation = assignedStation,
        citizenId = citizenId,
        citizenName = citizenName,
        citizenPhone = citizenPhone
    )

    private fun OfficialAlertEntity.toDomain() = OfficialAlert(
        id = id,
        title = title,
        category = OfficialAlertCategory.fromKey(category),
        categoryLabel = categoryLabel,
        summary = summary,
        fullDetails = fullDetails,
        location = location,
        timeAgo = timeAgo,
        icon = icon,
        priority = priority,
        publishedBy = publishedBy
    )

    private fun StationEntity.toDomain() = PoliceStation(
        id = id,
        name = name,
        address = address,
        commune = commune,
        phone = phone,
        hours = hours,
        isFavorite = isFavorite,
        latitude = latitude,
        longitude = longitude,
        operationalStatus = operationalStatus,
        activeUnits = activeUnits
    )

    private fun ChatMessageEntity.toDomain() = ChatMessage(
        id = id,
        reportId = reportId,
        citizenId = citizenId,
        sender = sender,
        senderName = senderName,
        text = text,
        time = time,
        createdAt = createdAt
    )

    private fun NotificationEntity.toDomain() = AppNotification(
        id = id,
        title = title,
        body = body,
        time = time,
        createdAt = createdAt,
        read = read,
        targetScreen = targetScreen
    )
}
