package com.mindbf.bubblesflow.utg.presentation.ui.view

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.mindbf.bubblesflow.utg.presentation.app.MindBubbleFlowApplication
import com.mindbf.bubblesflow.utg.presentation.ui.load.MindBubbleFlowLoadFragment
import org.koin.android.ext.android.inject

class MindBubbleFlowV : Fragment(){

    private lateinit var mindBubbleFlowPhoto: Uri
    private var mindBubbleFlowFilePathFromChrome: ValueCallback<Array<Uri>>? = null

    private val mindBubbleFlowTakeFile: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        mindBubbleFlowFilePathFromChrome?.onReceiveValue(arrayOf(it ?: Uri.EMPTY))
        mindBubbleFlowFilePathFromChrome = null
    }

    private val mindBubbleFlowTakePhoto: ActivityResultLauncher<Uri> = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            mindBubbleFlowFilePathFromChrome?.onReceiveValue(arrayOf(mindBubbleFlowPhoto))
            mindBubbleFlowFilePathFromChrome = null
        } else {
            mindBubbleFlowFilePathFromChrome?.onReceiveValue(null)
            mindBubbleFlowFilePathFromChrome = null
        }
    }

    private val mindBubbleFlowDataStore by activityViewModels<MindBubbleFlowDataStore>()


    private val mindBubbleFlowViFun by inject<MindBubbleFlowViFun>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Fragment onCreate")
        CookieManager.getInstance().setAcceptCookie(true)
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (mindBubbleFlowDataStore.mindBubbleFlowView.canGoBack()) {
                        mindBubbleFlowDataStore.mindBubbleFlowView.goBack()
                        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "WebView can go back")
                    } else if (mindBubbleFlowDataStore.mindBubbleFlowViList.size > 1) {
                        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "WebView can`t go back")
                        mindBubbleFlowDataStore.mindBubbleFlowViList.removeAt(mindBubbleFlowDataStore.mindBubbleFlowViList.lastIndex)
                        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "WebView list size ${mindBubbleFlowDataStore.mindBubbleFlowViList.size}")
                        mindBubbleFlowDataStore.mindBubbleFlowView.destroy()
                        val previousWebView = mindBubbleFlowDataStore.mindBubbleFlowViList.last()
                        mindBubbleFlowAttachWebViewToContainer(previousWebView)
                        mindBubbleFlowDataStore.mindBubbleFlowView = previousWebView
                    }
                }

            })
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (mindBubbleFlowDataStore.mindBubbleFlowIsFirstCreate) {
            mindBubbleFlowDataStore.mindBubbleFlowIsFirstCreate = false
            mindBubbleFlowDataStore.mindBubbleFlowContainerView = FrameLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                id = View.generateViewId()
            }
            return mindBubbleFlowDataStore.mindBubbleFlowContainerView
        } else {
            return mindBubbleFlowDataStore.mindBubbleFlowContainerView
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "onViewCreated")
        if (mindBubbleFlowDataStore.mindBubbleFlowViList.isEmpty()) {
            mindBubbleFlowDataStore.mindBubbleFlowView = MindBubbleFlowVi(requireContext(), object :
                MindBubbleFlowCallBack {
                override fun mindBubbleFlowHandleCreateWebWindowRequest(mindBubbleFlowVi: MindBubbleFlowVi) {
                    mindBubbleFlowDataStore.mindBubbleFlowViList.add(mindBubbleFlowVi)
                    Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "WebView list size = ${mindBubbleFlowDataStore.mindBubbleFlowViList.size}")
                    Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "CreateWebWindowRequest")
                    mindBubbleFlowDataStore.mindBubbleFlowView = mindBubbleFlowVi
                    mindBubbleFlowVi.mindBubbleFlowSetFileChooserHandler { callback ->
                        mindBubbleFlowHandleFileChooser(callback)
                    }
                    mindBubbleFlowAttachWebViewToContainer(mindBubbleFlowVi)
                }

            }, mindBubbleFlowWindow = requireActivity().window).apply {
                mindBubbleFlowSetFileChooserHandler { callback ->
                    mindBubbleFlowHandleFileChooser(callback)
                }
            }
            mindBubbleFlowDataStore.mindBubbleFlowView.mindBubbleFlowFLoad(arguments?.getString(
                MindBubbleFlowLoadFragment.MIND_BUBBLE_FLOW_D) ?: "")
//            ejvview.fLoad("www.google.com")
            mindBubbleFlowDataStore.mindBubbleFlowViList.add(mindBubbleFlowDataStore.mindBubbleFlowView)
            mindBubbleFlowAttachWebViewToContainer(mindBubbleFlowDataStore.mindBubbleFlowView)
        } else {
            mindBubbleFlowDataStore.mindBubbleFlowViList.forEach { webView ->
                webView.mindBubbleFlowSetFileChooserHandler { callback ->
                    mindBubbleFlowHandleFileChooser(callback)
                }
            }
            mindBubbleFlowDataStore.mindBubbleFlowView = mindBubbleFlowDataStore.mindBubbleFlowViList.last()

            mindBubbleFlowAttachWebViewToContainer(mindBubbleFlowDataStore.mindBubbleFlowView)
        }
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "WebView list size = ${mindBubbleFlowDataStore.mindBubbleFlowViList.size}")
    }

    private fun mindBubbleFlowHandleFileChooser(callback: ValueCallback<Array<Uri>>?) {
        Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "handleFileChooser called, callback: ${callback != null}")

        mindBubbleFlowFilePathFromChrome = callback

        val listItems: Array<out String> = arrayOf("Select from file", "To make a photo")
        val listener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                0 -> {
                    Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Launching file picker")
                    mindBubbleFlowTakeFile.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                1 -> {
                    Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "Launching camera")
                    mindBubbleFlowPhoto = mindBubbleFlowViFun.mindBubbleFlowSavePhoto()
                    mindBubbleFlowTakePhoto.launch(mindBubbleFlowPhoto)
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Choose a method")
            .setItems(listItems, listener)
            .setCancelable(true)
            .setOnCancelListener {
                Log.d(MindBubbleFlowApplication.MIND_BUBBLE_FLOW_MAIN_TAG, "File chooser canceled")
                callback?.onReceiveValue(null)
                mindBubbleFlowFilePathFromChrome = null
            }
            .create()
            .show()
    }

    private fun mindBubbleFlowAttachWebViewToContainer(w: MindBubbleFlowVi) {
        mindBubbleFlowDataStore.mindBubbleFlowContainerView.post {
            (w.parent as? ViewGroup)?.removeView(w)
            mindBubbleFlowDataStore.mindBubbleFlowContainerView.removeAllViews()
            mindBubbleFlowDataStore.mindBubbleFlowContainerView.addView(w)
        }
    }


}