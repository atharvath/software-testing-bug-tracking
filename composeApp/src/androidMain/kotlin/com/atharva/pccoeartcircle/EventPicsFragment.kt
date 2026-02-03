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
import com.atharva.pccoeartcircle.databinding.DialogAddEventPicBinding
import com.atharva.pccoeartcircle.databinding.FragmentEventPicsBinding

class EventPicsFragment : Fragment() {

    private var _binding: FragmentEventPicsBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore
    private lateinit var eventPicsAdapter: EventPicsAdapter
    private val eventPicsList = mutableListOf<Pair<String, String>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventPicsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        setupRecyclerView()
        checkUserRoleAndSetupUI()
        fetchEventPics()
    }

    private fun setupRecyclerView() {
        eventPicsAdapter = EventPicsAdapter(eventPicsList) { link ->
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
            startActivity(intent)
        }
        binding.eventPicsRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = eventPicsAdapter
        }
    }

    private fun checkUserRoleAndSetupUI() {
        val user = firebaseAuth.currentUser
        if (user != null) {
            firestore.collection("users").document(user.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val role = document.getString("role")
                        if (role == "Photography") {
                            binding.addEventPicFab.visibility = View.VISIBLE
                            binding.addEventPicFab.setOnClickListener { showAddEventPicDialog() }
                        }
                    }
                }
        }
    }

    private fun fetchEventPics() {
        firestore.collection("event_pics")
            .get()
            .addOnSuccessListener { result ->
                eventPicsList.clear()
                for (document in result) {
                    val title = document.getString("title") ?: ""
                    val link = document.getString("link") ?: ""
                    eventPicsList.add(Pair(title, link))
                }
                eventPicsAdapter.notifyDataSetChanged()
                binding.noEventPicsText.visibility = if (eventPicsList.isEmpty()) View.VISIBLE else View.GONE
            }
    }

    private fun showAddEventPicDialog() {
        val dialogBinding = DialogAddEventPicBinding.inflate(LayoutInflater.from(context))
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Add New Google Form")
            .setView(dialogBinding.root)
            .setPositiveButton("Add Form") { _, _ ->
                val title = dialogBinding.formTitleEditText.text.toString()
                val link = dialogBinding.formLinkEditText.text.toString()
                if (title.isNotEmpty() && link.isNotEmpty()) {
                    addNewEventPic(title, link)
                }
            }
            .setNegativeButton("Cancel", null)
            .create()
        dialog.show()
    }

    private fun addNewEventPic(title: String, link: String) {
        val eventPic = hashMapOf(
            "title" to title,
            "link" to link
        )
        firestore.collection("event_pics").add(eventPic)
            .addOnSuccessListener { fetchEventPics() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}