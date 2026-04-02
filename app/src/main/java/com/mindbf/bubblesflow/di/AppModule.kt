package com.mindbf.bubblesflow.di

import androidx.room.Room
import com.mindbf.bubblesflow.data.local.AppDatabase
import com.mindbf.bubblesflow.data.repository.ActivityLogRepository
import com.mindbf.bubblesflow.data.repository.CategoryRepository
import com.mindbf.bubblesflow.data.repository.ProjectRepository
import com.mindbf.bubblesflow.data.repository.SettingsRepository
import com.mindbf.bubblesflow.data.repository.TaskRepository
import com.mindbf.bubblesflow.ui.viewmodel.AnalyticsViewModel
import com.mindbf.bubblesflow.ui.viewmodel.BubbleBoardViewModel
import com.mindbf.bubblesflow.ui.viewmodel.CategoryViewModel
import com.mindbf.bubblesflow.ui.viewmodel.DashboardViewModel
import com.mindbf.bubblesflow.ui.viewmodel.ProjectViewModel
import com.mindbf.bubblesflow.ui.viewmodel.SettingsViewModel
import com.mindbf.bubblesflow.ui.viewmodel.TaskViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            AppDatabase::class.java,
            "mindbubbleflow.db"
        ).build()
    }

    single { get<AppDatabase>().taskDao() }
    single { get<AppDatabase>().categoryDao() }
    single { get<AppDatabase>().projectDao() }
    single { get<AppDatabase>().activityLogDao() }

    singleOf(::TaskRepository)
    singleOf(::CategoryRepository)
    singleOf(::ProjectRepository)
    singleOf(::ActivityLogRepository)
    single { SettingsRepository(androidContext()) }

    viewModelOf(::DashboardViewModel)
    viewModelOf(::BubbleBoardViewModel)
    viewModelOf(::TaskViewModel)
    viewModelOf(::CategoryViewModel)
    viewModelOf(::ProjectViewModel)
    viewModelOf(::SettingsViewModel)
    viewModelOf(::AnalyticsViewModel)
}
