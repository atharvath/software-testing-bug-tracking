package com.atharva.pccoeartcircle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.atharva.pccoeartcircle.databinding.ItemEventPicBinding

class EventPicsAdapter(
    private val eventPics: List<Pair<String, String>>,
    private val onViewPicsClick: (String) -> Unit
) : RecyclerView.Adapter<EventPicsAdapter.EventPicViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventPicViewHolder {
        val binding = ItemEventPicBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventPicViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventPicViewHolder, position: Int) {
        val (title, link) = eventPics[position]
        holder.binding.eventPicTitleTextView.text = title
        holder.binding.viewPicsButton.setOnClickListener {
            onViewPicsClick(link)
        }
    }

    override fun getItemCount() = eventPics.size

    class EventPicViewHolder(val binding: ItemEventPicBinding) : RecyclerView.ViewHolder(binding.root)
}