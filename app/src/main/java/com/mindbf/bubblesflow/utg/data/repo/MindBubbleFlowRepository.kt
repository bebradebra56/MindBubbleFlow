package com.mindbf.bubblesflow.utg.data.repo

import android.util.Log
import com.mindbf.bubblesflow.utg.domain.model.MindBubbleFlowEntity
import com.mindbf.bubblesflow.utg.domain.model.MindBubbleFlowParam
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication.Companion.MIND_BUBBLE_FLOW_MAIN_TAG
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface MindBubbleFlowApi {
    @Headers("Content-Type: application/json")
    @POST("config.php")
    fun mindBubbleFlowGetClient(
        @Body jsonString: JsonObject,
    ): Call<MindBubbleFlowEntity>
}


private const val MIND_BUBBLE_FLOW_MAIN = "https://mindbubblefllow.com/"
class MindBubbleFlowRepository {

    suspend fun mindBubbleFlowGetClient(
        mindBubbleFlowParam: MindBubbleFlowParam,
        mindBubbleFlowConversion: MutableMap<String, Any>?
    ): MindBubbleFlowEntity? {
        val gson = Gson()
        val api = mindBubbleFlowGetApi(MIND_BUBBLE_FLOW_MAIN, null)

        val mindBubbleFlowJsonObject = gson.toJsonTree(mindBubbleFlowParam).asJsonObject
        mindBubbleFlowConversion?.forEach { (key, value) ->
            val element: JsonElement = gson.toJsonTree(value)
            mindBubbleFlowJsonObject.add(key, element)
        }
        return try {
            val mindBubbleFlowRequest: Call<MindBubbleFlowEntity> = api.mindBubbleFlowGetClient(
                jsonString = mindBubbleFlowJsonObject,
            )
            val mindBubbleFlowResult = mindBubbleFlowRequest.awaitResponse()
            Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: Result code: ${mindBubbleFlowResult.code()}")
            if (mindBubbleFlowResult.code() == 200) {
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: Get request success")
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: Code = ${mindBubbleFlowResult.code()}")
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: ${mindBubbleFlowResult.body()}")
                mindBubbleFlowResult.body()
            } else {
                null
            }
        } catch (e: java.lang.Exception) {
            Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: Get request failed")
            Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Retrofit: ${e.message}")
            null
        }
    }


    private fun mindBubbleFlowGetApi(url: String, client: OkHttpClient?) : MindBubbleFlowApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }


}
