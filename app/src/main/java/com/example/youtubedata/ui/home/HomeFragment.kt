package com.example.youtubedata.ui.home

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.core.content.getSystemService
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.youtubedata.R
import com.example.youtubedata.data.model.VideoSummary
import com.example.youtubedata.databinding.FragmentHomeBinding
import com.example.youtubedata.ui.VideoAdapter
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        val adapter = VideoAdapter { video -> openVideo(video) }
        binding.recyclerVideos.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerVideos.adapter = adapter

        val runSearch: () -> Unit = {
            hideKeyboard()
            viewModel.search(binding.editQuery.text?.toString().orEmpty())
        }

        binding.buttonSearch.setOnClickListener { runSearch() }
        binding.buttonRetry.setOnClickListener { viewModel.retry() }

        binding.editQuery.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                runSearch()
                true
            } else {
                false
            }
        }

        val topicChips = listOf(
            binding.chipKotlin,
            binding.chipCompose,
            binding.chipSystemDesign,
            binding.chipMusic,
            binding.chipSpace
        )
        topicChips.forEach { chip: Chip ->
            chip.setOnClickListener {
                val query = chip.text?.toString().orEmpty()
                binding.editQuery.setText(query)
                binding.editQuery.setSelection(query.length)
                hideKeyboard()
                viewModel.search(query)
            }
        }

        viewModel.state.observe(viewLifecycleOwner) { state ->
            when (state) {
                VideoFeedState.Idle -> {
                    binding.progressBar.isVisible = false
                    binding.buttonSearch.isEnabled = true
                    binding.textHome.isVisible = false
                    binding.recyclerVideos.isVisible = false
                    adapter.submitList(emptyList())
                    binding.stateContainer.isVisible = true
                    binding.stateIcon.setImageResource(R.drawable.ic_search_24)
                    binding.stateTitle.setText(R.string.search_idle_title)
                    binding.stateBody.setText(R.string.search_idle_body)
                    binding.buttonRetry.isVisible = false
                }
                VideoFeedState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.buttonSearch.isEnabled = false
                    binding.stateContainer.isVisible = false
                }
                is VideoFeedState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.buttonSearch.isEnabled = true
                    binding.textHome.isVisible = true
                    binding.textHome.text = state.summary
                    binding.recyclerVideos.isVisible = true
                    binding.stateContainer.isVisible = false
                    adapter.submitList(state.items)
                }
                VideoFeedState.Empty -> {
                    binding.progressBar.isVisible = false
                    binding.buttonSearch.isEnabled = true
                    binding.textHome.isVisible = false
                    binding.recyclerVideos.isVisible = false
                    adapter.submitList(emptyList())
                    binding.stateContainer.isVisible = true
                    binding.stateIcon.setImageResource(R.drawable.ic_search_24)
                    binding.stateTitle.setText(R.string.search_empty_title)
                    binding.stateBody.setText(R.string.search_empty_body)
                    binding.buttonRetry.isVisible = true
                }
                is VideoFeedState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.buttonSearch.isEnabled = true
                    binding.textHome.isVisible = false
                    binding.recyclerVideos.isVisible = false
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

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService<InputMethodManager>() ?: return
        imm.hideSoftInputFromWindow(binding.editQuery.windowToken, 0)
    }

    override fun onDestroyView() {
        binding.recyclerVideos.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
