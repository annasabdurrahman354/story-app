package com.bangkit.storyapp.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bangkit.storyapp.databinding.FragmentHomeBinding
import com.bangkit.storyapp.view.adapter.LoadingStateAdapter
import com.bangkit.storyapp.view.adapter.StoryListAdapter
import com.bangkit.storyapp.viewmodel.MainViewModel

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val model: MainViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = StoryListAdapter()
        binding.rvStory.setHasFixedSize(true)
        binding.rvStory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStory.adapter = adapter.withLoadStateFooter(
            footer = LoadingStateAdapter {
                adapter.retry()
            }
        )
        binding.svStory.setOnRefreshListener {
            adapter.refresh()
            model.refresh()
        }

        model.storyPagingData.observe(viewLifecycleOwner) {
            if(it !=null) {
                adapter.submitData(lifecycle, it)
                binding.svStory.isRefreshing = false
            }
        }
        adapter.addOnPagesUpdatedListener {
            model.storyList = adapter.snapshot().items
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}