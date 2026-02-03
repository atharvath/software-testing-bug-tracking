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
import com.atharva.pccoeartcircle.databinding.DialogAddRegistrationBinding
import com.atharva.pccoeartcircle.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var registrationAdapter: RegistrationAdapter
    private val registrationList = mutableListOf<Triple<String, String, String>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupRecyclerView()
        checkUserRoleAndSetupUI()
        fetchRegistrations()
    }

    private fun setupRecyclerView() {
        registrationAdapter = RegistrationAdapter(registrationList) { link ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
            startActivity(intent)
        }
        binding.eventsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = registrationAdapter
        }
    }

    private fun checkUserRoleAndSetupUI() {
        val user = firebaseAuth.currentUser
        if (user != null) {
            firestore.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val role = document.getString("role")
                        if (role != "Club Member") {
                            binding.addEventFab.visibility = View.VISIBLE
                            binding.addEventFab.setOnClickListener { showAddRegistrationDialog() }
                        }
                    }
                }
        }
    }

    private fun fetchRegistrations() {
        firestore.collection("registrations")
            .get()
            .addOnSuccessListener { result ->
                registrationList.clear()
                for (document in result) {
                    val name = document.getString("name") ?: ""
                    val description = document.getString("description") ?: ""
                    val link = document.getString("link") ?: ""
                    registrationList.add(Triple(name, description, link))
                }
                registrationAdapter.notifyDataSetChanged()
                binding.noEventsText.visibility = if (registrationList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun showAddRegistrationDialog() {
        val dialogBinding = DialogAddRegistrationBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Registration Event")
            .setView(dialogBinding.root)
            .setPositiveButton("Add Event") { _, _ ->
                val name = dialogBinding.eventNameEditText.text.toString()
                val description = dialogBinding.descriptionEditText.text.toString()
                val link = dialogBinding.formLinkEditText.text.toString()
                if (name.isNotEmpty() && description.isNotEmpty() && link.isNotEmpty()) {
                    addNewRegistration(name, description, link)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun addNewRegistration(name: String, description: String, link: String) {
        val registration = hashMapOf(
            "name" to name,
            "description" to description,
            "link" to link
        )
        firestore.collection("registrations").add(registration)
            .addOnSuccessListener { fetchRegistrations() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}