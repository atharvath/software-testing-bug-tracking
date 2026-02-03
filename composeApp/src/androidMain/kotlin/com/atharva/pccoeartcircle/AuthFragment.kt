package com.atharva.pccoeartcircle

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.atharva.pccoeartcircle.databinding.FragmentAuthBinding

class AuthFragment : Fragment() {

    private var _binding: FragmentAuthBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAuthBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()

        // Setup Spinner for SignUp
        val posts = arrayOf("Club Head/Co-head", "Club Member", "Treasurer", "Vipra (Student Representative)", "Photography")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, posts)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.postSpinnerSignup.adapter = adapter

        binding.authToggle.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.login_radio_button) {
                binding.loginView.visibility = View.VISIBLE
                binding.signupView.visibility = View.GONE
            } else {
                binding.loginView.visibility = View.GONE
                binding.signupView.visibility = View.VISIBLE
            }
        }

        binding.loginButton.setOnClickListener { 
            val email = binding.emailLogin.text.toString()
            val password = binding.passwordLogin.text.toString()
            if (password.isNotEmpty()) {
                firebaseAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener {
                    if (it.isSuccessful) {
                        parentFragmentManager.beginTransaction()
                            .replace(R.id.fragment_container, HomeFragment())
                            .commit()
                    } else {
                        Toast.makeText(context, it.exception.toString(), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Empty Fields Are not Allowed !!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.signupButton.setOnClickListener { 
            val email = binding.emailSignup.text.toString()
            val password = binding.passwordSignup.text.toString()
            val username = binding.usernameSignup.text.toString()
            val role = binding.postSpinnerSignup.selectedItem.toString()

            if (email.isNotEmpty() && password.isNotEmpty() && username.isNotEmpty()) {
                firebaseAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener {
                    if (it.isSuccessful) {
                        val user = hashMapOf(
                            "username" to username,
                            "email" to email,
                            "role" to role
                        )
                        firestore.collection("users").document(firebaseAuth.currentUser!!.uid)
                            .set(user)
                            .addOnSuccessListener {
                                parentFragmentManager.beginTransaction()
                                    .replace(R.id.fragment_container, HomeFragment())
                                    .commit()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
                            }

                    } else {
                        Toast.makeText(context, it.exception.toString(), Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(context, "Empty Fields Are not Allowed !!", Toast.LENGTH_SHORT).show()
            }
        }

        binding.guestLoginButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
        
        binding.guestSignupButton.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, HomeFragment())
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}