package com.atharva.pccoeartcircle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.atharva.pccoeartcircle.databinding.ItemRegistrationBinding

class RegistrationAdapter(
    private val events: List<Triple<String, String, String>>,
    private val onRegisterClick: (String) -> Unit
) : RecyclerView.Adapter<RegistrationAdapter.RegistrationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RegistrationViewHolder {
        val binding = ItemRegistrationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RegistrationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RegistrationViewHolder, position: Int) {
        val (name, _, link) = events[position]
        holder.binding.eventNameTextView.text = name
        holder.binding.registerButton.setOnClickListener {
            onRegisterClick(link)
        }
    }

    override fun getItemCount() = events.size

    class RegistrationViewHolder(val binding: ItemRegistrationBinding) : RecyclerView.ViewHolder(binding.root)
}