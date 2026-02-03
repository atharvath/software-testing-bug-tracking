package com.atharva.pccoeartcircle

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(fragmentActivity: FragmentActivity, private val isMember: Boolean) :
    FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int {
        return if (isMember) 7 else 4
    }

    override fun createFragment(position: Int): Fragment {
        return if (isMember) {
            when (position) {
                0 -> HomeFeedFragment()
                1 -> ActivitiesFragment()
                2 -> RegisterFragment()
                3 -> EventsFragment()
                4 -> EventPicsFragment()
                5 -> PermissionsFragment()
                6 -> AccountFragment()
                else -> Fragment()
            }
        } else {
            when (position) {
                0 -> HomeFeedFragment()
                1 -> ActivitiesFragment()
                2 -> RegisterFragment()
                3 -> EventsFragment()
                else -> Fragment()
            }
        }
    }
}