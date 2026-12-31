package com.example.youtubedata.ui.notifications

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.youtubedata.R
import com.example.youtubedata.databinding.FragmentNotificationsBinding
import com.google.android.material.snackbar.Snackbar

class NotificationsFragment : Fragment() {

    private var _binding: FragmentNotificationsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val viewModel = ViewModelProvider(this)[NotificationsViewModel::class.java]
        _binding = FragmentNotificationsBinding.inflate(inflater, container, false)

        viewModel.isKeyConfigured.observe(viewLifecycleOwner) { configured ->
            if (configured) {
                val bg = ContextCompat.getColor(requireContext(), R.color.yt_status_ok_container)
                val fg = ContextCompat.getColor(requireContext(), R.color.yt_status_ok_on_container)
                ViewCompat.setBackgroundTintList(binding.statusIconContainer, ColorStateList.valueOf(bg))
                binding.statusIcon.setImageResource(R.drawable.ic_check_24)
                binding.statusIcon.imageTintList = ColorStateList.valueOf(fg)
                binding.textStatusTitle.setText(R.string.api_status_configured_title)
                binding.textNotifications.setText(R.string.api_status_configured_body)
            } else {
                val bg = ContextCompat.getColor(requireContext(), R.color.yt_status_warn_container)
                val fg = ContextCompat.getColor(requireContext(), R.color.yt_status_warn_on_container)
                ViewCompat.setBackgroundTintList(binding.statusIconContainer, ColorStateList.valueOf(bg))
                binding.statusIcon.setImageResource(R.drawable.ic_key_24)
                binding.statusIcon.imageTintList = ColorStateList.valueOf(fg)
                binding.textStatusTitle.setText(R.string.api_status_missing_title)
                binding.textNotifications.setText(R.string.api_status_missing_body)
            }
        }

        binding.buttonCopySnippet.setOnClickListener {
            val clipboard = requireContext().getSystemService<ClipboardManager>()
            clipboard?.setPrimaryClip(ClipData.newPlainText("YOUTUBE_API_KEY", getString(R.string.api_snippet)))
            Snackbar.make(binding.root, R.string.snippet_copied, Snackbar.LENGTH_SHORT).show()
        }

        binding.buttonOpenConsole.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://console.cloud.google.com/apis/library/youtube.googleapis.com"))
            runCatching { startActivity(intent) }
                .onFailure {
                    Snackbar.make(binding.root, R.string.no_app_to_open, Snackbar.LENGTH_SHORT).show()
                }
        }

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
