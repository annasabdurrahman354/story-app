package com.bangkit.storyapp.view.fragment

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.transition.TransitionInflater
import com.bangkit.storyapp.databinding.FragmentStoryDetailBinding
import com.bangkit.storyapp.model.Story
import com.bangkit.storyapp.utils.DateFormatter
import com.bangkit.storyapp.utils.getAvatarUrl
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import java.util.*

class StoryDetailFragment : Fragment() {
    private var _binding: FragmentStoryDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var story: Story

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStoryDetailBinding.inflate(inflater, container, false)
        story = arguments?.getParcelable("STORY")!!
        sharedElementEnterTransition = context?.let { TransitionInflater.from(it).inflateTransition(android.R.transition.move) }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(requireContext())
            .load(getAvatarUrl(story.name))
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.imgStoryProfile)

        Glide.with(requireContext())
            .load(story.photoUrl)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .into(binding.imgStoryPicture)

        binding.apply {
            txtStoryUsername.text = story.name
            txtStoryDesc.text = story.description
            txtStoryDate.text = DateFormatter.formatDate(story.createdAt)
        }

        if (story.lat.toString() != "null"){
            binding.btnOpenInMap.setOnClickListener {
                openInMap()
            }
        }
        else{
            binding.btnOpenInMap.visibility = View.INVISIBLE
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }

        ViewCompat.setTransitionName(binding.imgStoryPicture, "imgStoryPicture${story.id}")
        ViewCompat.setTransitionName(binding.imgStoryProfile, "imgStoryProfile${story.id}")
        ViewCompat.setTransitionName(binding.txtStoryUsername, "txtStoryUsername${story.id}")
        ViewCompat.setTransitionName(binding.txtStoryDate, "txtStoryDate${story.id}")
    }

    private fun openInMap() {
        val uri: String = java.lang.String.format(Locale.ENGLISH, "geo:%f,%f", story.lat, story.lon)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        intent.setPackage("com.google.android.apps.maps");
        requireContext().startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @SuppressLint("RestrictedApi")
    override fun onResume() {
        super.onResume()
        (requireActivity() as AppCompatActivity).supportActionBar?.setShowHideAnimationEnabled(false)
        (requireActivity() as AppCompatActivity).supportActionBar?.hide()
    }

    @SuppressLint("RestrictedApi")
    override fun onStop() {
        super.onStop()
        (requireActivity() as AppCompatActivity).supportActionBar?.setShowHideAnimationEnabled(true)
        (requireActivity() as AppCompatActivity).supportActionBar?.show()
    }
}