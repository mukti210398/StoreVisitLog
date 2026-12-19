package com.storewizard.sync

import com.storewizard.BuildConfig
import com.storewizard.domain.Visit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

interface VisitApi {
    suspend fun upload(visit: Visit): Boolean
}

class HttpVisitApi : VisitApi {
    override suspend fun upload(visit: Visit): Boolean = withContext(Dispatchers.IO) {
        val connection = URL(BuildConfig.VISITS_API_URL).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Idempotency-Key", visit.id)
            val body = JSONObject().put("id", visit.id).put("shopName", visit.shopName)
                .put("outcome", visit.outcome.name).put("note", visit.note)
                .put("createdAt", visit.createdAt).toString()
            connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            connection.responseCode in 200..299
        } finally {
            connection.disconnect()
        }
    }
}
