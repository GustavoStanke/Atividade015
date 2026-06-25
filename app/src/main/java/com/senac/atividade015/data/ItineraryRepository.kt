package com.senac.atividade015.data

class ItineraryRepository(private val geminiService: GeminiService) {
    suspend fun generateItinerary(apiKey: String, destination: String, duration: String, interests: String): String {
        val prompt = "Gere um roteiro turístico detalhado para $destination com duração de $duration dias. Interesses: $interests. Retorne apenas o roteiro formatado em texto legível."
        
        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt)
                    )
                )
            )
        )

        return try {
            val response = geminiService.generateContent(apiKey, request)
            response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Nenhum roteiro gerado."
        } catch (e: Exception) {
            "Erro ao gerar roteiro: ${e.message}"
        }
    }
}
