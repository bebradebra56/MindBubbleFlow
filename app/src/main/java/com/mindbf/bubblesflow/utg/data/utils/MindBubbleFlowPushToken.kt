package com.mindbf.bubblesflow.utg.data.utils

import android.util.Log
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import java.lang.Exception

class MindBubbleFlowPushToken {

    suspend fun mindBubbleFlowGetToken(
        mindBubbleFlowMaxAttempts: Int = 3,
        mindBubbleFlowDelayMs: Long = 1500
    ): String {

        repeat(mindBubbleFlowMaxAttempts - 1) {
            try {
                val mindBubbleFlowToken = FirebaseMessaging.getInstance().token.await()
                return mindBubbleFlowToken
            } catch (e: Exception) {
                Log.e(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Token error (attempt ${it + 1}): ${e.message}")
                delay(mindBubbleFlowDelayMs)
            }
        }

        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Token error final: ${e.message}")
            "null"
        }
    }


}