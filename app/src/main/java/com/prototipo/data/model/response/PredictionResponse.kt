package com.prototipo.data.model.response

data class PredictionResponse(
    val analysis: Analysis = Analysis()
){
}

data class Analysis(
    val full_text: String = "",
    val sentence_analysis: List<SentenceItem> = emptyList(),
    val sentiment_distribution: Map<String, Int> = emptyMap(),
    val alerts: List<AlertItem> = emptyList(),
    val predominant_sentiment: String = ""
){}

data class SentenceItem(
    val sentence: String = "",
    val predicted_label: String = "",
    val score: Double = 0.0
){}

data class AlertItem(
    val type: String = "",
    val description: String = "",
    val context_sentence_1: String = "",
    val context_sentence_2: String = ""
){}
