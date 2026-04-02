package com.mindbf.bubblesflow.utg.data.shar

import android.content.Context
import androidx.core.content.edit

class MindBubbleFlowSharedPreference(context: Context) {
    private val mindBubbleFlowPrefs = context.getSharedPreferences("mindBubbleFlowSharedPrefsAb", Context.MODE_PRIVATE)

    var mindBubbleFlowSavedUrl: String
        get() = mindBubbleFlowPrefs.getString(MIND_BUBBLE_FLOW_SAVED_URL, "") ?: ""
        set(value) = mindBubbleFlowPrefs.edit { putString(MIND_BUBBLE_FLOW_SAVED_URL, value) }

    var mindBubbleFlowExpired : Long
        get() = mindBubbleFlowPrefs.getLong(MIND_BUBBLE_FLOW_EXPIRED, 0L)
        set(value) = mindBubbleFlowPrefs.edit { putLong(MIND_BUBBLE_FLOW_EXPIRED, value) }

    var mindBubbleFlowAppState: Int
        get() = mindBubbleFlowPrefs.getInt(MIND_BUBBLE_FLOW_APPLICATION_STATE, 0)
        set(value) = mindBubbleFlowPrefs.edit { putInt(MIND_BUBBLE_FLOW_APPLICATION_STATE, value) }

    var mindBubbleFlowNotificationRequest: Long
        get() = mindBubbleFlowPrefs.getLong(MIND_BUBBLE_FLOW_NOTIFICAITON_REQUEST, 0L)
        set(value) = mindBubbleFlowPrefs.edit { putLong(MIND_BUBBLE_FLOW_NOTIFICAITON_REQUEST, value) }


    var mindBubbleFlowNotificationState:Int
        get() = mindBubbleFlowPrefs.getInt(MIND_BUBBLE_FLOW_NOTIFICATION_STATE, 0)
        set(value) = mindBubbleFlowPrefs.edit { putInt(MIND_BUBBLE_FLOW_NOTIFICATION_STATE, value) }

    companion object {
        private const val MIND_BUBBLE_FLOW_NOTIFICATION_STATE = "mindBubbleFlowNotificationState"
        private const val MIND_BUBBLE_FLOW_SAVED_URL = "mindBubbleFlowSavedUrl"
        private const val MIND_BUBBLE_FLOW_EXPIRED = "mindBubbleFlowExpired"
        private const val MIND_BUBBLE_FLOW_APPLICATION_STATE = "mindBubbleFlowApplicationState"
        private const val MIND_BUBBLE_FLOW_NOTIFICAITON_REQUEST = "mindBubbleFlowNotificationRequest"
    }
}