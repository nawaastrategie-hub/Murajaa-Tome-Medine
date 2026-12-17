package com.murajaa.domain.sync

import com.murajaa.data.repository.VocabRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

interface SyncEngine {
    val syncState: StateFlow<SyncState>
    val lastSyncTime: StateFlow<Instant?>
    val pendingChangesCount: StateFlow<Int>

    suspend fun sync(): SyncResult
    suspend fun pull(): SyncResult
    suspend fun push(): SyncResult
    suspend fun resolveConflict(local: DataSnapshot, remote: DataSnapshot): DataSnapshot

    fun getLocalSnapshot(): DataSnapshot
    suspend fun applyRemoteSnapshot(snapshot: DataSnapshot)
}

@Serializable
data class DataSnapshot(
    val vocab: List<VocabSnapshot> = emptyList(),
    val srs: List<SRSSnapshot> = emptyList(),
    val phrases: List<PhraseSnapshot> = emptyList(),
    val evalSessions: List<EvalSessionSnapshot> = emptyList(),
    val settings: Map<String, String> = emptyMap(),
    val version: Long = Clock.System.now().toEpochMilliseconds(),
)

@Serializable
data class VocabSnapshot(
    val id: String,
    val lessonId: Int,
    val arabic: String,
    val phonetic: String?,
    val french: String,
    val category: String,
    val subCategory: String?,
    val tags: List<String>,
    val exampleAr: String?,
    val exampleFr: String?,
    val sortOrder: Int,
    val updatedAt: Long,
)

@Serializable
data class SRSSnapshot(
    val vocabId: String,
    val level: Int,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val lapses: Int,
    val nextReview: Long,
    val lastReviewed: Long?,
    val state: String,
    val updatedAt: Long,
)

@Serializable
data class PhraseSnapshot(
    val id: String,
    val lessonId: Int,
    val arabic: String,
    val phonetic: String?,
    val french: String,
    val type: String,
    val grammarNote: String?,
    val audioPath: String?,
    val sortOrder: Int,
)

@Serializable
data class EvalSessionSnapshot(
    val id: String,
    val lessonId: Int,
    val pillar: String,
    val startedAt: Long,
    val completedAt: Long?,
    val totalItems: Int,
    val correctItems: Int,
    val estimatedLevel: String?,
)

enum class SyncState {
    IDLE, SYNCING, PULLING, PUSHING, CONFLICT, ERROR, COMPLETED
}

sealed interface SyncResult {
    data class Success(
        val pulled: Int,
        val pushed: Int,
        val conflictsResolved: Int,
        val timestamp: Instant = Clock.System.now(),
    ) : SyncResult

    data class Error(val message: String, val cause: Throwable?) : SyncResult
    data class Conflict(val conflicts: List<ConflictInfo>) : SyncResult
}

data class ConflictInfo(
    val entityType: String,
    val entityId: String,
    val localVersion: Long,
    val remoteVersion: Long,
    val localData: String,  // JSON
    val remoteData: String, // JSON
)

interface SyncProvider {
    val engine: SyncEngine
    fun initialize()
    fun shutdown()
}

// File-based sync implementation (local files, transferable via Telegram/Drive)
class FileSyncProvider(
    private val exportDir: File,
    private val importDir: File,
    private val repository: VocabRepository,
) : SyncProvider {

    override val engine: SyncEngine = FileSyncEngine(exportDir, importDir, repository)

    override fun initialize() {
        exportDir.mkdirs()
        importDir.mkdirs()
    }

    override fun shutdown() {}
}

class FileSyncEngine(
    private val exportDir: File,
    private val importDir: File,
    private val repository: VocabRepository,
) : SyncEngine {

    private val jsonFormat = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val _syncState = MutableStateFlow(SyncState.IDLE)
    override val syncState: StateFlow<SyncState> = _syncState

    private val _lastSyncTime = MutableStateFlow<Instant?>(null)
    override val lastSyncTime: StateFlow<Instant?> = _lastSyncTime

    private val _pendingChangesCount = MutableStateFlow(0)
    override val pendingChangesCount: StateFlow<Int> = _pendingChangesCount

    override suspend fun sync(): SyncResult {
        _syncState.value = SyncState.SYNCING
        return try {
            val pullResult = pull()
            val pushResult = push()
            _lastSyncTime.value = Clock.System.now()
            _syncState.value = SyncState.COMPLETED
            val pulled = (pullResult as? SyncResult.Success)?.pulled ?: 0
            val pushed = (pushResult as? SyncResult.Success)?.pushed ?: 0
            SyncResult.Success(pulled, pushed, 0)
        } catch (e: Exception) {
            _syncState.value = SyncState.ERROR
            SyncResult.Error(e.message ?: "Sync failed", e)
        }
    }

    override suspend fun pull(): SyncResult {
        _syncState.value = SyncState.PULLING
        val files = importDir.listFiles()?.filter { it.extension == "json" }.orEmpty()
        var totalPulled = 0
        for (file in files) {
            try {
                val content = file.readText()
                val snapshot = jsonFormat.decodeFromString<DataSnapshot>(content)
                applySnapshot(snapshot)
                totalPulled += snapshot.vocab.size + snapshot.srs.size + snapshot.phrases.size
                file.delete()
            } catch (_: Exception) {
                // Log error, continue
            }
        }
        _pendingChangesCount.value = 0
        return SyncResult.Success(totalPulled, 0, 0)
    }

    override suspend fun push(): SyncResult {
        _syncState.value = SyncState.PUSHING
        val snapshot = getLocalSnapshot()
        val json = jsonFormat.encodeToString(snapshot)
        val timestamp = Clock.System.now().toEpochMilliseconds()
        val file = File(exportDir, "murajaa-sync-$timestamp.json")
        file.writeText(json)
        return SyncResult.Success(0, snapshot.vocab.size + snapshot.srs.size, 0)
    }

    override fun getLocalSnapshot(): DataSnapshot {
        // TODO: Implement full snapshot from repository
        return DataSnapshot()
    }

    override suspend fun applyRemoteSnapshot(snapshot: DataSnapshot) {
        applySnapshot(snapshot)
    }

    private suspend fun applySnapshot(snapshot: DataSnapshot) {
        // TODO: Apply vocab, SRS, phrases, settings using repository
    }

    override suspend fun resolveConflict(local: DataSnapshot, remote: DataSnapshot): DataSnapshot {
        return if (remote.version > local.version) remote else local
    }
}
