package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class CloudProvider {
    LOCAL,
    SUPABASE,
    FIREBASE
}

enum class UserRole {
    OPERATOR, // Modo Mesa / Operador
    PUBLIC    // Modo Público / Espectador
}

data class CloudConfig(
    val provider: CloudProvider = CloudProvider.LOCAL,
    val endpointUrl: String = "",
    val apiKey: String = "",
    val autoSync: Boolean = true,
    val operatorPin: String = "",
    val lastSyncedAt: Long? = null,
    val syncStatusLabel: String = "Modo Local Activo (Sin credenciales cloud)"
)

interface StorageService {
    val cloudConfig: StateFlow<CloudConfig>
    val fightersFlow: Flow<List<FighterEntity>>
    val gymsFlow: Flow<List<GymEntity>>
    val battlesFlow: Flow<List<BattleRecordEntity>>
    val tournamentConfigFlow: Flow<TournamentConfigEntity?>
    val tournamentMatchesFlow: Flow<List<TournamentMatchEntity>>

    fun updateCloudConfig(config: CloudConfig)
    suspend fun syncWithCloud(jsonSnapshot: String): Result<String>
    suspend fun pullFromCloud(): Result<String?>
}

/**
 * Abstracted StorageService implementation:
 * - Uses Room (local persistent storage) as immediate reactive source of truth.
 * - Automatically connects to Supabase REST (/rest/v1/roomies_snapshots) or
 *   Firebase Realtime Database REST (<dbUrl>/roomies_arena.json) when credentials are configured.
 * - Falls back seamlessly to Local Offline mode when unconfigured.
 */
class HybridStorageService(
    context: Context,
    private val db: ArenaDatabase
) : StorageService {

    private val prefs = context.getSharedPreferences("roomies_cloud_prefs", Context.MODE_PRIVATE)

    private val _cloudConfig = MutableStateFlow(loadConfig())
    override val cloudConfig: StateFlow<CloudConfig> = _cloudConfig.asStateFlow()

    override val fightersFlow: Flow<List<FighterEntity>> = db.fighterDao().observeAllFighters()
    override val gymsFlow: Flow<List<GymEntity>> = db.gymDao().observeAllGyms()
    override val battlesFlow: Flow<List<BattleRecordEntity>> = db.battleRecordDao().observeAllBattles()
    override val tournamentConfigFlow: Flow<TournamentConfigEntity?> = db.tournamentDao().observeConfig()
    override val tournamentMatchesFlow: Flow<List<TournamentMatchEntity>> = db.tournamentDao().observeMatches()

    private fun loadConfig(): CloudConfig {
        val providerName = prefs.getString("provider", CloudProvider.LOCAL.name) ?: CloudProvider.LOCAL.name
        val provider = runCatching { CloudProvider.valueOf(providerName) }.getOrDefault(CloudProvider.LOCAL)
        val url = prefs.getString("endpoint_url", "") ?: ""
        val key = prefs.getString("api_key", "") ?: ""
        val autoSync = prefs.getBoolean("auto_sync", true)
        val pin = prefs.getString("operator_pin", "") ?: ""
        val lastSync = prefs.getLong("last_synced", 0L).takeIf { it > 0L }
        val status = when {
            provider == CloudProvider.LOCAL || url.isBlank() -> "Modo Local Activo (Sin credenciales cloud)"
            provider == CloudProvider.SUPABASE -> "Conectado a Supabase REST"
            else -> "Conectado a Firebase REST"
        }
        return CloudConfig(
            provider = provider,
            endpointUrl = url,
            apiKey = key,
            autoSync = autoSync,
            operatorPin = pin,
            lastSyncedAt = lastSync,
            syncStatusLabel = status
        )
    }

    override fun updateCloudConfig(config: CloudConfig) {
        val normalizedUrl = config.endpointUrl.trim().trimEnd('/')
        val effectiveStatus = when {
            config.provider == CloudProvider.LOCAL || normalizedUrl.isBlank() ->
                "Modo Local Activo (Sin credenciales cloud)"
            config.provider == CloudProvider.SUPABASE -> "Supabase configurado • Listo para sincronizar"
            else -> "Firebase configurado • Listo para sincronizar"
        }
        val clean = config.copy(
            endpointUrl = normalizedUrl,
            apiKey = config.apiKey.trim(),
            operatorPin = config.operatorPin.trim(),
            syncStatusLabel = effectiveStatus
        )
        prefs.edit()
            .putString("provider", clean.provider.name)
            .putString("endpoint_url", clean.endpointUrl)
            .putString("api_key", clean.apiKey)
            .putBoolean("auto_sync", clean.autoSync)
            .putString("operator_pin", clean.operatorPin)
            .apply()
        _cloudConfig.value = clean
    }

    override suspend fun syncWithCloud(jsonSnapshot: String): Result<String> = withContext(Dispatchers.IO) {
        val cfg = _cloudConfig.value
        if (cfg.provider == CloudProvider.LOCAL || cfg.endpointUrl.isBlank()) {
            return@withContext Result.success("Almacenamiento local actualizado.")
        }

        runCatching {
            when (cfg.provider) {
                CloudProvider.SUPABASE -> {
                    val targetUrl = "${cfg.endpointUrl}/rest/v1/roomies_snapshots?on_conflict=id"
                    val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "POST"
                        connectTimeout = 8000
                        readTimeout = 8000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                        setRequestProperty("Prefer", "resolution=merge-duplicates,return=minimal")
                        if (cfg.apiKey.isNotBlank()) {
                            setRequestProperty("apikey", cfg.apiKey)
                            setRequestProperty("Authorization", "Bearer ${cfg.apiKey}")
                        }
                    }
                    val body = JSONObject().apply {
                        put("id", "roomies_main_arena")
                        put("payload", JSONObject(jsonSnapshot))
                        put("updated_at", System.currentTimeMillis())
                    }.toString()
                    OutputStreamWriter(conn.outputStream).use { it.write(body) }
                    val code = conn.responseCode
                    conn.disconnect()
                    if (code !in 200..299) {
                        error("Supabase HTTP $code")
                    }
                    markSynced("Sincronizado con Supabase")
                    "Sincronizado con Supabase (HTTP $code)"
                }

                CloudProvider.FIREBASE -> {
                    val authQuery = if (cfg.apiKey.isNotBlank()) "?auth=${cfg.apiKey}" else ""
                    val targetUrl = "${cfg.endpointUrl}/roomies_arena.json$authQuery"
                    val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "PUT"
                        connectTimeout = 8000
                        readTimeout = 8000
                        doOutput = true
                        setRequestProperty("Content-Type", "application/json")
                    }
                    OutputStreamWriter(conn.outputStream).use { it.write(jsonSnapshot) }
                    val code = conn.responseCode
                    conn.disconnect()
                    if (code !in 200..299) {
                        error("Firebase HTTP $code")
                    }
                    markSynced("Sincronizado con Firebase")
                    "Sincronizado con Firebase (HTTP $code)"
                }

                CloudProvider.LOCAL -> "Almacenamiento local actualizado."
            }
        }
    }

    override suspend fun pullFromCloud(): Result<String?> = withContext(Dispatchers.IO) {
        val cfg = _cloudConfig.value
        if (cfg.provider == CloudProvider.LOCAL || cfg.endpointUrl.isBlank()) {
            return@withContext Result.success(null)
        }

        runCatching {
            when (cfg.provider) {
                CloudProvider.SUPABASE -> {
                    val targetUrl = "${cfg.endpointUrl}/rest/v1/roomies_snapshots?id=eq.roomies_main_arena&select=payload"
                    val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                        if (cfg.apiKey.isNotBlank()) {
                            setRequestProperty("apikey", cfg.apiKey)
                            setRequestProperty("Authorization", "Bearer ${cfg.apiKey}")
                        }
                    }
                    val code = conn.responseCode
                    val text = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    if (code !in 200..299) error("Supabase HTTP $code")
                    val arr = JSONArray(text)
                    if (arr.length() > 0) {
                        val payload = arr.getJSONObject(0).optJSONObject("payload")
                        markSynced("Descargado de Supabase")
                        payload?.toString()
                    } else null
                }

                CloudProvider.FIREBASE -> {
                    val authQuery = if (cfg.apiKey.isNotBlank()) "?auth=${cfg.apiKey}" else ""
                    val targetUrl = "${cfg.endpointUrl}/roomies_arena.json$authQuery"
                    val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        connectTimeout = 8000
                        readTimeout = 8000
                    }
                    val code = conn.responseCode
                    val text = conn.inputStream.bufferedReader().readText()
                    conn.disconnect()
                    if (code !in 200..299) error("Firebase HTTP $code")
                    if (text == "null" || text.isBlank()) null else {
                        markSynced("Descargado de Firebase")
                        text
                    }
                }

                CloudProvider.LOCAL -> null
            }
        }
    }

    private fun markSynced(label: String) {
        val now = System.currentTimeMillis()
        prefs.edit().putLong("last_synced", now).apply()
        _cloudConfig.value = _cloudConfig.value.copy(
            lastSyncedAt = now,
            syncStatusLabel = label
        )
    }
}
