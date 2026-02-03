package com.atharva.pccoeartcircle

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.atharva.pccoeartcircle.databinding.ItemPermissionBinding

class PermissionAdapter(
    private val permissions: List<Pair<String, String>>,
    private val onPermissionClick: (String) -> Unit
) : RecyclerView.Adapter<PermissionAdapter.PermissionViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PermissionViewHolder {
        val binding = ItemPermissionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PermissionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PermissionViewHolder, position: Int) {
        val (title, link) = permissions[position]
        holder.binding.permissionTitleTextView.text = title
        holder.binding.fillPermissionButton.setOnClickListener {
            onPermissionClick(link)
        }
    }

    override fun getItemCount() = permissions.size

    class PermissionViewHolder(val binding: ItemPermissionBinding) : RecyclerView.ViewHolder(binding.root)
}