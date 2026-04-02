package com.mindbf.bubblesflow.utg.domain.model

import com.google.gson.annotations.SerializedName


private const val MIND_BUBBLE_FLOW_A = "com.mindbf.bubblesflow"
private const val MIND_BUBBLE_FLOW_B = "mindbubbleflow"
data class MindBubbleFlowParam (
    @SerializedName("af_id")
    val mindBubbleFlowAfId: String,
    @SerializedName("bundle_id")
    val mindBubbleFlowBundleId: String = MIND_BUBBLE_FLOW_A,
    @SerializedName("os")
    val mindBubbleFlowOs: String = "Android",
    @SerializedName("store_id")
    val mindBubbleFlowStoreId: String = MIND_BUBBLE_FLOW_A,
    @SerializedName("locale")
    val mindBubbleFlowLocale: String,
    @SerializedName("push_token")
    val mindBubbleFlowPushToken: String,
    @SerializedName("firebase_project_id")
    val mindBubbleFlowFirebaseProjectId: String = MIND_BUBBLE_FLOW_B,

    )