package com.mindbf.bubblesflow.utg.presentation.ui.view

import android.annotation.SuppressLint
import android.widget.FrameLayout
import androidx.lifecycle.ViewModel

class MindBubbleFlowDataStore : ViewModel(){
    val mindBubbleFlowViList: MutableList<MindBubbleFlowVi> = mutableListOf()
    var mindBubbleFlowIsFirstCreate = true
    @SuppressLint("StaticFieldLeak")
    lateinit var mindBubbleFlowContainerView: FrameLayout
    @SuppressLint("StaticFieldLeak")
    lateinit var mindBubbleFlowView: MindBubbleFlowVi

}