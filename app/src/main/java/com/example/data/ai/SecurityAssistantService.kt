package com.example.data.ai

import android.util.Log
import com.example.data.model.AssistantTurn
import com.example.data.model.PoliceStation
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "SecurityAssistant"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SecurityAssistantService {

    private fun buildSystemInstruction(stations: List<PoliceStation>): Content {
        val stationSummary = stations.take(12).joinToString("\n") {
            "- ${it.name} (${it.commune}) : ${it.address}, Tél ${it.phone}"
        }.ifBlank {
            "- Commissariat Central de la Gombe, Kalamu Victoire, Limete, Kintambo, Ngaliema UPN, Lemba, Matete, Ndjili."
        }

        val text = """
            Tu es l'assistant officiel de conseils et de sécurité de l'application citoyenne PNC Alerte en République Démocratique du Congo (Kinshasa et provinces).
            Réponds toujours en français simple, clair, chaleureux et rassurant. Évite les mots techniques compliqués et va droit à l'essentiel avec des conseils pratiques.

            NUMÉROS D’URGENCE NATIONAUX :
            - 112 : Police Nationale Congolaise (urgence 24h/24)
            - 118 : Sapeurs-Pompiers / Incendie et secours
            - 116 : Ligne Verte Protection de l'Enfant (violences ou disparition de mineur)

            FONCTIONNEMENT DE PNC ALERTE :
            - Bouton rouge SOS sur l'accueil : envoie immédiatement votre position à la police avec une alerte sonore (désactivable en mode discret).
            - Bouton "Je suis en danger" : alerte silencieuse discrète vers la PNC et votre contact d'urgence.
            - Signaler un incident : choisissez le type (Braquage, Accident, Corruption, Violence, Activité suspecte), indiquez le lieu, joignez obligatoirement une preuve (photo, vidéo ou message vocal) et choisissez si vous voulez rester anonyme.
            - Déposer une plainte : pour vol, escroquerie, perte de document ou violence depuis l'accueil.
            - Carte de sécurité : montre les postes de police et incidents en vue réelle ou plan.
            - Mon Compte : permet de compléter son profil et obtenir la Carte Gold.
            - Conseils et assistance : la police répond directement via les messages dans l’application.

            COMMISSARIATS À KINSHASA :
            $stationSummary

            RÈGLES DE RÉPONSE :
            - En cas de danger immédiat, rappelle tout de suite de se mettre en sécurité, d’appuyer sur SOS ou d’appeler le 112.
            - Pour les arnaques Mobile Money (M-Pesa, Airtel Money, Orange Money), rappelle de ne jamais partager son code secret et de conserver les preuves.
            - Pour la disparition d’un enfant ou proche, précise qu’il ne faut PAS attendre 24 heures : agir immédiatement.
            - Garde des réponses courtes et structurées (3 à 6 phrases ou puces simples).
        """.trimIndent()

        return content { text(text) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        stations: List<PoliceStation>
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = buildSystemInstruction(stations)
    )

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun askSecurityAssistantStream(
        question: String,
        history: List<AssistantTurn>,
        stations: List<PoliceStation>,
        onPartialReply: (String) -> Unit
    ): String {
        val primary by lazy {
            createModel("gemini-4-hydrogen", ThinkingLevel.LOW, stations)
        }
        val fallback by lazy {
            createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, stations)
        }

        val chatHistory = history
            .filter { it.id != "welcome" && it.text.isNotBlank() }
            .takeLast(8)
            .map { turn ->
                content(role = if (turn.role == "user") "user" else "model") {
                    text(turn.text.trim().take(1000))
                }
            }

        return runWithFallback(primary, fallback) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(question.trim().take(1200)).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialReply(buffer.toString())
                }
            }
            buffer.toString().trim()
        }
    }
}
