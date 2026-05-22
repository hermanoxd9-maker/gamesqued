package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini API Request Models ---
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

data class GeminiPart(
    @Json(name = "text") val text: String
)

data class GeminiGenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

// --- Gemini API Response Models ---
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    suspend fun getSquadBotResponse(prompt: String, chatHistory: List<GeminiContent>): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Simulated expert game strategist fallback response if key is placeholder
            return getLocalSquadBotReply(prompt)
        }

        val systemPrompt = GeminiContent(parts = listOf(GeminiPart(
            text = """You are SquadBot, the ultimate AI Tactician and Teammate Matchmaker for the gaming platform GameSquad! 
            You must speak with an energetic, helpful gamer personality. Use gamer terminology (meta, carry, squad up, GG, rank, lag, GGWP, lobby), but remain respectful.
            Your purpose is to help users find teammates, recommend configurations/games, give advice on FIFA styles, Valorant lineups, GTA missions, or Fortnite metas.
            Keep your responses punchy, beautifully spaced, and max 3-4 lines long so it fits in a nice chat bubble on a mobile screen."""
        )))

        // Merge history and the new prompt
        val contentsList = chatHistory.toMutableList().apply {
            add(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
        }

        return try {
            val response = api.generateContent(
                apiKey = apiKey,
                request = GeminiRequest(
                    contents = contentsList,
                    systemInstruction = systemPrompt,
                    generationConfig = GeminiGenerationConfig(temperature = 0.7f, maxOutputTokens = 300)
                )
            )
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "SquadBot is analyzing the servers... Try again, squad!"
        } catch (e: Exception) {
            e.printStackTrace()
            getLocalSquadBotReply(prompt)
        }
    }

    private fun getLocalSquadBotReply(prompt: String): String {
        val lowerPrompt = prompt.lowercase()
        return when {
            lowerPrompt.contains("hello") || lowerPrompt.contains("hi") || lowerPrompt.contains("hey") -> {
                "GG, squad! 🎮 I'm SquadBot, your AI Tactical Specialist. Ask me for Valorant tactics, GTA tips, FIFA metas, or to find a teammate!"
            }
            lowerPrompt.contains("valorant") || lowerPrompt.contains("val") -> {
                "Valorant is current state: Cypher is meta for site-anchoring, and Gekko's Wingman is incredible for quick plants. Need to match with a Duelist? Post your spec on LFG!"
            }
            lowerPrompt.contains("fifa") || lowerPrompt.contains("football") || lowerPrompt.contains("soccer") -> {
                "FUT strategy: The 4-3-2-1 layout is a tactical carry right now. Ensure your central mid has high physical stats, and trigger manual overlap runs for winger speed!"
            }
            lowerPrompt.contains("gta") || lowerPrompt.contains("heist") -> {
                "GTA V Online: For optimal payout speed, grind the Cayo Perico heist solo with the drainage pipe entry, or post in LFG to construct a heist crew right now!"
            }
            lowerPrompt.contains("fortnite") || lowerPrompt.contains("build") -> {
                "Fortnite tip: Land at locations with high titanium and shield potion spawn density. Always maintain high ground in the final circles, or let me know your preferred playstyle. Let's get that Crown!"
            }
            lowerPrompt.contains("teammate") || lowerPrompt.contains("lfg") || lowerPrompt.contains("find") -> {
                "I've got you covered, gamer! Hit the '+' button on the Looking-For-Team panel to instantly broadcast your rank and game. The community is responsive!"
            }
            else -> {
                "Analyzing Meta... 👾 That's an epic gaming strategy! If you're coordinating a squad, invite some active server members from the members list or post in the LFG area. GG!"
            }
        }
    }
}
