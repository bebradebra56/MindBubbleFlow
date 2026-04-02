package com.mindbf.bubblesflow

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.mindbf.bubblesflow.utg.MindBubbleFlowGlobalLayoutUtil
import com.mindbf.bubblesflow.utg.mindBubbleFlowSetupSystemBars
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication
import com.mindbf.bubblesflow.utg.presentation.pushhandler.MindBubbleFlowPushHandler
import org.koin.android.ext.android.inject

class MindBubbleFlowActivity : AppCompatActivity() {

    private val mindBubbleFlowPushHandler by inject<MindBubbleFlowPushHandler>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        mindBubbleFlowSetupSystemBars()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContentView(R.layout.activity_mind_bubble_flow)

        val mindBubbleFlowRootView = findViewById<View>(android.R.id.content)
        MindBubbleFlowGlobalLayoutUtil().mindBubbleFlowAssistActivity(this)
        ViewCompat.setOnApplyWindowInsetsListener(mindBubbleFlowRootView) { mindBubbleFlowView, mindBubbleFlowInsets ->
            val mindBubbleFlowSystemBars = mindBubbleFlowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            val mindBubbleFlowDisplayCutout = mindBubbleFlowInsets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val mindBubbleFlowIme = mindBubbleFlowInsets.getInsets(WindowInsetsCompat.Type.ime())


            val mindBubbleFlowTopPadding = maxOf(mindBubbleFlowSystemBars.top, mindBubbleFlowDisplayCutout.top)
            val mindBubbleFlowLeftPadding = maxOf(mindBubbleFlowSystemBars.left, mindBubbleFlowDisplayCutout.left)
            val mindBubbleFlowRightPadding = maxOf(mindBubbleFlowSystemBars.right, mindBubbleFlowDisplayCutout.right)
            window.setSoftInputMode(MindBubbleFlowApplication.mindBubbleFlowInputMode)

            if (window.attributes.softInputMode == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN) {
                Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "ADJUST PUN")
                val mindBubbleFlowBottomInset = maxOf(mindBubbleFlowSystemBars.bottom, mindBubbleFlowDisplayCutout.bottom)

                mindBubbleFlowView.setPadding(mindBubbleFlowLeftPadding, mindBubbleFlowTopPadding, mindBubbleFlowRightPadding, 0)

                mindBubbleFlowView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = mindBubbleFlowBottomInset
                }
            } else {
                Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "ADJUST RESIZE")

                val mindBubbleFlowBottomInset = maxOf(mindBubbleFlowSystemBars.bottom, mindBubbleFlowDisplayCutout.bottom, mindBubbleFlowIme.bottom)

                mindBubbleFlowView.setPadding(mindBubbleFlowLeftPadding, mindBubbleFlowTopPadding, mindBubbleFlowRightPadding, 0)

                mindBubbleFlowView.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = mindBubbleFlowBottomInset
                }
            }



            WindowInsetsCompat.CONSUMED
        }
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Activity onCreate()")
        mindBubbleFlowPushHandler.mindBubbleFlowHandlePush(intent.extras)
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            mindBubbleFlowSetupSystemBars()
        }
    }

    override fun onResume() {
        super.onResume()
        mindBubbleFlowSetupSystemBars()
    }
}