package com.mindbf.bubblesflow.utg.presentation.app

import android.app.Application
import android.util.Log
import android.view.WindowManager
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.appsflyer.deeplink.DeepLink
import com.appsflyer.deeplink.DeepLinkListener
import com.appsflyer.deeplink.DeepLinkResult
import com.mindbf.bubblesflow.di.appModule
import com.mindbf.bubblesflow.utg.presentation.di.mindBubbleFlowModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.awaitResponse
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query


sealed interface MindBubbleFlowAppsFlyerState {
    data object MindBubbleFlowDefault : MindBubbleFlowAppsFlyerState
    data class MindBubbleFlowSuccess(val mindBubbleFlowData: MutableMap<String, Any>?) :
        MindBubbleFlowAppsFlyerState

    data object MindBubbleFlowError : MindBubbleFlowAppsFlyerState
}

interface MindBubbleFlowAppsApi {
    @Headers("Content-Type: application/json")
    @GET(MIND_BUBBLE_FLOW_LIN)
    fun mindBubbleFlowGetClient(
        @Query("devkey") devkey: String,
        @Query("device_id") deviceId: String,
    ): Call<MutableMap<String, Any>?>
}

private const val MIND_BUBBLE_FLOW_APP_DEV = "jJM99DLJz4NK7ecEorFDzU"
private const val MIND_BUBBLE_FLOW_LIN = "com.mindbf.bubblesflow"

class MindBubbleFlowApplication : Application() {

    private var mindBubbleFlowIsResumed = false
    ///////
    private var mindBubbleFlowConversionTimeoutJob: Job? = null
    private var mindBubbleFlowDeepLinkData: MutableMap<String, Any>? = null

    override fun onCreate() {
        super.onCreate()

        val appsflyer = AppsFlyerLib.getInstance()
        mindBubbleFlowSetDebufLogger(appsflyer)
        mindBubbleFlowMinTimeBetween(appsflyer)

        AppsFlyerLib.getInstance().subscribeForDeepLink(object : DeepLinkListener {
            override fun onDeepLinking(p0: DeepLinkResult) {
                when (p0.status) {
                    DeepLinkResult.Status.FOUND -> {
                        mindBubbleFlowExtractDeepMap(p0.deepLink)
                        Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onDeepLinking found: ${p0.deepLink}")

                    }

                    DeepLinkResult.Status.NOT_FOUND -> {
                        Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onDeepLinking not found: ${p0.deepLink}")
                    }

                    DeepLinkResult.Status.ERROR -> {
                        Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onDeepLinking error: ${p0.error}")
                    }
                }
            }

        })


        appsflyer.init(
            MIND_BUBBLE_FLOW_APP_DEV,
            object : AppsFlyerConversionListener {
                override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
                    //////////
                    mindBubbleFlowConversionTimeoutJob?.cancel()
                    Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onConversionDataSuccess: $p0")

                    val afStatus = p0?.get("af_status")?.toString() ?: "null"
                    if (afStatus == "Organic") {
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                delay(5000)
                                val api = mindBubbleFlowGetApi(
                                    "https://gcdsdk.appsflyer.com/install_data/v4.0/",
                                    null
                                )
                                val response = api.mindBubbleFlowGetClient(
                                    devkey = MIND_BUBBLE_FLOW_APP_DEV,
                                    deviceId = mindBubbleFlowGetAppsflyerId()
                                ).awaitResponse()

                                val resp = response.body()
                                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "After 5s: $resp")
                                if (resp?.get("af_status") == "Organic" || resp?.get("af_status") == null) {
                                    mindBubbleFlowResume(
                                        MindBubbleFlowAppsFlyerState.MindBubbleFlowError
                                    )
                                } else {
                                    mindBubbleFlowResume(
                                        MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess(
                                            resp
                                        )
                                    )
                                }
                            } catch (d: Exception) {
                                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Error: ${d.message}")
                                mindBubbleFlowResume(MindBubbleFlowAppsFlyerState.MindBubbleFlowError)
                            }
                        }
                    } else {
                        mindBubbleFlowResume(
                            MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess(
                                p0
                            )
                        )
                    }
                }

                override fun onConversionDataFail(p0: String?) {
                    /////////
                    mindBubbleFlowConversionTimeoutJob?.cancel()
                    Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onConversionDataFail: $p0")
                    mindBubbleFlowResume(MindBubbleFlowAppsFlyerState.MindBubbleFlowError)
                }

                override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
                    Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onAppOpenAttribution")
                }

                override fun onAttributionFailure(p0: String?) {
                    Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "onAttributionFailure: $p0")
                }
            },
            this
        )

        appsflyer.start(this, MIND_BUBBLE_FLOW_APP_DEV, object :
            AppsFlyerRequestListener {
            override fun onSuccess() {
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "AppsFlyer started")
            }

            override fun onError(p0: Int, p1: String) {
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "AppsFlyer start error: $p0 - $p1")
            }
        })
        ///////////
        mindBubbleFlowStartConversionTimeout()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@MindBubbleFlowApplication)
            modules(
                listOf(
                    mindBubbleFlowModule, appModule
                )
            )
        }
    }

    private fun mindBubbleFlowExtractDeepMap(dl: DeepLink) {
        val map = mutableMapOf<String, Any>()
        dl.deepLinkValue?.let { map["deep_link_value"] = it }
        dl.mediaSource?.let { map["media_source"] = it }
        dl.campaign?.let { map["campaign"] = it }
        dl.campaignId?.let { map["campaign_id"] = it }
        dl.afSub1?.let { map["af_sub1"] = it }
        dl.afSub2?.let { map["af_sub2"] = it }
        dl.afSub3?.let { map["af_sub3"] = it }
        dl.afSub4?.let { map["af_sub4"] = it }
        dl.afSub5?.let { map["af_sub5"] = it }
        dl.matchType?.let { map["match_type"] = it }
        dl.clickHttpReferrer?.let { map["click_http_referrer"] = it }
        dl.getStringValue("timestamp")?.let { map["timestamp"] = it }
        dl.isDeferred?.let { map["is_deferred"] = it }
        for (i in 1..10) {
            val key = "deep_link_sub$i"
            dl.getStringValue(key)?.let {
                if (!map.containsKey(key)) {
                    map[key] = it
                }
            }
        }
        Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "Extracted DeepLink data: $map")
        mindBubbleFlowDeepLinkData = map
    }
    /////////////////

    private fun mindBubbleFlowStartConversionTimeout() {
        mindBubbleFlowConversionTimeoutJob = CoroutineScope(Dispatchers.Main).launch {
            delay(30000)
            if (!mindBubbleFlowIsResumed) {
                Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "TIMEOUT: No conversion data received in 30s")
                mindBubbleFlowResume(MindBubbleFlowAppsFlyerState.MindBubbleFlowError)
            }
        }
    }

    private fun mindBubbleFlowResume(state: MindBubbleFlowAppsFlyerState) {
        ////////////
        mindBubbleFlowConversionTimeoutJob?.cancel()
        if (state is MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess) {
            val convData = state.mindBubbleFlowData ?: mutableMapOf()
            val deepData = mindBubbleFlowDeepLinkData ?: mutableMapOf()
            val merged = mutableMapOf<String, Any>().apply {
                putAll(convData)
                for ((key, value) in deepData) {
                    if (!containsKey(key)) {
                        put(key, value)
                    }
                }
            }
            if (!mindBubbleFlowIsResumed) {
                mindBubbleFlowIsResumed = true
                mindBubbleFlowConversionFlow.value =
                    MindBubbleFlowAppsFlyerState.MindBubbleFlowSuccess(merged)
            }
        } else {
            if (!mindBubbleFlowIsResumed) {
                mindBubbleFlowIsResumed = true
                mindBubbleFlowConversionFlow.value = state
            }
        }
    }

    private fun mindBubbleFlowGetAppsflyerId(): String {
        val appsflyrid = AppsFlyerLib.getInstance().getAppsFlyerUID(this) ?: ""
        Log.d(MIND_BUBBLE_FLOW_MAIN_TAG, "AppsFlyer: AppsFlyer Id = $appsflyrid")
        return appsflyrid
    }

    private fun mindBubbleFlowSetDebufLogger(appsflyer: AppsFlyerLib) {
        appsflyer.setDebugLog(true)
    }

    private fun mindBubbleFlowMinTimeBetween(appsflyer: AppsFlyerLib) {
        appsflyer.setMinTimeBetweenSessions(0)
    }

    private fun mindBubbleFlowGetApi(url: String, client: OkHttpClient?): MindBubbleFlowAppsApi {
        val retrofit = Retrofit.Builder()
            .baseUrl(url)
            .client(client ?: OkHttpClient.Builder().build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        return retrofit.create()
    }

    companion object {
        var mindBubbleFlowInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN
        val mindBubbleFlowConversionFlow: MutableStateFlow<MindBubbleFlowAppsFlyerState> = MutableStateFlow(
            MindBubbleFlowAppsFlyerState.MindBubbleFlowDefault
        )
        var MIND_BUBBLE_FLOW_FB_LI: String? = null
        const val MIND_BUBBLE_FLOW_MAIN_TAG = "MindBubbleFlowMainTag"
    }
}