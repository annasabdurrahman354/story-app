package com.bangkit.storyapp.view.adapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import androidx.navigation.findNavController
import androidx.navigation.fragment.FragmentNavigatorExtras
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bangkit.storyapp.R
import com.bangkit.storyapp.databinding.ItemStoryBinding
import com.bangkit.storyapp.model.Story
import com.bangkit.storyapp.utils.DateFormatter
import com.bangkit.storyapp.utils.getAvatarUrl
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy

class StoryListAdapter : PagingDataAdapter<Story, StoryListAdapter.ListViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val binding = ItemStoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ListViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val data = getItem(position)
        if (data != null) {
            holder.bind(data)
        }
    }

    class ListViewHolder(private val binding: ItemStoryBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(data: Story) {
            ViewCompat.setTransitionName(binding.imgStoryPicture, "imgStoryPicture${data.id}")
            ViewCompat.setTransitionName(binding.imgStoryProfile, "imgStoryProfile${data.id}")
            ViewCompat.setTransitionName(binding.txtStoryUsername, "txtStoryUsername${data.id}")
            ViewCompat.setTransitionName(binding.txtStoryDate, "txtStoryDate${data.id}")
            binding.txtStoryDate.text = DateFormatter.formatDate(data.createdAt)
            binding.txtStoryUsername.text = data.name

            Glide.with(itemView)
                .load(getAvatarUrl(data.name))
                .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                .into(binding.imgStoryProfile)

            Glide.with(itemView)
                .load(data.photoUrl)
                .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                .into(binding.imgStoryPicture)

            itemView.setOnClickListener {
                val bundle = Bundle()
                bundle.putParcelable("STORY", data)
                val extras = FragmentNavigatorExtras(
                    binding.imgStoryPicture to "imgStoryPicture${data.id}",
                    binding.imgStoryProfile to "imgStoryProfile${data.id}",
                    binding.txtStoryUsername to "txtStoryUsername${data.id}",
                    binding.txtStoryDate to "txtStoryDate${data.id}"
                )
                it.findNavController().navigate(R.id.action_HomeFragment_to_StoryDetailFragment, bundle, null, extras)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Story>() {
            override fun areItemsTheSame(oldItem: Story, newItem: Story): Boolean {
                return oldItem == newItem
            }

            override fun areContentsTheSame(oldItem: Story, newItem: Story): Boolean {
                return oldItem.id == newItem.id
            }
        }
    }
}