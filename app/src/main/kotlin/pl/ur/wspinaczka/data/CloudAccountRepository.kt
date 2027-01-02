package pl.ur.wspinaczka.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await
import pl.ur.wspinaczka.R

@Immutable
data class CloudUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val providerId: String,
) {
    fun providerBadgeLabel(isEn: Boolean): String = when {
        providerId.contains("google", ignoreCase = true) -> "Google"
        else -> if (isEn) "Email" else "E-mail"
    }
}

enum class CloudSyncPhase {
    IDLE,
    SYNCING,
    SYNCED,
    ERROR,
}

@Immutable
data class CloudSyncStatus(
    val phase: CloudSyncPhase = CloudSyncPhase.IDLE,
    val lastSyncedAtMillis: Long = 0L,
    val errorMessage: String? = null,
)

data class CloudBackupSnapshot(
    val uid: String,
    val updatedAtMillis: Long,
    val payload: AppBackupPayload,
)

/**
 * Obsługa konta Firebase Authentication (e-mail/hasło + Google Sign-In przez Credential Manager)
 * oraz synchronizacji danych użytkownika z bazą Cloud Firestore (kolekcja `users/{uid}`).
 *
 * Wszystkie metody są zabezpieczone przed brakiem inicjalizacji FirebaseApp w podglądach `@Preview`
 * oraz w lokalnych testach jednostkowych JUnit.
 */
object CloudAccountRepository {

    private const val COLLECTION_USERS = "users"
    private const val MAX_PAYLOAD_CHARS = 900_000

    fun isFirebaseAvailable(context: Context): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }.getOrDefault(false)

    fun currentUser(context: Context): CloudUser? {
        if (!isFirebaseAvailable(context)) return null
        return runCatching { Firebase.auth.currentUser?.toCloudUser() }.getOrNull()
    }

    fun observeAuthState(context: Context): Flow<CloudUser?> {
        if (!isFirebaseAvailable(context)) return flowOf(null)
        return callbackFlow {
            val auth = Firebase.auth
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                trySend(firebaseAuth.currentUser?.toCloudUser())
            }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }
    }

    suspend fun signInWithEmail(
        email: String,
        password: String,
        isEn: Boolean,
    ): Result<CloudUser> = runCatching {
        val cleanEmail = email.trim()
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
            if (isEn) "Enter a valid email address." else "Podaj poprawny adres e-mail."
        }
        require(password.length >= 6) {
            if (isEn) "Password must have at least 6 characters." else "Hasło musi mieć co najmniej 6 znaków."
        }
        val result = Firebase.auth.signInWithEmailAndPassword(cleanEmail, password).await()
        result.user?.toCloudUser() ?: error(if (isEn) "Sign-in failed." else "Nie udało się zalogować.")
    }.recoverCatching { throw IllegalStateException(localizeAuthError(it, isEn), it) }

    suspend fun signUpWithEmail(
        email: String,
        password: String,
        displayName: String,
        isEn: Boolean,
    ): Result<CloudUser> = runCatching {
        val cleanEmail = email.trim()
        val cleanName = displayName.trim()
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
            if (isEn) "Enter a valid email address." else "Podaj poprawny adres e-mail."
        }
        require(password.length >= 6) {
            if (isEn) "Password must have at least 6 characters." else "Hasło musi mieć co najmniej 6 znaków."
        }
        val result = Firebase.auth.createUserWithEmailAndPassword(cleanEmail, password).await()
        val firebaseUser = result.user ?: error(if (isEn) "Account creation failed." else "Nie udało się utworzyć konta.")
        if (cleanName.isNotEmpty()) {
            val profileUpdates = userProfileChangeRequest {
                this.displayName = cleanName
            }
            runCatching { firebaseUser.updateProfile(profileUpdates).await() }
        }
        (Firebase.auth.currentUser ?: firebaseUser).toCloudUser(fallbackName = cleanName)
    }.recoverCatching { throw IllegalStateException(localizeAuthError(it, isEn), it) }

    suspend fun sendPasswordReset(
        email: String,
        isEn: Boolean,
    ): Result<Unit> = runCatching {
        val cleanEmail = email.trim()
        require(cleanEmail.contains("@") && cleanEmail.contains(".")) {
            if (isEn) "Enter your email address above first." else "Wpisz najpierw swój adres e-mail w polu powyżej."
        }
        Firebase.auth.sendPasswordResetEmail(cleanEmail).await()
        Unit
    }.recoverCatching { throw IllegalStateException(localizeAuthError(it, isEn), it) }

    suspend fun signInWithGoogle(
        activityContext: Context,
        isEn: Boolean,
    ): Result<CloudUser> = runCatching {
        val webClientId = activityContext.getString(R.string.default_web_client_id)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(webClientId)
            .setAutoSelectEnabled(false)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        val credentialManager = CredentialManager.create(activityContext)
        val result = credentialManager.getCredential(
            request = request,
            context = activityContext,
        )

        val credential = result.credential
        val idToken = when {
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL -> {
                GoogleIdTokenCredential.createFrom(credential.data).idToken
            }
            else -> error(
                if (isEn) "Unsupported Google credential type."
                else "Nieobsługiwany typ poświadczenia Google.",
            )
        }

        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
        val authResult = Firebase.auth.signInWithCredential(firebaseCredential).await()
        authResult.user?.toCloudUser()
            ?: error(if (isEn) "Google sign-in failed." else "Logowanie przez Google nie powiodło się.")
    }.recoverCatching { throw IllegalStateException(localizeAuthError(it, isEn), it) }

    suspend fun signOut(context: Context) {
        runCatching {
            if (isFirebaseAvailable(context)) {
                Firebase.auth.signOut()
            }
        }
        runCatching {
            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
        }
    }

    /**
     * Pobiera przypisane do konta `uid` dane z kolekcji `users/{uid}` w Cloud Firestore.
     * Zwraca `Result.success(null)`, jeśli użytkownik loguje się po raz pierwszy i nie ma jeszcze dokumentu w chmurze.
     */
    suspend fun fetchUserBackup(
        uid: String,
        isEn: Boolean,
    ): Result<CloudBackupSnapshot?> = runCatching {
        val docRef = Firebase.firestore.collection(COLLECTION_USERS).document(uid)
        val snapshot = runCatching { docRef.get(Source.SERVER).await() }
            .getOrElse { docRef.get(Source.DEFAULT).await() }
        if (!snapshot.exists()) return@runCatching null
        val data = snapshot.data ?: return@runCatching null
        parseFirestoreDocumentMap(data).getOrThrow()
    }.recoverCatching { err ->
        val msg = if (isEn) {
            "Could not load cloud data: ${err.localizedMessage ?: "check connection"}"
        } else {
            "Nie udało się wczytać danych z chmury: ${err.localizedMessage ?: "sprawdź połączenie"}"
        }
        throw IllegalStateException(msg, err)
    }

    /**
     * Zapisuje pełny stan konta użytkownika w kolekcji `users/{user.uid}` zgodnie z regułami `firestore.rules`.
     */
    suspend fun saveUserBackup(
        user: CloudUser,
        payload: AppBackupPayload,
        isEn: Boolean,
        nowMillis: Long = System.currentTimeMillis(),
    ): Result<Long> = runCatching {
        val docMap = buildFirestoreDocumentMap(
            user = user,
            payload = payload,
            nowMillis = nowMillis,
        )
        Firebase.firestore
            .collection(COLLECTION_USERS)
            .document(user.uid)
            .set(docMap)
            .await()
        nowMillis
    }.recoverCatching { err ->
        val msg = if (isEn) {
            "Cloud sync failed: ${err.localizedMessage ?: "check connection"}"
        } else {
            "Błąd zapisu w chmurze: ${err.localizedMessage ?: "sprawdź połączenie"}"
        }
        throw IllegalStateException(msg, err)
    }

    internal fun buildFirestoreDocumentMap(
        user: CloudUser,
        payload: AppBackupPayload,
        nowMillis: Long = System.currentTimeMillis(),
    ): Map<String, Any> {
        val json = AppBackupCodec.encodeToJson(payload)
        require(json.length in 2..MAX_PAYLOAD_CHARS) {
            "Backup payload size (${json.length}) exceeds cloud document limit."
        }
        val safeNow = nowMillis.coerceAtLeast(1L)
        return hashMapOf(
            "uid" to user.uid.take(128),
            "email" to user.email.take(320),
            "displayName" to (payload.preferences.displayName.ifBlank { user.displayName }).take(120),
            "version" to payload.version.coerceIn(1, 100),
            "updatedAtMillis" to safeNow,
            "entriesCount" to payload.entries.size.coerceIn(0, 50_000),
            "projectsCount" to payload.projects.size.coerceIn(0, 10_000),
            "payloadJson" to json,
        )
    }

    internal fun parseFirestoreDocumentMap(data: Map<String, Any?>): Result<CloudBackupSnapshot> = runCatching {
        val uid = (data["uid"] as? String).orEmpty()
        val updatedAt = (data["updatedAtMillis"] as? Number)?.toLong() ?: 0L
        val payloadJson = (data["payloadJson"] as? String)
            ?: error("Missing payloadJson field in cloud document")
        val decoded = AppBackupCodec.decodeFromJson(payloadJson).getOrThrow()
        CloudBackupSnapshot(
            uid = uid,
            updatedAtMillis = updatedAt,
            payload = decoded,
        )
    }

    private fun FirebaseUser.toCloudUser(fallbackName: String = ""): CloudUser {
        val mainProvider = providerData
            .firstOrNull { it.providerId != "firebase" }
            ?.providerId
            ?: "password"
        return CloudUser(
            uid = uid,
            email = email.orEmpty(),
            displayName = displayName?.takeIf { it.isNotBlank() } ?: fallbackName,
            providerId = mainProvider,
        )
    }

    private fun localizeAuthError(error: Throwable, isEn: Boolean): String = when (error) {
        is IllegalArgumentException -> error.message ?: if (isEn) "Invalid input." else "Nieprawidłowe dane."
        is GetCredentialCancellationException -> if (isEn) {
            "Google sign-in was cancelled."
        } else {
            "Anulowano logowanie przez Google."
        }
        is NoCredentialException -> if (isEn) {
            "No Google account found on this device. Add a Google account in Android Settings or sign in with email."
        } else {
            "Brak konta Google na tym urządzeniu. Dodaj konto Google w ustawieniach telefonu lub zaloguj się e-mailem."
        }
        is FirebaseAuthWeakPasswordException -> if (isEn) {
            "Password is too weak — use at least 6 characters."
        } else {
            "Hasło jest zbyt słabe — użyj co najmniej 6 znaków."
        }
        is FirebaseAuthInvalidUserException -> if (isEn) {
            "No account found for this email. Switch to “Create account” to register."
        } else {
            "Nie znaleziono konta z tym adresem e-mail. Przełącz na „Załóż konto”, aby się zarejestrować."
        }
        is FirebaseAuthInvalidCredentialsException -> if (isEn) {
            "Incorrect email or password."
        } else {
            "Nieprawidłowy adres e-mail lub hasło."
        }
        is FirebaseAuthUserCollisionException -> if (isEn) {
            "An account with this email already exists — switch to “Sign in”."
        } else {
            "Konto z tym adresem e-mail już istnieje — przełącz na „Zaloguj się”."
        }
        is FirebaseNetworkException -> if (isEn) {
            "Network error. Check your internet connection and try again."
        } else {
            "Brak połączenia z internetem. Sprawdź sieć i spróbuj ponownie."
        }
        else -> error.localizedMessage?.takeIf { it.isNotBlank() }
            ?: if (isEn) "Authentication failed. Please try again." else "Błąd logowania. Spróbuj ponownie."
    }
}
