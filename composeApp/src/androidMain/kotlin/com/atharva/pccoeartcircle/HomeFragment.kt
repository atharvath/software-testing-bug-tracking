package com.atharva.pccoeartcircle

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayoutMediator
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.atharva.pccoeartcircle.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var firestore: FirebaseFirestore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        firebaseAuth = FirebaseAuth.getInstance()
        firestore = FirebaseFirestore.getInstance()
        val user = firebaseAuth.currentUser

        val isMember = user != null

        // Setup ViewPager
        val adapter = ViewPagerAdapter(requireActivity(), isMember)
        binding.viewPager.adapter = adapter

        // Link TabLayout and ViewPager
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = getTabTitle(position, isMember)
        }.attach()

        // Set Username and Logout visibility
        if (isMember) {
            binding.toolbarLayout.logoutIcon.visibility = View.VISIBLE
            firestore.collection("users").document(user!!.uid).get()
                .addOnSuccessListener { document ->
                    if (document != null) {
                        val username = document.getString("username")
                        binding.toolbarLayout.userGreeting.text = "Hello, $username"
                    }
                }
        } else {
            binding.toolbarLayout.logoutIcon.visibility = View.GONE
            binding.toolbarLayout.userGreeting.text = getString(R.string.hello_guest_user)
        }

        // Logout
        binding.toolbarLayout.logoutIcon.setOnClickListener {
            firebaseAuth.signOut()
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, AuthFragment())
                .commit()
        }
    }
    
    private fun getTabTitle(position: Int, isMember: Boolean): String? {
        return if (isMember) {
            when (position) {
                0 -> getString(R.string.home_tab)
                1 -> getString(R.string.activities_tab)
                2 -> getString(R.string.register_tab)
                3 -> getString(R.string.events_tab)
                4 -> getString(R.string.event_pics_tab)
                5 -> getString(R.string.permissions_tab)
                6 -> getString(R.string.account_management_tab)
                else -> null
            }
        } else {
            when (position) {
                0 -> getString(R.string.home_tab)
                1 -> getString(R.string.activities_tab)
                2 -> getString(R.string.register_tab)
                3 -> getString(R.string.events_tab)
                else -> null
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}