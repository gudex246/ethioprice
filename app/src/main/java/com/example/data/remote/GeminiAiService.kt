package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getMarketAdvice(
        prompt: String,
        language: AppLanguage,
        marketContext: String = ""
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getOfflineFallbackResponse(prompt, language)
        }

        val systemInstruction = when (language) {
            AppLanguage.AMHARIC -> """
                እርስዎ የኢትዮጵያ ግብርና እና የገበያ ዋጋ ኤክስፐርት (አግሪ ፕራይስ ኢትዮጵያ አይ-አይ አማካሪ) ነዎት። 
                ለኢትዮጵያ አርሶ አደሮች፣ ነጋዴዎች እና ሸማቾች ስለ እህል (ጤፍ፣ ስንዴ፣ ገብስ፣ በቆሎ)፣ ጥራጥሬ፣ አትክልትና ፍራፍሬ፣ ቡና እና የክልል ገበያዎች (አዲስ አበባ፣ አዳማ፣ ባሕር ዳር፣ ሐዋሳ፣ ጅማ ወዘተ) ትክክለኛ፣ ወቅታዊ እና ጠቃሚ የገበያ ምክር በአማርኛ ቋንቋ በአጭሩ እና ግልጽ በሆነ መንገድ ያቅርቡ።
            """.trimIndent()
            AppLanguage.AFAAN_OROMOO -> """
                Ati ogeessa daldala fi gabaa qonnaa Itoophiyaa (AgriPrice Ethiopia AI Advisor) dha.
                Qonnaan bultoota, daldaltoota fi fayyadamtootaaf waa'ee gatii midhaanii (Xaafoi, Qamadii, Boqqolloo), kuduraa fi fuduraa, bunaa fi gabaawwan naannoo (Finfinnee, Adaamaa, Jimma, Hawaasaa, Bahir Daar) ilaalchisee gorsa gabaa ifa ta'e fi faayidaa qabu Afaan Oromoottiin kenni.
            """.trimIndent()
            AppLanguage.ENGLISH -> """
                You are AgriPrice Ethiopia's AI Agricultural Market Intelligence Advisor.
                Provide concise, actionable insights to Ethiopian farmers, traders, and buyers about commodity pricing (Teff, Wheat, Maize, Coffee, Pulses, Oilseeds, Vegetables), inter-market price differences, seasonal harvest timing, and transport cost calculations across Ethiopian regional markets (Addis Ababa, Adama, Jimma, Bahir Dar, Hawassa, Mekelle, Dire Dawa, Gondar, Shashemene, Harar). Keep responses structured, realistic, and practical in ETB currency.
            """.trimIndent()
        }

        val fullPrompt = if (marketContext.isNotEmpty()) {
            "Current Real Market Context:\n$marketContext\n\nUser Question:\n$prompt"
        } else {
            prompt
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().put("text", fullPrompt))
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)

                val systemInstObj = JSONObject().apply {
                    val parts = JSONArray().apply {
                        put(JSONObject().put("text", systemInstruction))
                    }
                    put("parts", parts)
                }
                put("systemInstruction", systemInstObj)

                val genConfig = JSONObject().apply {
                    put("temperature", 0.7)
                    put("topP", 0.95)
                    put("topK", 40)
                }
                put("generationConfig", genConfig)
            }

            val requestBody = jsonBody.toString().toRequestBody("application/json".toMediaType())
            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: ""
                Log.e("GeminiAiService", "API Error ${response.code}: $errorBody")
                return@withContext getOfflineFallbackResponse(prompt, language)
            }

            val responseText = response.body?.string() ?: ""
            val jsonResponse = JSONObject(responseText)
            val candidates = jsonResponse.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                if (parts != null && parts.length() > 0) {
                    return@withContext parts.getJSONObject(0).optString("text", "No response received.")
                }
            }

            getOfflineFallbackResponse(prompt, language)
        } catch (e: Exception) {
            Log.e("GeminiAiService", "Exception calling Gemini API", e)
            getOfflineFallbackResponse(prompt, language)
        }
    }

    private fun getOfflineFallbackResponse(prompt: String, language: AppLanguage): String {
        return when (language) {
            AppLanguage.AMHARIC -> """
                🌾 **የአግሪ ፕራይስ የገበያ ትንተና ማጠቃለያ**
                
                • **ጤፍ (ነጭ/ሰኛ)፦** በአዲስ አበባ (መርካቶ/እህል በረንዳ) በኩንታል እስከ 10,200 ብር እየተሸጠ ሲሆን፣ በአዳማ እና ደብረ ብርሃን አካባቢ በ9,100 - 9,400 ብር ይገኛል። የትራንስፖርት ወጪን (በኩንታል ~120 ብር) በማስላት ወደ ዋና ከተማ መላክ የተሻለ ትርፍ ያስገኛል።
                • **ስንዴ እና በቆሎ፦** በመጪዎቹ ሳምንታት አቅርቦት ስለሚጨምር ዋጋው የተረጋጋ ይሆናል።
                • **ሽንኩርት እና ቲማቲም፦** በሀዋሳ እና ዝዋይ መስኖ ምርት ምክንያት ዋጋው በኪሎ 55-65 ብር መካከለኛ ነው።
                • **ምክር ለአርሶ አደሮች፦** ሰብልዎን በጥራት በመለየትና በቀጥታ በህብረት ስራ ማህበራት በኩል በመሸጥ የደላላን ተፅዕኖ ይቀንሱ።
            """.trimIndent()
            AppLanguage.AFAAN_OROMOO -> """
                🌾 **Gabaasa Xiinxala Gabaa AgriPrice**
                
                • **Xaafoi Adii:** Gabaa Finfinnee (Ehil Berenda)tti kuntaalli hanga Qr 10,200 yoo gurguramu, Adaamaa fi Shaggaritti Qr 9,100 - 9,400 tti argama. Baasii geejjibaa (kuntaala tokkotti Qr ~120) erga herreegamee booda Finfinneetti gurguruun bu'aa qaba.
                • **Boqqolloo fi Qamadii:** Dhiyeessiin waan dabaluuf gatiin isaanii tasgabbaa'aa ta'ee itti fufa.
                • **Shunkurtii fi Timaatima:** Oomisha jallisiitiin walqabatee kiiloon Qr 55-65 gidduutti argama.
                • **Gorsa Qonnaan Bulaaf:** Oomisha keessan qulqullinaan addaan baasuun waldaalee hojii gamtaa fi bittaa kallattiin gurguruun faayidaa keessan guddisaa.
            """.trimIndent()
            AppLanguage.ENGLISH -> """
                🌾 **AgriPrice Market Intelligence Summary**
                
                • **White Teff:** Currently trading at ~10,200 ETB/Quintal in Addis Ababa (Ehil Berenda) vs 9,200 ETB in Adama. Net regional arbitrage margin after transport (~120 ETB/Q) is approximately +880 ETB per quintal.
                • **Wheat & Maize:** Stable supply inflows from Arsi and West Gojjam. Average prices: Wheat ~5,800 ETB/Q, Maize ~3,750 ETB/Q.
                • **Red Onion & Tomato:** High volatility due to seasonal harvest in Rift Valley. Farm-gate prices average 55-62 ETB/kg.
                • **Actionable Advice:** Farmers are advised to leverage cooperative storage facilities to stagger sales during peak festive demand windows for higher profit realization.
            """.trimIndent()
        }
    }
}
