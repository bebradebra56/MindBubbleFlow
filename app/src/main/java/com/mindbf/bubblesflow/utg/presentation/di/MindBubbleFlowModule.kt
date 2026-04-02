package com.mindbf.bubblesflow.utg.presentation.di

import com.mindbf.bubblesflow.utg.data.repo.MindBubbleFlowRepository
import com.mindbf.bubblesflow.utg.data.shar.MindBubbleFlowSharedPreference
import com.mindbf.bubblesflow.utg.data.utils.MindBubbleFlowPushToken
import com.mindbf.bubblesflow.utg.data.utils.MindBubbleFlowSystemService
import com.mindbf.bubblesflow.utg.domain.usecases.MindBubbleFlowGetAllUseCase
import com.mindbf.bubblesflow.utg.presentation.pushhandler.MindBubbleFlowPushHandler
import com.mindbf.bubblesflow.utg.presentation.ui.load.MindBubbleFlowLoadViewModel
import com.mindbf.bubblesflow.utg.presentation.ui.view.MindBubbleFlowViFun
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val mindBubbleFlowModule = module {
    factory {
        MindBubbleFlowPushHandler()
    }
    single {
        MindBubbleFlowRepository()
    }
    single {
        MindBubbleFlowSharedPreference(get())
    }
    factory {
        MindBubbleFlowPushToken()
    }
    factory {
        MindBubbleFlowSystemService(get())
    }
    factory {
        MindBubbleFlowGetAllUseCase(
            get(), get(), get()
        )
    }
    factory {
        MindBubbleFlowViFun(get())
    }
    viewModel {
        MindBubbleFlowLoadViewModel(get(), get(), get())
    }
}