package com.mindbf.bubblesflow.utg.domain.model

import com.google.gson.annotations.SerializedName


data class MindBubbleFlowEntity (
    @SerializedName("ok")
    val mindBubbleFlowOk: String,
    @SerializedName("url")
    val mindBubbleFlowUrl: String,
    @SerializedName("expires")
    val mindBubbleFlowExpires: Long,
)