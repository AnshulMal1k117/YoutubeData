package com.example.youtubedata.ui.dashboard

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.youtubedata.R
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.databinding.FragmentDashboardBinding
import com.example.youtubedata.ui.VideoAdapter
import com.example.youtubedata.ui.home.VideoFeedState
import com.google.android.material.snackbar.Snackbar

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)

        val adapter = VideoAdapter { video -> openVideo(video) }
        binding.recyclerPopular.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPopular.adapter = adapter

        binding.buttonRefresh.setOnClickListener {
            viewModel.loadPopularVideos()
        }
        binding.buttonRetry.setOnClickListener {
            viewModel.loadPopularVideos()
        }

        val regionChips = mapOf(
            binding.chipRegionUs to "US",
            binding.chipRegionIn to "IN",
            binding.chipRegionGb to "GB",
            binding.chipRegionJp to "JP",
            binding.chipRegionDe to "DE"
        )
        regionChips.forEach { (chip, code) ->
            chip.setOnClickListener {
                viewModel.loadPopularVideos(code)
            }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                VideoFeedState.Idle -> {
                    binding.progressBar.isVisible = false
                    binding.buttonRefresh.isEnabled = true
                    binding.textDashboard.isVisible = false
                    binding.recyclerPopular.isVisible = false
                    adapter.submitList(emptyList())
                    binding.stateContainer.isVisible = true
                    binding.stateIcon.setImageResource(R.drawable.ic_trending_24)
                    binding.stateTitle.setText(R.string.trending_idle_title)
                    binding.stateBody.setText(R.string.trending_idle_body)
                    binding.buttonRetry.isVisible = false
                }
                VideoFeedState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.buttonRefresh.isEnabled = false
                    binding.stateContainer.isVisible = false
                }
                is VideoFeedState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.buttonRefresh.isEnabled = true
                    binding.textDashboard.isVisible = true
                    binding.textDashboard.text = state.summary
                    binding.recyclerPopular.isVisible = true
                    binding.stateContainer.isVisible = false
                    adapter.submitList(state.items)
                }
                VideoFeedState.Empty -> {
                    binding.progressBar.isVisible = false
                    binding.buttonRefresh.isEnabled = true
                    binding.textDashboard.isVisible = false
                    binding.recyclerPopular.isVisible = false
                    adapter.submitList(emptyList())
                    binding.stateContainer.isVisible = true
                    binding.stateIcon.setImageResource(R.drawable.ic_trending_24)
                    binding.stateTitle.setText(R.string.trending_empty_title)
                    binding.stateBody.setText(R.string.trending_empty_body)
                    binding.buttonRetry.isVisible = true
                }
                is VideoFeedState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.buttonRefresh.isEnabled = true
                    binding.textDashboard.isVisible = false
                    binding.recyclerPopular.isVisible = false
                    adapter.submitList(emptyList())
                    binding.stateContainer.isVisible = true
                    binding.stateIcon.setImageResource(
                        if (state.isMissingKey) R.drawable.ic_key_24 else R.drawable.ic_error_24
                    )
                    binding.stateTitle.setText(
                        if (state.isMissingKey) R.string.key_missing_title else R.string.error_title
                    )
                    binding.stateBody.text = if (state.isMissingKey) {
                        getString(R.string.key_missing_body)
                    } else {
                        state.message
                    }
                    binding.buttonRetry.isVisible = !state.isMissingKey
                }
            }
        }

        viewModel.autoLoadIfNeeded()
        return binding.root
    }

    private fun openVideo(video: VideoSummary) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.watchUrl()))
        runCatching { startActivity(intent) }
            .onFailure {
                _binding?.let {
                    Snackbar.make(it.root, R.string.no_app_to_open, Snackbar.LENGTH_SHORT).show()
                }
            }
    }

    override fun onDestroyView() {
        binding.recyclerPopular.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
