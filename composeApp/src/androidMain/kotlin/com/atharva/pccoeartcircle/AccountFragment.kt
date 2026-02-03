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
import com.atharva.pccoeartcircle.databinding.DialogAddFormBinding
import com.atharva.pccoeartcircle.databinding.FragmentAccountBinding

class AccountFragment : Fragment() {

    private var _binding: FragmentAccountBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var formAdapter: FormAdapter
    private val formsList = mutableListOf<Pair<String, String>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupRecyclerView()
        checkUserRoleAndSetupUI()
        fetchForms()
    }

    private fun setupRecyclerView() {
        formAdapter = FormAdapter(formsList) { link ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
            startActivity(intent)
        }
        binding.formsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = formAdapter
        }
    }

    private fun checkUserRoleAndSetupUI() {
        val user = firebaseAuth.currentUser
        if (user != null) {
            firestore.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val role = document.getString("role")
                        if (role == "Treasurer") {
                            binding.addFormFab.visibility = View.VISIBLE
                            binding.addFormFab.setOnClickListener { showAddFormDialog() }
                        }
                    }
                }
        }
    }

    private fun fetchForms() {
        firestore.collection("forms")
            .get()
            .addOnSuccessListener { result ->
                formsList.clear()
                for (document in result) {
                    val title = document.getString("title") ?: ""
                    val link = document.getString("link") ?: ""
                    formsList.add(Pair(title, link))
                }
                formAdapter.notifyDataSetChanged()
                binding.noFormsText.visibility = if (formsList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun showAddFormDialog() {
        val dialogBinding = DialogAddFormBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Google Form")
            .setView(dialogBinding.root)
            .setPositiveButton("Add Form") { _, _ ->
                val title = dialogBinding.formTitleEditText.text.toString()
                val link = dialogBinding.formLinkEditText.text.toString()
                if (title.isNotEmpty() && link.isNotEmpty()) {
                    addNewForm(title, link)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun addNewForm(title: String, link: String) {
        val form = hashMapOf(
            "title" to title,
            "link" to link
        )
        firestore.collection("forms").add(form)
            .addOnSuccessListener { fetchForms() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}