package com.mindbf.bubblesflow.utg.presentation.ui.load

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mindbf.bubblesflow.utg.data.shar.MindBubbleFlowSharedPreference
import com.mindbf.bubblesflow.utg.data.utils.MindBubbleFlowSystemService
import com.mindbf.bubblesflow.utg.domain.usecases.MindBubbleFlowGetAllUseCase
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowAppsFlyerState
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MindBubbleFlowLoadViewModel(
    private val mindBubbleFlowGetAllUseCase: MindBubbleFlowGetAllUseCase,
    private val mindBubbleFlowSharedPreference: MindBubbleFlowSharedPreference,
    private val mindBubbleFlowSystemService: MindBubbleFlowSystemService
) : ViewModel() {

    private val _mindBubbleFlowHomeScreenState: MutableStateFlow<MindBubbleFlowHomeScreenState> =
        MutableStateFlow(MindBubbleFlowHomeScreenState.MindBubbleFlowLoading)
    val mindBubbleFlowHomeScreenState = _mindBubbleFlowHomeScreenState.asStateFlow()

    private var mindBubbleFlowGetApps = false


    init {
        viewModelScope.launch {
            when (mindBubbleFlowSharedPreference.mindBubbleFlowAppState) {
                0 -> {
                    if (mindBubbleFlowSystemService.mindBubbleFlowIsOnline()) {
                        MindBubbleFlowApplication.mindBubbleFlowConversionFlow.collect {
                            when(it) {
                                MindBubbleFlowAppsFlyerState.MindBubbleFlowDefault -> {}
                                MindBubbleFlowAppsFlyerState.MindBubbleFlowError -> {
                                    mindBubbleFlowSharedPreference.mindBubbleFlowAppState = 2
                                    _mindBubbleFlowHomeScreenState.value =
                                        MindBubbleFlowHomeScreenState.MindBubbleFlowError
                                    mindBubbleFlowGetApps = true
                                }
                                is MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess -> {
                                    if (!mindBubbleFlowGetApps) {
                                        mindBubbleFlowGetData(it.mindBubbleFlowData)
                                        mindBubbleFlowGetApps = true
                                    }
                                }
                            }
                        }
                    } else {
                        _mindBubbleFlowHomeScreenState.value =
                            MindBubbleFlowHomeScreenState.MindBubbleFlowNotInternet
                    }
                }
                1 -> {
                    if (mindBubbleFlowSystemService.mindBubbleFlowIsOnline()) {
                        if (MindBubbleFlowApplication.MIND_BUBBLE_FLOW_FB_LI != null) {
                            _mindBubbleFlowHomeScreenState.value =
                                MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(
                                    MindBubbleFlowApplication.MIND_BUBBLE_FLOW_FB_LI.toString()
                                )
                        } else if (System.currentTimeMillis() / 1000 > mindBubbleFlowSharedPreference.mindBubbleFlowExpired) {
                            Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Current time more then expired, repeat request")
                            MindBubbleFlowApplication.mindBubbleFlowConversionFlow.collect {
                                when(it) {
                                    MindBubbleFlowAppsFlyerState.MindBubbleFlowDefault -> {}
                                    MindBubbleFlowAppsFlyerState.MindBubbleFlowError -> {
                                        _mindBubbleFlowHomeScreenState.value =
                                            MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(
                                                mindBubbleFlowSharedPreference.mindBubbleFlowSavedUrl
                                            )
                                        mindBubbleFlowGetApps = true
                                    }
                                    is MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess -> {
                                        if (!mindBubbleFlowGetApps) {
                                            mindBubbleFlowGetData(it.mindBubbleFlowData)
                                            mindBubbleFlowGetApps = true
                                        }
                                    }
                                }
                            }
                        } else {
                            Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Current time less then expired, use saved url")
                            _mindBubbleFlowHomeScreenState.value =
                                MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(
                                    mindBubbleFlowSharedPreference.mindBubbleFlowSavedUrl
                                )
                        }
                    } else {
                        _mindBubbleFlowHomeScreenState.value =
                            MindBubbleFlowHomeScreenState.MindBubbleFlowNotInternet
                    }
                }
                2 -> {
                    _mindBubbleFlowHomeScreenState.value =
                        MindBubbleFlowHomeScreenState.MindBubbleFlowError
                }
            }
        }
    }


    private suspend fun mindBubbleFlowGetData(conversation: MutableMap<String, Any>?) {
        val mindBubbleFlowData = mindBubbleFlowGetAllUseCase.invoke(conversation)
        if (mindBubbleFlowSharedPreference.mindBubbleFlowAppState == 0) {
            if (mindBubbleFlowData == null) {
                mindBubbleFlowSharedPreference.mindBubbleFlowAppState = 2
                _mindBubbleFlowHomeScreenState.value =
                    MindBubbleFlowHomeScreenState.MindBubbleFlowError
            } else {
                mindBubbleFlowSharedPreference.mindBubbleFlowAppState = 1
                mindBubbleFlowSharedPreference.apply {
                    mindBubbleFlowExpired = mindBubbleFlowData.mindBubbleFlowExpires
                    mindBubbleFlowSavedUrl = mindBubbleFlowData.mindBubbleFlowUrl
                }
                _mindBubbleFlowHomeScreenState.value =
                    MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(mindBubbleFlowData.mindBubbleFlowUrl)
            }
        } else  {
            if (mindBubbleFlowData == null) {
                _mindBubbleFlowHomeScreenState.value =
                    MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(
                        mindBubbleFlowSharedPreference.mindBubbleFlowSavedUrl
                    )
            } else {
                mindBubbleFlowSharedPreference.apply {
                    mindBubbleFlowExpired = mindBubbleFlowData.mindBubbleFlowExpires
                    mindBubbleFlowSavedUrl = mindBubbleFlowData.mindBubbleFlowUrl
                }
                _mindBubbleFlowHomeScreenState.value =
                    MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess(mindBubbleFlowData.mindBubbleFlowUrl)
            }
        }
    }


    sealed class MindBubbleFlowHomeScreenState {
        data object MindBubbleFlowLoading : MindBubbleFlowHomeScreenState()
        data object MindBubbleFlowError : MindBubbleFlowHomeScreenState()
        data class MindBubbleFlowSuccess(val data: String) : MindBubbleFlowHomeScreenState()
        data object MindBubbleFlowNotInternet: MindBubbleFlowHomeScreenState()
    }
}