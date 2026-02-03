package com.atharva.pccoeartcircle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.atharva.pccoeartcircle.databinding.ItemFormBinding

class FormAdapter(
    private val forms: List<Pair<String, String>>,
    private val onFormClick: (String) -> Unit
) : RecyclerView.Adapter<FormAdapter.FormViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormViewHolder {
        val binding = ItemFormBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FormViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FormViewHolder, position: Int) {
        val (title, link) = forms[position]
        holder.binding.formTitleTextView.text = title
        holder.binding.fillFormButton.setOnClickListener {
            onFormClick(link)
        }
    }

    override fun getItemCount() = forms.size

    class FormViewHolder(val binding: ItemFormBinding) : RecyclerView.ViewHolder(binding.root)
}