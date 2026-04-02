package com.mindbf.bubblesflow.utg

import android.app.Activity
import android.graphics.Rect
import android.view.View
import android.widget.FrameLayout
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication

class MindBubbleFlowGlobalLayoutUtil {

    private var mindBubbleFlowMChildOfContent: View? = null
    private var mindBubbleFlowUsableHeightPrevious = 0

    fun mindBubbleFlowAssistActivity(activity: Activity) {
        val content = activity.findViewById<FrameLayout>(android.R.id.content)
        mindBubbleFlowMChildOfContent = content.getChildAt(0)

        mindBubbleFlowMChildOfContent?.viewTreeObserver?.addOnGlobalLayoutListener {
            possiblyResizeChildOfContent(activity)
        }
    }

    private fun possiblyResizeChildOfContent(activity: Activity) {
        val mindBubbleFlowUsableHeightNow = mindBubbleFlowComputeUsableHeight()
        if (mindBubbleFlowUsableHeightNow != mindBubbleFlowUsableHeightPrevious) {
            val mindBubbleFlowUsableHeightSansKeyboard = mindBubbleFlowMChildOfContent?.rootView?.height ?: 0
            val mindBubbleFlowHeightDifference = mindBubbleFlowUsableHeightSansKeyboard - mindBubbleFlowUsableHeightNow

            if (mindBubbleFlowHeightDifference > (mindBubbleFlowUsableHeightSansKeyboard / 4)) {
                activity.window.setSoftInputMode(MindBubbleFlowApplication.mindBubbleFlowInputMode)
            } else {
                activity.window.setSoftInputMode(MindBubbleFlowApplication.mindBubbleFlowInputMode)
            }
//            mChildOfContent?.requestLayout()
            mindBubbleFlowUsableHeightPrevious = mindBubbleFlowUsableHeightNow
        }
    }

    private fun mindBubbleFlowComputeUsableHeight(): Int {
        val r = Rect()
        mindBubbleFlowMChildOfContent?.getWindowVisibleDisplayFrame(r)
        return r.bottom - r.top  // Visible height без status bar
    }
}