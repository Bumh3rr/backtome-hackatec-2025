package com.prototipo.data.service

import com.prototipo.data.model.response.PredictionResponse
import com.prototipo.data.model.request.TextPredictionRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface NoteService {

    @POST("analyze")
    suspend fun analyzeSentiment(@Body request: TextPredictionRequest): Response<PredictionResponse>

}