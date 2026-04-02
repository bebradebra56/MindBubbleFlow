package com.mindbf.bubblesflow.utg.presentation.ui.load

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.mindbf.bubblesflow.MainActivity
import com.mindbf.bubblesflow.R
import com.mindbf.bubblesflow.databinding.FragmentLoadMindBubbleFlowBinding
import com.mindbf.bubblesflow.utg.data.shar.MindBubbleFlowSharedPreference
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class MindBubbleFlowLoadFragment : Fragment(R.layout.fragment_load_mind_bubble_flow) {
    private lateinit var mindBubbleFlowLoadBinding: FragmentLoadMindBubbleFlowBinding

    private val mindBubbleFlowLoadViewModel by viewModel<MindBubbleFlowLoadViewModel>()

    private val mindBubbleFlowSharedPreference by inject<MindBubbleFlowSharedPreference>()

    private var mindBubbleFlowUrl = ""

    private val mindBubbleFlowRequestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        mindBubbleFlowSharedPreference.mindBubbleFlowNotificationState = 2
        mindBubbleFlowNavigateToSuccess(mindBubbleFlowUrl)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mindBubbleFlowLoadBinding = FragmentLoadMindBubbleFlowBinding.bind(view)

        mindBubbleFlowLoadBinding.mindBubbleFlowGrandButton.setOnClickListener {
            val mindBubbleFlowPermission = Manifest.permission.POST_NOTIFICATIONS
            mindBubbleFlowRequestNotificationPermission.launch(mindBubbleFlowPermission)
        }

        mindBubbleFlowLoadBinding.mindBubbleFlowSkipButton.setOnClickListener {
            mindBubbleFlowSharedPreference.mindBubbleFlowNotificationState = 1
            mindBubbleFlowSharedPreference.mindBubbleFlowNotificationRequest =
                (System.currentTimeMillis() / 1000) + 259200
            mindBubbleFlowNavigateToSuccess(mindBubbleFlowUrl)
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                mindBubbleFlowLoadViewModel.mindBubbleFlowHomeScreenState.collect {
                    when (it) {
                        is MindBubbleFlowLoadViewModel.MindBubbleFlowHomeScreenState.MindBubbleFlowLoading -> {

                        }

                        is MindBubbleFlowLoadViewModel.MindBubbleFlowHomeScreenState.MindBubbleFlowError -> {
                            requireActivity().startActivity(
                                Intent(
                                    requireContext(),
                                    MainActivity::class.java
                                )
                            )
                            requireActivity().finish()
                        }

                        is MindBubbleFlowLoadViewModel.MindBubbleFlowHomeScreenState.MindBubbleFlowSuccess -> {
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.S_V2) {
                                val mindBubbleFlowNotificationState = mindBubbleFlowSharedPreference.mindBubbleFlowNotificationState
                                when (mindBubbleFlowNotificationState) {
                                    0 -> {
                                        mindBubbleFlowLoadBinding.mindBubbleFlowNotiGroup.visibility = View.VISIBLE
                                        mindBubbleFlowLoadBinding.mindBubbleFlowLoadingGroup.visibility = View.GONE
                                        mindBubbleFlowUrl = it.data
                                    }
                                    1 -> {
                                        if (System.currentTimeMillis() / 1000 > mindBubbleFlowSharedPreference.mindBubbleFlowNotificationRequest) {
                                            mindBubbleFlowLoadBinding.mindBubbleFlowNotiGroup.visibility = View.VISIBLE
                                            mindBubbleFlowLoadBinding.mindBubbleFlowLoadingGroup.visibility = View.GONE
                                            mindBubbleFlowUrl = it.data
                                        } else {
                                            mindBubbleFlowNavigateToSuccess(it.data)
                                        }
                                    }
                                    2 -> {
                                        mindBubbleFlowNavigateToSuccess(it.data)
                                    }
                                }
                            } else {
                                mindBubbleFlowNavigateToSuccess(it.data)
                            }
                        }

                        MindBubbleFlowLoadViewModel.MindBubbleFlowHomeScreenState.MindBubbleFlowNotInternet -> {
                            mindBubbleFlowLoadBinding.mindBubbleFlowStateGroup.visibility = View.VISIBLE
                            mindBubbleFlowLoadBinding.mindBubbleFlowLoadingGroup.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }


    private fun mindBubbleFlowNavigateToSuccess(data: String) {
        findNavController().navigate(
            R.id.action_mindBubbleFlowLoadFragment_to_mindBubbleFlowV,
            bundleOf(MIND_BUBBLE_FLOW_D to data)
        )
    }

    companion object {
        const val MIND_BUBBLE_FLOW_D = "mindBubbleFlowData"
    }
}