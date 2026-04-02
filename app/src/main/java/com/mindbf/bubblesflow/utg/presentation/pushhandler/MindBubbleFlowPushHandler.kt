package com.mindbf.bubblesflow.utg.presentation.pushhandler

import android.os.Bundle
import android.util.Log
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication

class MindBubbleFlowPushHandler {
    fun mindBubbleFlowHandlePush(extras: Bundle?) {
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Extras from Push = ${extras?.keySet()}")
        if (extras != null) {
            val map = mindBubbleFlowBundleToMap(extras)
            Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Map from Push = $map")
            map?.let {
                if (map.containsKey("url")) {
                    MindBubbleFlowApplication.MIND_BUBBLE_FLOW_FB_LI = map["url"]
                    Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "UrlFromActivity = $map")
                }
            }
        } else {
            Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Push data no!")
        }
    }

    private fun mindBubbleFlowBundleToMap(extras: Bundle): Map<String, String?>? {
        val map: MutableMap<String, String?> = HashMap()
        val ks = extras.keySet()
        val iterator: Iterator<String> = ks.iterator()
        while (iterator.hasNext()) {
            val key = iterator.next()
            map[key] = extras.getString(key)
        }
        return map
    }

}