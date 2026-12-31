package com.example.youtubedata.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.youtubedata.databinding.FragmentDashboardBinding
import com.example.youtubedata.ui.VideoAdapter

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val dashboardViewModel = ViewModelProvider(this)[DashboardViewModel::class.java]
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)

        val adapter = VideoAdapter()
        binding.recyclerPopular.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPopular.adapter = adapter

        binding.buttonRefresh.setOnClickListener {
            dashboardViewModel.loadPopularVideos()
        }

        dashboardViewModel.videos.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
        }
        dashboardViewModel.statusMessage.observe(viewLifecycleOwner) { message ->
            binding.textDashboard.text = message
        }
        dashboardViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.isVisible = loading
            binding.buttonRefresh.isEnabled = !loading
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
