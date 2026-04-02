package com.mindbf.bubblesflow.utg.domain.usecases

import android.util.Log
import com.mindbf.bubblesflow.utg.data.repo.MindBubbleFlowRepository
import com.mindbf.bubblesflow.utg.data.utils.MindBubbleFlowPushToken
import com.mindbf.bubblesflow.utg.data.utils.MindBubbleFlowSystemService
import com.mindbf.bubblesflow.utg.domain.model.MindBubbleFlowEntity
import com.mindbf.bubblesflow.utg.domain.model.MindBubbleFlowParam
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication

class MindBubbleFlowGetAllUseCase(
    private val mindBubbleFlowRepository: MindBubbleFlowRepository,
    private val mindBubbleFlowSystemService: MindBubbleFlowSystemService,
    private val mindBubbleFlowPushToken: MindBubbleFlowPushToken,
) {
    suspend operator fun invoke(conversion: MutableMap<String, Any>?) : MindBubbleFlowEntity?{
        val params = MindBubbleFlowParam(
            mindBubbleFlowLocale = mindBubbleFlowSystemService.mindBubbleFlowGetLocale(),
            mindBubbleFlowPushToken = mindBubbleFlowPushToken.mindBubbleFlowGetToken(),
            mindBubbleFlowAfId = mindBubbleFlowSystemService.mindBubbleFlowGetAppsflyerId()
        )
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Params for request: $params")
        return mindBubbleFlowRepository.mindBubbleFlowGetClient(params, conversion)
    }



}