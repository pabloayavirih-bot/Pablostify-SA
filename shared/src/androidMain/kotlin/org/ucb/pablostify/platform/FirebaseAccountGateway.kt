package org.ucb.pablostify.platform
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import org.ucb.pablostify.music.domain.model.*
import org.ucb.pablostify.music.domain.repository.AccountGateway

class FirebaseAccountGateway : AccountGateway {
    private val mutable = MutableStateFlow<String?>(null)
    override val email = mutable.asStateFlow()
    private val auth get() = FirebaseAuth.getInstance()
    private val json = Json { ignoreUnknownKeys = true }
    init { runCatching { auth.addAuthStateListener { mutable.value = it.currentUser?.email } } }
    override suspend fun signIn(email: String, password: String, register: Boolean) {
        require(email.contains("@") && password.length >= 6)
        withTimeout(20000) { if(register) auth.createUserWithEmailAndPassword(email.trim(), password).await() else auth.signInWithEmailAndPassword(email.trim(), password).await() }
    }
    override suspend fun resetPassword(email: String) { withTimeout(20000) { auth.sendPasswordResetEmail(email.trim()).await() } }
    override fun signOut() { auth.signOut() }
    private fun document() = FirebaseFirestore.getInstance().collection("users").document(checkNotNull(auth.currentUser).uid).collection("library").document("backup")
    override suspend fun upload(backup: LibraryBackup) {
        val safe = backup.copy(tracks = backup.tracks.map { if(it.id.startsWith("import-")) it.copy(previewUrl = "", cover = "") else it })
        val payload = json.encodeToString(safe)
        require(payload.toByteArray().size < 800000) { "Backup exceeds maximum size" }
        withTimeout(20000) { document().set(mapOf("payload" to payload, "version" to 1)).await() }
    }
    override suspend fun download(): LibraryBackup? = withTimeout(20000) {
        document().get(Source.SERVER).await().getString("payload")?.let { json.decodeFromString<LibraryBackup>(it).also { backup -> require(backup.version == 1) } }
    }
}
