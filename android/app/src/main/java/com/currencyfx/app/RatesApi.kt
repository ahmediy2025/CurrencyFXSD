package com.currencyfx.app

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Live rates from the ECB-backed Frankfurter API (no API key required). */
object RatesApi {
    private const val BASE_URL = "https://api.frankfurter.dev/v1/latest"

    /** Result of a fetch: units of each currency per 1 USD, plus the rate date (yyyy-MM-dd). */
    data class Snapshot(val rates: Map<String, Double>, val date: String)

    /** Blocking network call; run it off the main thread. Throws on network or parse errors. */
    fun fetch(codes: List<String>): Snapshot {
        val symbols = codes.filter { it != "USD" }.joinToString(",")
        val connection = URL("$BASE_URL?base=USD&symbols=$symbols").openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val ratesJson = json.getJSONObject("rates")
            val rates = mutableMapOf("USD" to 1.0)
            for (key in ratesJson.keys()) {
                rates[key] = ratesJson.getDouble(key)
            }
            return Snapshot(rates, json.getString("date"))
        } finally {
            connection.disconnect()
        }
    }
}
