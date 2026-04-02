package com.mindbf.bubblesflow.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {
    companion object {
        val MOTION_SPEED = stringPreferencesKey("motion_speed")
        val BUBBLE_SIZE_SCALE = floatPreferencesKey("bubble_size_scale")
        val INTERACTION_MODE = stringPreferencesKey("interaction_mode")
        val USER_NAME = stringPreferencesKey("user_name")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
    }

    val motionSpeed: Flow<String> = context.dataStore.data.map { it[MOTION_SPEED] ?: "normal" }
    val bubbleSizeScale: Flow<Float> = context.dataStore.data.map { it[BUBBLE_SIZE_SCALE] ?: 1.0f }
    val interactionMode: Flow<String> = context.dataStore.data.map { it[INTERACTION_MODE] ?: "drag" }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "User" }
    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { it[ONBOARDING_COMPLETED] ?: false }
    val avatarUri: Flow<String> = context.dataStore.data.map { it[AVATAR_URI] ?: "" }

    suspend fun setMotionSpeed(speed: String) {
        context.dataStore.edit { it[MOTION_SPEED] = speed }
    }

    suspend fun setBubbleSizeScale(scale: Float) {
        context.dataStore.edit { it[BUBBLE_SIZE_SCALE] = scale }
    }

    suspend fun setInteractionMode(mode: String) {
        context.dataStore.edit { it[INTERACTION_MODE] = mode }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setAvatarUri(uri: String) {
        context.dataStore.edit { it[AVATAR_URI] = uri }
    }
}
