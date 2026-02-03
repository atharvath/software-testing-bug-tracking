package com.atharva.pccoeartcircle

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.atharva.pccoeartcircle.databinding.DialogAddPermissionBinding
import com.atharva.pccoeartcircle.databinding.FragmentPermissionsBinding

class PermissionsFragment : Fragment() {

    private var _binding: FragmentPermissionsBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var permissionAdapter: PermissionAdapter
    private val permissionsList = mutableListOf<Pair<String, String>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPermissionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupRecyclerView()
        checkUserRoleAndSetupUI()
        fetchPermissions()
    }

    private fun setupRecyclerView() {
        permissionAdapter = PermissionAdapter(permissionsList) { link ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
            startActivity(intent)
        }
        binding.permissionsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = permissionAdapter
        }
    }

    private fun checkUserRoleAndSetupUI() {
        val user = firebaseAuth.currentUser
        if (user != null) {
            firestore.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val role = document.getString("role")
                        if (role == "Vipra (Student Representative)") {
                            binding.addPermissionFab.visibility = View.VISIBLE
                            binding.addPermissionFab.setOnClickListener { showAddPermissionDialog() }
                        }
                    }
                }
        }
    }

    private fun fetchPermissions() {
        firestore.collection("permissions")
            .get()
            .addOnSuccessListener { result ->
                permissionsList.clear()
                for (document in result) {
                    val title = document.getString("title") ?: ""
                    val link = document.getString("link") ?: ""
                    permissionsList.add(Pair(title, link))
                }
                permissionAdapter.notifyDataSetChanged()
                binding.noPermissionsText.visibility = if (permissionsList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun showAddPermissionDialog() {
        val dialogBinding = DialogAddPermissionBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Permission Form")
            .setView(dialogBinding.root)
            .setPositiveButton("Add Form") { _, _ ->
                val title = dialogBinding.permissionTitleEditText.text.toString()
                val link = dialogBinding.permissionLinkEditText.text.toString()
                if (title.isNotEmpty() && link.isNotEmpty()) {
                    addNewPermission(title, link)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun addNewPermission(title: String, link: String) {
        val permission = hashMapOf(
            "title" to title,
            "link" to link
        )
        firestore.collection("permissions").add(permission)
            .addOnSuccessListener { fetchPermissions() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}