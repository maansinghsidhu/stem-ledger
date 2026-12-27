package com.northfield.stemledger.data.remote

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.WriteBatch
import com.northfield.stemledger.BuildConfig
import com.northfield.stemledger.data.local.StemLedgerDao
import com.northfield.stemledger.data.local.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val dao: StemLedgerDao,
) {
    private val _syncState = MutableStateFlow(CloudSyncState())
    val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    init {
        refreshAuthState()
    }

    fun refreshAuthState() {
        if (FirebaseApp.getApps(context).isEmpty()) {
            _syncState.value = CloudSyncState(
                isFirebaseConfigured = false,
                lastSyncMessage = "Local-only mode (Firebase config absent in this build).",
            )
            return
        }
        runCatching {
            val user = getTenantAuth().currentUser
            _syncState.value = CloudSyncState(
                isFirebaseConfigured = true,
                isSignedIn = user != null,
                userEmail = user?.email,
                userUid = user?.uid,
            )
        }.onFailure { err ->
            _syncState.value = CloudSyncState(
                isFirebaseConfigured = false,
                lastSyncMessage = err.localizedMessage,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity) {
        val webClientId = resolveWebClientId() ?: return
        _syncState.value = _syncState.value.copy(isSyncing = true, lastSyncMessage = null)
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val authCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val user = getTenantAuth().signInWithCredential(authCred).await().user
            _syncState.value = CloudSyncState(
                isFirebaseConfigured = true,
                isSignedIn = user != null,
                userEmail = user?.email,
                userUid = user?.uid,
                isSyncing = false,
                lastSyncMessage = "Signed in as ${user?.email ?: "Studio Member"}.",
            )
        }.onFailure { err ->
            _syncState.value = _syncState.value.copy(
                isSyncing = false,
                lastSyncMessage = err.localizedMessage ?: "Google sign-in unavailable.",
            )
        }
    }

    private fun resolveWebClientId(): String? {
        val clientId = if (FirebaseApp.getApps(context).isNotEmpty()) {
            val resId = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName,
            )
            if (resId != 0) context.getString(resId).takeIf { it.isNotBlank() } else null
        } else {
            null
        }
        if (clientId == null) {
            _syncState.value = _syncState.value.copy(
                lastSyncMessage = "Google OAuth web client ID is not provisioned yet; working offline.",
            )
        }
        return clientId
    }

    fun signOut() {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            runCatching { getTenantAuth().signOut() }
        }
        refreshAuthState()
    }

    suspend fun syncStudioRecords() = withContext(Dispatchers.IO) {
        if (FirebaseApp.getApps(context).isEmpty()) {
            _syncState.value = _syncState.value.copy(lastSyncMessage = "Offline local storage active.")
            return@withContext
        }
        val uid = runCatching { getTenantAuth().currentUser?.uid }.getOrNull()
        if (uid.isNullOrBlank()) {
            _syncState.value = _syncState.value.copy(
                lastSyncMessage = "Sign in with Google first to sync to Cloud Firestore.",
            )
            return@withContext
        }

        _syncState.value = _syncState.value.copy(isSyncing = true, lastSyncMessage = null)
        runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val counts = commitStudioBatch(db, uid)
            _syncState.value = _syncState.value.copy(
                isSyncing = false,
                lastSyncMessage = counts,
            )
        }.onFailure { err ->
            _syncState.value = _syncState.value.copy(
                isSyncing = false,
                lastSyncMessage = err.localizedMessage ?: "Cloud sync failed.",
            )
        }
    }

    private suspend fun commitStudioBatch(db: FirebaseFirestore, uid: String): String {
        val userRoot = db.collection("users").document(uid)
        val events = dao.getAllEvents().map { it.toDomain() }
        val recipes = dao.getAllRecipes().map { it.toDomain() }
        val varieties = dao.getAllVarieties().map { it.toDomain() }
        val lines = dao.getAllLines().map { it.toDomain() }

        val batch: WriteBatch = db.batch()
        events.forEach { event ->
            val ref = userRoot.collection("records").document("wedding_events")
                .collection("items").document(event.id.toString())
            batch.set(
                ref,
                mapOf(
                    "id" to event.id,
                    "name" to event.name,
                    "clientName" to event.clientName,
                    "eventDateLabel" to event.eventDateLabel,
                    "wasteShrinkagePct" to event.wasteShrinkagePct,
                    "floralMarkupMultiplier" to event.floralMarkupMultiplier,
                    "hardgoodsMarkupMultiplier" to event.hardgoodsMarkupMultiplier,
                    "laborPct" to event.laborPct,
                    "strikeFee" to event.strikeFee,
                ),
            )
        }
        recipes.forEach { recipe ->
            val ref = userRoot.collection("records").document("arrangement_recipes")
                .collection("items").document(recipe.id.toString())
            batch.set(
                ref,
                mapOf(
                    "id" to recipe.id,
                    "eventId" to recipe.eventId,
                    "title" to recipe.title,
                    "category" to recipe.category,
                    "quantity" to recipe.quantity,
                    "hardgoodsCostPerUnit" to recipe.hardgoodsCostPerUnit,
                ),
            )
        }
        varieties.forEach { variety ->
            val ref = userRoot.collection("records").document("stem_catalog")
                .collection("items").document(variety.id.toString())
            batch.set(
                ref,
                mapOf(
                    "id" to variety.id,
                    "name" to variety.name,
                    "colorTone" to variety.colorTone.name,
                    "bunchSize" to variety.bunchSize,
                    "wholesaleBunchCost" to variety.wholesaleBunchCost,
                    "isPacked" to variety.isPacked,
                ),
            )
        }
        lines.forEach { line ->
            val ref = userRoot.collection("records").document("recipe_stem_lines")
                .collection("items").document(line.id.toString())
            batch.set(
                ref,
                mapOf(
                    "id" to line.id,
                    "recipeId" to line.recipeId,
                    "varietyId" to line.varietyId,
                    "stemsPerUnit" to line.stemsPerUnit,
                ),
            )
        }
        batch.commit().await()
        return "Synced ${events.size} events, ${recipes.size} recipes, ${lines.size} lines, ${varieties.size} stems."
    }

    private fun getTenantAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }
}
